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
import java.util.ArrayList;
import java.util.List;

public final class PageProblems {
    private static final String PARSE_ERROR = "PARSING ERROR";
    private static final List<String> IMAGE_PROBLEMS = List.of("Missing image: ", "Invalid image URL: ");

    private PageProblems() {}

    public record Problem(String message, String source) {}

    public static List<Problem> find(LytDocument document) {
        Finder finder = new Finder();
        document.visit(finder, true);
        return finder.problems;
    }

    private static final class Finder implements LytVisitor {
        private final List<Problem> problems = new ArrayList<>();
        private LytFlowSpan errorSpan;
        private final List<String> errorText = new ArrayList<>();
        private boolean parseErrorHeading;

        @Override
        public Result beforeNode(LytNode node) {
            boolean afterHeading = parseErrorHeading;
            parseErrorHeading = false;
            if (node instanceof LytHeading heading && PARSE_ERROR.equals(heading.getTextContent())) {
                parseErrorHeading = true;
            } else if (afterHeading && node instanceof LytParagraph paragraph) {
                problems.add(new Problem(firstLine(paragraph.getTextContent()), ""));
            } else if (node instanceof LytImage image && image.getTitle() != null) {
                if (IMAGE_PROBLEMS.stream().anyMatch(image.getTitle()::startsWith)) {
                    problems.add(new Problem(image.getTitle(), ""));
                }
            }
            return Result.CONTINUE;
        }

        @Override
        public Result beforeFlowContent(LytFlowContent content) {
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
                problems.add(new Problem(message, source));
            }
            return Result.CONTINUE;
        }

        private static String firstLine(String text) {
            int end = text.indexOf('\n');
            return (end < 0 ? text : text.substring(0, end)).strip();
        }
    }
}
