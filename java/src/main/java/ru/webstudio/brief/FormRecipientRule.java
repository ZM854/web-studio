package ru.webstudio.brief;

import tools.jackson.databind.JsonNode;

final class FormRecipientRule extends TextFieldRule {
    FormRecipientRule() {
        super("form_recipient", "brief.form_recipient: укажите получателя заявок");
    }

    @Override
    protected boolean appliesTo(JsonNode brief) {
        JsonNode required = brief.path("form_required");
        return required.isBoolean() && required.booleanValue();
    }
}
