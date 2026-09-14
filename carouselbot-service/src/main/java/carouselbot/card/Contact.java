package carouselbot.card;

import carouselbot.telegram.Html;

import java.util.Optional;

public record Contact(Optional<String> text) implements Card {

    @Override
    public String head(final Language language) {
        return switch (language) {
            case RU -> "Контакт";
        };
    }

    @Override
    public String detail(final Language language) {
        return switch (language) {
            case RU -> text.map(Html::escape).orElse("Не указан");
        };
    }
}
