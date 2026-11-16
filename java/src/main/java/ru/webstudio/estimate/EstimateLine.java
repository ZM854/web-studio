package ru.webstudio.estimate;

import java.math.BigInteger;

public record EstimateLine(
        String workCode,
        String name,
        BigInteger minutesPerUnit,
        BigInteger quantity,
        BigInteger lineMinutes
) {
}
