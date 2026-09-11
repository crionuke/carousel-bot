package carouselbot.task;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public record FailureRequest(@NotBlank String reason, BigDecimal costUsd, Long inputTokens, Long outputTokens,
                             Long cacheReadTokens, String model, Long durationMs) {

    Usage usage() {
        return Usage.of(costUsd, inputTokens, outputTokens, cacheReadTokens, model, durationMs);
    }
}
