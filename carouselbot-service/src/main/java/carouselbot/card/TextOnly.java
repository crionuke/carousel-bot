package carouselbot.card;

public record TextOnly() implements Card {

    @Override
    public String head(final Language language) {
        return new Invitation().head(language);
    }

    @Override
    public String detail(final Language language) {
        return switch (language) {
            case RU -> "Картинки, стикеры и файлы я не читаю";
        };
    }
}
