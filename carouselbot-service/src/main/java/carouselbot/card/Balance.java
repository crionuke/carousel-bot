package carouselbot.card;

public record Balance(int left) implements Card {

    @Override
    public String head(final Language language) {
        return switch (language) {
            case RU -> "Баланс";
        };
    }

    @Override
    public String detail(final Language language) {
        return switch (language) {
            case RU -> "%d %s".formatted(left, new Carousels(left).text(language));
        };
    }
}
