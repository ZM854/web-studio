package ru.webstudio.brief;

import java.util.List;
import ru.webstudio.input.JsonText;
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
        if (appliesTo(brief) && JsonText.trimmedText(brief.path(field)).isEmpty()) {
            issues.add(message);
        }
    }

    protected abstract boolean appliesTo(JsonNode brief);
}
