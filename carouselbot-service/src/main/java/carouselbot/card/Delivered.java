package carouselbot.card;

public record Delivered(long taskId, String title, int slides, Links links) implements Card {

    @Override
    public String head(final Language language) {
        return title;
    }

    @Override
    public String detail(final Language language) {
        return switch (language) {
            case RU -> "Задача №%d, карусель из %d слайдов".formatted(taskId, slides);
        };
    }

    @Override
    public String foot(final Language language) {
        return links.text(language);
    }
}
