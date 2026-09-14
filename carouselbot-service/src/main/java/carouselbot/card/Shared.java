package carouselbot.card;

import java.util.Optional;

public record Shared(long taskId, Optional<String> title, int slides, Links links) implements Card {

    @Override
    public String head(final Language language) {
        return title.orElseGet(() -> switch (language) {
            case RU -> "Карусель №%d".formatted(taskId);
        });
    }

    @Override
    public String detail(final Language language) {
        return switch (language) {
            case RU -> title.isPresent() ? "Карусель из %d слайдов".formatted(slides) : "%d слайдов".formatted(slides);
        };
    }

    @Override
    public String foot(final Language language) {
        return links.text(language);
    }
}
