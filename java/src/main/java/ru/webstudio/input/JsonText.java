package ru.webstudio.input;

import tools.jackson.databind.JsonNode;

public final class JsonText {
    private JsonText() {
    }

    public static String trimmedText(JsonNode value) {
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
