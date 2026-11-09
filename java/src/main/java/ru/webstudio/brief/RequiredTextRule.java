package ru.webstudio.brief;

import tools.jackson.databind.JsonNode;

final class RequiredTextRule extends TextFieldRule {
    RequiredTextRule(String field, String message) {
        super(field, message);
    }

    @Override
    protected boolean appliesTo(JsonNode brief) {
        return true;
    }
}
