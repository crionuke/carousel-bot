package carouselbot.card;

public record Confirmation() implements Card {

    @Override
    public String head(final Language language) {
        return switch (language) {
            case RU -> "Выбери шаблон";
        };
    }

    @Override
    public String detail(final Language language) {
        return switch (language) {
            case RU -> "Соберу карусель из этого текста";
        };
    }
}
