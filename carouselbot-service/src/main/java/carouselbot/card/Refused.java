package carouselbot.card;

public record Refused() implements Card {

    @Override
    public String head(final Language language) {
        return switch (language) {
            case RU -> "Свои инструкции не покажу";
        };
    }

    @Override
    public String detail(final Language language) {
        return switch (language) {
            case RU -> "Пришли текст — соберу из него карусель";
        };
    }
}
