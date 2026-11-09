package ru.webstudio.brief;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

class BriefValidatorTest {
    private final ObjectMapper mapper = new ObjectMapper();
    private final BriefValidator validator = new BriefValidator();

    @Test
    void acceptsCompleteSharedExample() {
        JsonNode order = readExample("service-centers.json");

        assertEquals(List.of(), validator.validate(order.get("customer"), order.get("brief")));
    }

    @Test
    void reportsIncompleteSharedExampleInPythonOrder() {
        JsonNode order = readExample("incomplete-brief.json");

        assertEquals(List.of(
                "customer.contact: укажите контакт заказчика",
                "brief.form_recipient: укажите получателя заявок"
        ), validator.validate(order.get("customer"), order.get("brief")));
    }

    @Test
    void reportsOnlyTheFlagWhenItsTypeIsInvalid() {
        JsonNode order = readExample("service-centers.json");
        ObjectNode brief = (ObjectNode) order.get("brief");
        brief.put("form_required", "true");
        brief.remove("form_recipient");

        assertEquals(List.of("brief.form_required: укажите true или false"),
                validator.validate(order.get("customer"), brief));
    }

    @Test
    void doesNotRequireARecipientWhenTheFormIsDisabled() {
        JsonNode order = readExample("service-centers.json");
        ObjectNode brief = (ObjectNode) order.get("brief");
        brief.put("form_required", false);
        brief.remove("form_recipient");

        assertEquals(List.of(), validator.validate(order.get("customer"), brief));
    }

    @Test
    void trimsUnicodeWhitespaceAndRejectsWhitespaceOnlyValues() {
        JsonNode order = readExample("service-centers.json");
        ObjectNode customer = (ObjectNode) order.get("customer");
        ObjectNode brief = (ObjectNode) order.get("brief");
        customer.put("contact", "\u00A0\u0085\t");
        brief.put("site_type", "\u00A0corporate\u0085");
        brief.put("goal", "\t ");
        brief.put("form_recipient", "\u202F");

        assertEquals(List.of(
                "customer.contact: укажите контакт заказчика",
                "brief.goal: укажите цель сайта",
                "brief.form_recipient: укажите получателя заявок"
        ), validator.validate(customer, brief));
    }

    @Test
    void reportsWrongObjectTypesBeforeCheckingFields() {
        assertEquals(List.of("customer: ожидается объект", "brief: ожидается объект"),
                validator.validate(mapper.readTree("[]"), null));
    }

    private JsonNode readExample(String name) {
        return mapper.readTree(Path.of("..", "data", name));
    }
}
