package carouselbot.card;

public record Created(StatusLine line, int left) implements Card {

    @Override
    public String head(final Language language) {
        return switch (language) {
            case RU -> "Задача создана";
        };
    }

    @Override
    public String detail(final Language language) {
        return line.text(language);
    }

    @Override
    public String foot(final Language language) {
        return switch (language) {
            case RU -> "Остаток: %d %s".formatted(left, new Carousels(left).text(language));
        };
    }
}
