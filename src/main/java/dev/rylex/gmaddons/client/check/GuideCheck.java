package dev.rylex.gmaddons.client.check;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import dev.rylex.gmaddons.Gmaddons;
import dev.rylex.gmaddons.client.tag.PageLocks;
import guideme.Guide;
import guideme.Guides;
import guideme.PageAnchor;
import guideme.compiler.ParsedGuidePage;
import guideme.internal.screen.GuideScreen;
import guideme.libs.unist.UnistNode;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

@EventBusSubscriber(modid = Gmaddons.MOD_ID, value = Dist.CLIENT)
public final class GuideCheck {
    private static final long BUDGET_NANOS = 20_000_000L;
    private static final int CHAT_LINES = 12;
    private static final String REPORT = "gmaddons-guide-check.txt";

    private static Job job;
    private static Runnable nextTick;

    private GuideCheck() {}

    private record Entry(Guide guide, ResourceLocation page) {}

    private record Finding(Guide guide, ResourceLocation page, PageProblems.Problem problem) {
        private String message() {
            return problem.message();
        }

        private String source() {
            return problem.source();
        }
    }

    private static final class Job {
        private final Deque<Entry> queue = new ArrayDeque<>();
        private final List<Finding> findings = new ArrayList<>();
        private final SilentProblems silent = new SilentProblems();
        private final int guides;
        private final int pages;

        private Job(List<Guide> guides) {
            int missing = 0;
            for (Guide guide : guides) {
                if (!guide.pageExists(guide.getStartPage())) {
                    queue.add(new Entry(guide, guide.getStartPage()));
                    missing++;
                }
                guide.getPages().stream()
                        .map(ParsedGuidePage::getId)
                        .sorted(Comparator.comparing(ResourceLocation::toString))
                        .forEach(page -> queue.add(new Entry(guide, page)));
            }
            this.guides = guides.size();
            this.pages = queue.size() - missing;
        }

        private boolean step() {
            long end = System.nanoTime() + BUDGET_NANOS;
            while (!queue.isEmpty() && System.nanoTime() < end) {
                Entry entry = queue.poll();
                PageLocks.ignoring(() -> check(entry.guide(), entry.page()));
            }
            return queue.isEmpty();
        }

        private void check(Guide guide, ResourceLocation pageId) {
            ParsedGuidePage parsed = guide.getParsedPage(pageId);
            if (parsed == null) {
                if (pageId.equals(guide.getStartPage())) {
                    findings.add(new Finding(guide, pageId, SilentProblems.noStartPage(guide)));
                }
                return;
            }
            List<UnistNode> nodes = SilentProblems.nodes(parsed);
            List<PageProblems.Problem> problems = new ArrayList<>();
            try {
                var page = guide.getPage(pageId);
                if (page != null) {
                    problems.addAll(PageProblems.find(page.document(), nodes));
                }
            } catch (RuntimeException | LinkageError e) {
                problems.add(new PageProblems.Problem("The page crashed while compiling: " + e, "", 0));
            }
            problems.addAll(silent.find(guide, parsed, nodes));
            problems.sort(Comparator.comparingInt(PageProblems.Problem::line));
            problems.forEach(problem -> findings.add(new Finding(guide, pageId, problem)));
        }
    }

    @SubscribeEvent
    static void onRegisterCommands(RegisterClientCommandsEvent event) {
        register(event.getDispatcher());
    }

    @SubscribeEvent
    static void onClientTick(ClientTickEvent.Post event) {
        if (nextTick != null) {
            Runnable action = nextTick;
            nextTick = null;
            action.run();
        }
        if (job != null && job.step()) {
            Job finished = job;
            job = null;
            report(finished);
        }
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        SuggestionProvider<CommandSourceStack> guideIds =
                (context, builder) -> SharedSuggestionProvider.suggestResource(
                        Guides.getAll().stream().map(Guide::getId), builder);
        dispatcher.register(Commands.literal(Gmaddons.MOD_ID)
                .then(Commands.literal("check")
                        .executes(context -> start(context, List.copyOf(Guides.getAll())))
                        .then(Commands.argument("guide", ResourceLocationArgument.id())
                                .suggests(guideIds)
                                .executes(context -> {
                                    ResourceLocation id = ResourceLocationArgument.getId(context, "guide");
                                    Guide guide = Guides.getById(id);
                                    if (guide == null) {
                                        context.getSource()
                                                .sendFailure(Component.translatable(
                                                        "gmaddons.check.no_guide", id.toString()));
                                        return 0;
                                    }
                                    return start(context, List.of(guide));
                                })))
                .then(Commands.literal("open")
                        .then(Commands.argument("guide", ResourceLocationArgument.id())
                                .suggests(guideIds)
                                .then(Commands.argument("page", StringArgumentType.greedyString())
                                        .executes(GuideCheck::open)))));
    }

