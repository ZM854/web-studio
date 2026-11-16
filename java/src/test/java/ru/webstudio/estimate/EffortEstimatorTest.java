package ru.webstudio.estimate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigInteger;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

class EffortEstimatorTest {
    private final ObjectMapper mapper = new ObjectMapper();
    private final EffortEstimator estimator = new EffortEstimator();

    @Test
    void calculatesTheSharedExampleInInputOrder() {
        JsonNode order = mapper.readTree(Path.of("..", "data", "service-centers.json"));

        EstimateResult result = estimator.estimate(order.get("catalog"), order.get("work_items"));

        assertEquals(List.of("structure", "branch_template", "branch_content", "request_form"),
                result.items().stream().map(EstimateLine::workCode).toList());
        assertEquals(List.of(120, 180, 135, 90).stream().map(BigInteger::valueOf).toList(),
                result.items().stream().map(EstimateLine::lineMinutes).toList());
        assertEquals(BigInteger.valueOf(525), result.totalMinutes());
    }

    @Test
    void reportsEmptyCatalogBeforeEmptyWorkItems() {
        assertFailure("Каталог работ должен быть непустым массивом", "[]", "[]");
        assertFailure("Позиции заказа должны быть непустым массивом",
                catalogWithMinutes("1"), "[]");
    }

    @Test
    void rejectsDuplicateCatalogCodesAfterTrimming() {
        String catalog = """
                [
                    {"work_code":"design","name":"Дизайн","minutes_per_unit":5},
                    {"work_code":"\u00A0design\u0085","name":"Макет","minutes_per_unit":10}
                ]
                """;
        assertFailure("Строка каталога 2: повторный код работы «design»", catalog, "[{}]");
    }

    @Test
    void reportsFirstUnknownCodeEvenIfEarlierPositionsAreValid() {
        String items = """
                [
                    {"work_code":"design","quantity":1},
                    {"work_code":"oops","quantity":1},
                    {"work_code":"another","quantity":0}
                ]
                """;
        assertFailure("Позиция 2: неизвестный код работы «oops»", catalogWithMinutes("10"), items);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "1.0", "1.5", "true", "\"1\""})
    void rejectsInvalidQuantities(String quantity) {
        assertFailure("Позиция 1: количество должно быть положительным целым числом",
                catalogWithMinutes("10"),
                "[{\"work_code\":\"design\",\"quantity\":" + quantity + "}]");
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "1.0", "1.5", "true", "\"1\""})
    void rejectsInvalidCatalogTimes(String minutes) {
        assertFailure("Строка каталога 1: норма должна быть положительным целым числом",
                catalogWithMinutes(minutes), "[]");
    }

    @Test
    void keepsRepeatedWorkItemsAndCalculatesBeyondLongRange() {
        JsonNode catalog = mapper.readTree(catalogWithMinutes("9223372036854775808"));
        JsonNode items = mapper.readTree("""
                [
                    {"work_code":"\u00A0design\u0085","quantity":2},
                    {"work_code":"design","quantity":1}
                ]
                """);

        EstimateResult result = estimator.estimate(catalog, items);

        assertEquals(2, result.items().size());
        assertEquals("design", result.items().get(0).workCode());
        assertEquals("Дизайн", result.items().get(0).name());
        assertEquals(new BigInteger("27670116110564327424"), result.totalMinutes());
    }

    private void assertFailure(String expected, String catalog, String items) {
        JsonNode catalogNode = mapper.readTree(catalog);
        JsonNode itemsNode = mapper.readTree(items);
        var exception = assertThrows(IllegalArgumentException.class, () -> estimator.estimate(catalogNode, itemsNode));
        assertEquals(expected, exception.getMessage());
    }

    private static String catalogWithMinutes(String minutes) {
        return "[{\"work_code\":\"design\",\"name\":\"Дизайн\",\"minutes_per_unit\":" + minutes + "}]";
    }
}
