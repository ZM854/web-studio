package ru.webstudio.brief;

import java.util.List;
import tools.jackson.databind.JsonNode;

interface BriefRule {
    void check(JsonNode brief, List<String> issues);
}