    private static int start(CommandContext<CommandSourceStack> context, List<Guide> guides) {
        if (job != null) {
            context.getSource().sendFailure(Component.translatable("gmaddons.check.busy"));
            return 0;
        }
        job = new Job(guides);
        context.getSource().sendSystemMessage(Component.translatable("gmaddons.check.started", job.pages, job.guides));
        return job.pages;
    }

    private static int open(CommandContext<CommandSourceStack> context) {
        ResourceLocation guideId = ResourceLocationArgument.getId(context, "guide");
        Guide guide = Guides.getById(guideId);
        ResourceLocation page = ResourceLocation.tryParse(StringArgumentType.getString(context, "page"));
        if (guide == null || page == null || !guide.pageExists(page)) {
            context.getSource().sendFailure(Component.translatable("gmaddons.check.no_page"));
            return 0;
        }
        nextTick = () -> Minecraft.getInstance().setScreen(GuideScreen.openNew(guide, PageAnchor.page(page)));
        return 1;
    }

    private static void report(Job finished) {
        Minecraft minecraft = Minecraft.getInstance();
        Path file = writeReport(minecraft, finished);
        if (minecraft.player == null) {
            return;
        }
        long badPages = finished.findings.stream()
                .map(finding -> finding.guide().getId() + " " + finding.page())
                .distinct()
                .count();
        if (finished.findings.isEmpty()) {
            minecraft.player.sendSystemMessage(
                    Component.translatable("gmaddons.check.clean", finished.pages, finished.guides)
                            .withStyle(ChatFormatting.GREEN));
            return;
        }
        minecraft.player.sendSystemMessage(Component.translatable(
                        "gmaddons.check.found", finished.findings.size(), badPages, finished.pages, finished.guides)
                .withStyle(ChatFormatting.RED));
        finished.findings.stream()
                .limit(CHAT_LINES)
                .forEach(finding -> minecraft.player.sendSystemMessage(line(finding)));
        if (file != null) {
            MutableComponent link = Component.translatable("gmaddons.check.report", REPORT)
                    .withStyle(style -> style.withColor(ChatFormatting.AQUA)
                            .withUnderlined(true)
                            .withClickEvent(new ClickEvent(
                                    ClickEvent.Action.OPEN_FILE,
                                    file.toAbsolutePath().toString())));
            minecraft.player.sendSystemMessage(link);
        }
    }

    private static Component line(Finding finding) {
        String command = "/" + Gmaddons.MOD_ID + " open " + finding.guide().getId() + " " + finding.page();
        MutableComponent hover = Component.literal(finding.message());
        if (!finding.source().isEmpty()) {
            hover.append("\n").append(Component.literal(finding.source()).withStyle(ChatFormatting.GRAY));
        }
        int line = finding.problem().line();
        return Component.literal(
                        line > 0 ? finding.page() + ":" + line : finding.page().toString())
                .withStyle(style -> style.withColor(ChatFormatting.YELLOW)
                        .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command))
                        .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, hover)))
                .append(Component.literal(": " + finding.message()).withStyle(ChatFormatting.WHITE));
    }

    private static Path writeReport(Minecraft minecraft, Job finished) {
        List<String> lines = new ArrayList<>();
        lines.add("GuideMe page check: " + finished.pages + " pages in " + finished.guides + " guides, "
                + finished.findings.size() + " problems");
        Guide current = null;
        ResourceLocation currentPage = null;
        for (Finding finding : finished.findings) {
            if (finding.guide() != current) {
                current = finding.guide();
                currentPage = null;
                lines.add("");
                lines.add("Guide " + current.getId());
            }
            if (!finding.page().equals(currentPage)) {
                currentPage = finding.page();
                lines.add("  " + currentPage);
            }
            int line = finding.problem().line();
            lines.add("    " + (line > 0 ? "line " + line + ": " : "") + finding.message());
            if (!finding.source().isEmpty()) {
                lines.add("      " + finding.source());
            }
        }
        Path file = minecraft.gameDirectory.toPath().resolve("logs").resolve(REPORT);
        try {
            Files.createDirectories(file.getParent());
            Files.write(file, lines, StandardCharsets.UTF_8);
            return file;
        } catch (IOException e) {
            Gmaddons.LOGGER.warn("Could not write the guide check report to {}", file, e);
            return null;
        }
    }
}
