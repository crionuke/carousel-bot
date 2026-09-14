package carouselbot.card;

import carouselbot.telegram.Html;

import java.util.Optional;

public record BalanceEmpty(Optional<String> contact) implements Card {

    @Override
    public String head(final Language language) {
        return switch (language) {
            case RU -> "Баланс исчерпан";
        };
    }

    @Override
    public String detail(final Language language) {
        return switch (language) {
            case RU -> contact.map(Html::escape).map("Пополнение по запросу: %s"::formatted)
                    .orElse("Пополнение по запросу");
        };
    }
}
