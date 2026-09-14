package carouselbot.card;

public record Invitation() implements Card {

    @Override
    public String head(final Language language) {
        return switch (language) {
            case RU -> "Пришли текст";
        };
    }

    @Override
    public String detail(final Language language) {
        return switch (language) {
            case RU -> "Соберу из него карусель — до десяти PNG-слайдов одним альбомом, за несколько минут";
        };
    }
}
