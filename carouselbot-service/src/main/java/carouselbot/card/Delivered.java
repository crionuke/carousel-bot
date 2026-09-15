package carouselbot.card;

import carouselbot.telegram.Html;

import java.util.Optional;

public record Delivered(long taskId, String title, int slides, Optional<String> template, Links links) implements Card {

    @Override
    public String head(final Language language) {
        return title;
    }

    @Override
    public String detail(final Language language) {
        return Card.join(Optional.of(line(language)), template.map(Html::escape));
    }

    @Override
    public String foot(final Language language) {
        return links.text(language);
    }

    private String line(final Language language) {
        return switch (language) {
            case RU -> "Задача №%d, карусель из %d слайдов".formatted(taskId, slides);
        };
    }
}
