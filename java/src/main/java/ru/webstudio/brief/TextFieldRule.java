package ru.webstudio.brief;

import java.util.List;
import tools.jackson.databind.JsonNode;

abstract class TextFieldRule implements BriefRule {
    private final String field;
    private final String message;

    TextFieldRule(String field, String message) {
        this.field = field;
        this.message = message;
    }

    @Override
    public final void check(JsonNode brief, List<String> issues) {
        if (appliesTo(brief) && trimmedText(brief.path(field)).isEmpty()) {
            issues.add(message);
        }
    }

    protected abstract boolean appliesTo(JsonNode brief);

    static String trimmedText(JsonNode value) {
        if (!value.isString()) {
            return "";
        }

        String text = value.stringValue();
        int start = 0;
        int end = text.length();
        while (start < end && isWhitespace(text.charAt(start))) {
            start++;
        }
        while (end > start && isWhitespace(text.charAt(end - 1))) {
            end--;
        }
        return text.substring(start, end);
    }

    private static boolean isWhitespace(char character) {
        // Python's str.strip() also removes non-breaking spaces and NEXT LINE (U+0085).
        return Character.isWhitespace(character) || Character.isSpaceChar(character) || character == 0x85;
    }
}
