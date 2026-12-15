package com.forgeguard.domain;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.Instant;

public record PowerSample(
        @NotNull Instant timestamp,
        @PositiveOrZero double voltageRms,
        @PositiveOrZero double currentRms,
        @PositiveOrZero double frequencyHz,
        @PositiveOrZero double thdPercent) {
    public double apparentPowerVa() { return voltageRms * currentRms; }
}
