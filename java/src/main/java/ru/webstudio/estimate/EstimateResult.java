package ru.webstudio.estimate;

import java.math.BigInteger;
import java.util.List;

public record EstimateResult(List<EstimateLine> items, BigInteger totalMinutes) {
    public EstimateResult {
        items = List.copyOf(items);
    }
}
