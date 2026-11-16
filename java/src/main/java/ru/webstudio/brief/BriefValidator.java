package ru.webstudio.brief;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import ru.webstudio.input.JsonText;
import tools.jackson.databind.JsonNode;

public final class BriefValidator {
    private static final Set<String> SITE_TYPES = Set.of("landing", "corporate", "store");

    private final List<BriefRule> rules = List.of(
            new RequiredTextRule("goal", "brief.goal: укажите цель сайта"),
            new RequiredTextRule("audience", "brief.audience: укажите целевую аудиторию"),
            BriefValidator::checkFormRequired,
            new FormRecipientRule()
    );

    public List<String> validate(JsonNode customer, JsonNode brief) {
        List<String> issues = new ArrayList<>();

        if (customer == null || !customer.isObject()) {
            issues.add("customer: ожидается объект");
        } else if (JsonText.trimmedText(customer.path("contact")).isEmpty()) {
            issues.add("customer.contact: укажите контакт заказчика");
        }

        if (brief == null || !brief.isObject()) {
            issues.add("brief: ожидается объект");
            return issues;
        }

        String siteType = JsonText.trimmedText(brief.path("site_type"));
        if (!SITE_TYPES.contains(siteType)) {
            issues.add("brief.site_type: укажите landing, corporate или store");
        }

        for (BriefRule rule : rules) {
            rule.check(brief, issues);
        }
        return issues;
    }

    private static void checkFormRequired(JsonNode brief, List<String> issues) {
        if (!brief.path("form_required").isBoolean()) {
            issues.add("brief.form_required: укажите true или false");
        }
    }
}
