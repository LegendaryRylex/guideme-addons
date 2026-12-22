package dev.rylex.gmaddons.client.check;

import guideme.color.SymbolicColor;
import guideme.document.block.LytDocument;
import guideme.document.block.LytHeading;
import guideme.document.block.LytImage;
import guideme.document.block.LytNode;
import guideme.document.block.LytParagraph;
import guideme.document.block.LytVisitor;
import guideme.document.flow.LytFlowContent;
import guideme.document.flow.LytFlowSpan;
import guideme.document.interaction.ContentTooltip;
import guideme.document.interaction.InteractiveElement;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import guideme.libs.mdast.model.MdAstImage;
import guideme.libs.unist.UnistNode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class PageProblems {
    private static final String PARSE_ERROR = "PARSING ERROR";
    private static final List<String> IMAGE_PROBLEMS = List.of("Missing image: ", "Invalid image URL: ");
    private static final Pattern LOCATED = Pattern.compile("^(.*) \\S+ \\((\\d+):\\d+\\)$", Pattern.DOTALL);
    private static final Pattern PARSE_CLASS = Pattern.compile("^[\\w.$]+Exception: ");
    private static final Pattern PARSE_AT = Pattern.compile("(?<!\\d)(\\d+):\\d+(?!\\d)");

    private PageProblems() {}

    public record Problem(String message, String source, int line) {}

    static Set<Problem> find(LytDocument document, List<UnistNode> nodes) {
        Map<String, Integer> images = new HashMap<>();
        for (UnistNode node : nodes) {
            if (node instanceof MdAstImage image && image.url != null) {
                images.putIfAbsent(image.url, line(node));
            } else if (node instanceof MdxJsxElementFields tag) {
                images.putIfAbsent(tag.getAttributeString("src", ""), line(node));
            }
        }
        Set<Problem> problems = new LinkedHashSet<>();
        document.visit(new Finder(images, problems), true);
        return problems;
    }

    static int line(UnistNode node) {
        return node.position() == null ? 0 : node.position().start().line();
    }

    private static final class Finder implements LytVisitor {
        private final Map<String, Integer> images;
        private final Set<Problem> problems;
        private LytFlowSpan errorSpan;
        private final List<String> errorText = new ArrayList<>();
        private boolean parseErrorHeading;

        private Finder(Map<String, Integer> images, Set<Problem> problems) {
            this.images = images;
            this.problems = problems;
        }

        @Override
        public Result beforeNode(LytNode node) {
            visitTooltip(node);
            boolean afterHeading = parseErrorHeading;
            parseErrorHeading = false;
            if (node instanceof LytHeading heading && PARSE_ERROR.equals(heading.getTextContent())) {
                parseErrorHeading = true;
            } else if (afterHeading && node instanceof LytParagraph paragraph) {
                problems.add(parseProblem(paragraph.getTextContent().strip()));
            } else if (node instanceof LytImage image && image.getTitle() != null) {
                String title = image.getTitle();
                for (String prefix : IMAGE_PROBLEMS) {
                    if (title.startsWith(prefix)) {
                        problems.add(new Problem(title, "", images.getOrDefault(title.substring(prefix.length()), 0)));
                    }
                }
            }
            return Result.CONTINUE;
        }

        @Override
        public Result beforeFlowContent(LytFlowContent content) {
            visitTooltip(content);
            if (errorSpan == null
                    && content instanceof LytFlowSpan span
                    && span.getStyle().color() == SymbolicColor.ERROR_TEXT) {
                errorSpan = span;
                errorText.clear();
            }
            return Result.CONTINUE;
        }

        @Override
        public void text(String text) {
            if (errorSpan != null) {
                errorText.add(text);
            }
        }

        @Override
        public Result afterFlowContent(LytFlowContent content) {
            if (content == errorSpan) {
                errorSpan = null;
                String message = errorText.isEmpty() ? "" : errorText.getFirst().strip();
                String source = errorText.size() > 1 ? errorText.get(1).strip() : "";
                Matcher located = LOCATED.matcher(message);
                problems.add(
                        located.matches()
                                ? new Problem(located.group(1), source, Integer.parseInt(located.group(2)))
                                : new Problem(message, source, 0));
            }
            return Result.CONTINUE;
        }

        private void visitTooltip(Object element) {
            if (element instanceof InteractiveElement interactive
                    && interactive.getTooltip(0, 0).orElse(null) instanceof ContentTooltip tooltip) {
                tooltip.getContent().visit(new Finder(images, problems), true);
            }
        }

        private static Problem parseProblem(String text) {
            int end = text.indexOf('\n');
            String message = PARSE_CLASS
                    .matcher(end < 0 ? text : text.substring(end + 1).strip())
                    .replaceFirst("");
            Matcher at = PARSE_AT.matcher(message);
            return new Problem(message, "", at.find() ? Integer.parseInt(at.group(1)) : 0);
        }
    }
}
