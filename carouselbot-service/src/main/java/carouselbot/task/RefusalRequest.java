package carouselbot.task;

import java.math.BigDecimal;

public record RefusalRequest(BigDecimal costUsd, Long inputTokens, Long outputTokens, Long cacheReadTokens,
                             String model, Long durationMs) {

    Usage usage() {
        return Usage.of(costUsd, inputTokens, outputTokens, cacheReadTokens, model, durationMs);
    }
}
