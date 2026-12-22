package dev.rylex.gmaddons.client.tag;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.resources.Identifier;

record Gate(List<Identifier> advancements, Require require, String stage) {
    static final Gate NONE = new Gate(List.of(), Require.ALL, null);

    enum Require {
        ALL,
        ANY
    }

    static List<Identifier> ids(String text) {
        List<Identifier> ids = new ArrayList<>();
        if (text == null) {
            return ids;
        }
        for (String part : text.split(",")) {
            String trimmed = part.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            Identifier id = Identifier.tryParse(trimmed);
            if (id == null) {
                throw new IllegalArgumentException("advancement is not a valid id: \"" + trimmed + "\"");
            }
            if (!ids.contains(id)) {
                ids.add(id);
            }
        }
        return ids;
    }

    boolean isEmpty() {
        return advancements.isEmpty() && stage == null;
    }

    List<Identifier> missing(Predicate<Identifier> done) {
        List<Identifier> missing = new ArrayList<>();
        for (Identifier id : advancements) {
            if (!done.test(id)) {
                missing.add(id);
            }
        }
        return require == Require.ANY && missing.size() < advancements.size() ? List.of() : missing;
    }
}
