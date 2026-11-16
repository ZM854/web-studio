package ru.webstudio.estimate;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import ru.webstudio.input.JsonText;
import tools.jackson.databind.JsonNode;

public final class EffortEstimator {
    public EstimateResult estimate(JsonNode catalog, JsonNode workItems) {
        Map<String, CatalogWork> index = buildCatalogIndex(catalog);
        if (workItems == null || !workItems.isArray() || workItems.isEmpty()) {
            throw new IllegalArgumentException("Позиции заказа должны быть непустым массивом");
        }

        List<EstimateLine> items = new ArrayList<>();
        BigInteger totalMinutes = BigInteger.ZERO;
        int number = 0;
        for (JsonNode item : workItems) {
            number++;
            String prefix = "Позиция " + number + ": ";
            if (!item.isObject()) {
                throw new IllegalArgumentException(prefix + "ожидается объект");
            }

            String code = JsonText.trimmedText(item.path("work_code"));
            if (code.isEmpty()) {
                throw new IllegalArgumentException(prefix + "укажите код работы");
            }
            CatalogWork work = index.get(code);
            if (work == null) {
                throw new IllegalArgumentException(prefix + "неизвестный код работы «" + code + "»");
            }
            BigInteger quantity = requirePositiveInteger(item.path("quantity"),
                    prefix + "количество должно быть положительным целым числом");
            BigInteger lineMinutes = work.minutesPerUnit().multiply(quantity);
            items.add(new EstimateLine(work.workCode(), work.name(), work.minutesPerUnit(), quantity, lineMinutes));
            totalMinutes = totalMinutes.add(lineMinutes);
        }
        return new EstimateResult(items, totalMinutes);
    }

    private Map<String, CatalogWork> buildCatalogIndex(JsonNode catalog) {
        if (catalog == null || !catalog.isArray() || catalog.isEmpty()) {
            throw new IllegalArgumentException("Каталог работ должен быть непустым массивом");
        }

        Map<String, CatalogWork> index = new HashMap<>();
        int number = 0;
        for (JsonNode entry : catalog) {
            number++;
            String prefix = "Строка каталога " + number + ": ";
            if (!entry.isObject()) {
                throw new IllegalArgumentException(prefix + "ожидается объект");
            }

            String code = JsonText.trimmedText(entry.path("work_code"));
            String name = JsonText.trimmedText(entry.path("name"));
            if (code.isEmpty() || name.isEmpty()) {
                throw new IllegalArgumentException(prefix + "укажите код и название работы");
            }
            if (index.containsKey(code)) {
                throw new IllegalArgumentException(prefix + "повторный код работы «" + code + "»");
            }
            BigInteger minutes = requirePositiveInteger(entry.path("minutes_per_unit"),
                    prefix + "норма должна быть положительным целым числом");
            index.put(code, new CatalogWork(code, name, minutes));
        }
        return index;
    }

    private static BigInteger requirePositiveInteger(JsonNode value, String message) {
        if (value.isIntegralNumber()) {
            BigInteger number = value.bigIntegerValue();
            if (number.signum() > 0) {
                return number;
            }
        }
        throw new IllegalArgumentException(message);
    }
}
