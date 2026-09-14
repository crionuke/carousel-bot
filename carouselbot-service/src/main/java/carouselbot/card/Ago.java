package carouselbot.card;

import java.time.Duration;

public record Ago(Duration since) {

    public String text(final Language language) {
        final var minutes = since.toMinutes();
        return switch (language) {
            case RU -> {
                if (minutes < 1) {
                    yield "только что";
                }
                yield minutes < 60 ? "%d мин назад".formatted(minutes)
                        : "%d ч %d мин назад".formatted(minutes / 60, minutes % 60);
            }
        };
    }
}
