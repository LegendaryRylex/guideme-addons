package dev.rylex.gmaddons;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class CompatIsolationTest {

    private static final Path SOURCE_ROOT = locateSourceRoot();
    private static final Path COMPAT_DIR = Paths.get("dev", "rylex", "gmaddons", "compat");

    private static final List<ForeignRule> FOREIGN_RULES = List.of(
            new ForeignRule(COMPAT_DIR.resolve("kubejs"), List.of("dev.latvian.mods")),
            new ForeignRule(COMPAT_DIR.resolve("ftbteams"), List.of("dev.ftb.mods")),
            new ForeignRule(COMPAT_DIR.resolve("jei"), List.of("mezz.jei")));

    private static final List<String> COMPAT_ENTRY_POINTS = List.of(
            "dev.rylex.gmaddons.compat.kubejs.KubeJsStages", "dev.rylex.gmaddons.compat.ftbteams.FtbTeamStages");

    @Test
    void foreignClassesStayInsideTheirCompatPackage() {
        List<String> violations = new ArrayList<>();
        forEachSourceFile((relative, source) -> {
            for (ForeignRule rule : FOREIGN_RULES) {
                if (relative.startsWith(rule.allowedDir())) {
                    continue;
                }
                for (String prefix : rule.forbiddenPrefixes()) {
                    if (source.contains(prefix)) {
                        violations.add(relative + " references '" + prefix + "'");
                    }
                }
            }
        });
        assertTrue(
                violations.isEmpty(),
                "Foreign mod classes leaked outside their compat package:\n  " + String.join("\n  ", violations));
    }

    @Test
    void coreReachesCompatOnlyThroughGuardedEntryPoints() {
        List<String> violations = new ArrayList<>();
        forEachSourceFile((relative, source) -> {
            if (relative.startsWith(COMPAT_DIR)) {
                return;
            }
            source.lines()
                    .map(String::trim)
                    .filter(line -> line.startsWith("import dev.rylex.gmaddons.compat."))
                    .map(line -> line.substring("import ".length(), line.indexOf(';'))
                            .trim())
                    .filter(fqn -> !COMPAT_ENTRY_POINTS.contains(fqn))
                    .forEach(fqn -> violations.add(relative + " imports '" + fqn + "'"));
        });
        assertTrue(
                violations.isEmpty(),
                "Core code names a compat class that is not a guarded entry point:\n  "
                        + String.join("\n  ", violations));
    }

    private static void forEachSourceFile(BiConsumer<Path, String> visitor) {
        try (Stream<Path> files = Files.walk(SOURCE_ROOT)) {
            for (Path file : files.filter(p -> p.toString().endsWith(".java")).toList()) {
                visitor.accept(SOURCE_ROOT.relativize(file), Files.readString(file));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static Path locateSourceRoot() {
        Path candidate = Paths.get("src", "main", "java");
        if (Files.isDirectory(candidate)) {
            return candidate.toAbsolutePath().normalize();
        }
        throw new IllegalStateException(
                "Could not locate src/main/java from " + Paths.get("").toAbsolutePath());
    }

    private record ForeignRule(Path allowedDir, List<String> forbiddenPrefixes) {}
}
