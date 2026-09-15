package carouselbot.card;

import carouselbot.telegram.Html;

import java.util.Optional;

public record Failed(long taskId, String title, Optional<String> template) implements Card {

    @Override
    public String head(final Language language) {
        return title;
    }

    @Override
    public String detail(final Language language) {
        return Card.join(Optional.of(line(language)), template.map(Html::escape));
    }

    private String line(final Language language) {
        return switch (language) {
            case RU -> "Задача №%d не выполнена".formatted(taskId);
        };
    }
}
