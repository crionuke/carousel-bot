package carouselbot.task;

import jakarta.persistence.Embeddable;

import java.math.BigDecimal;

@Embeddable
public record Usage(BigDecimal costUsd, Long inputTokens, Long outputTokens, Long cacheReadTokens, String model,
                    Long durationMs) {

    static Usage of(final BigDecimal costUsd, final Long inputTokens, final Long outputTokens,
                    final Long cacheReadTokens, final String model, final Long durationMs) {
        return costUsd == null ? null
                : new Usage(costUsd, inputTokens, outputTokens, cacheReadTokens, model, durationMs);
    }
}
