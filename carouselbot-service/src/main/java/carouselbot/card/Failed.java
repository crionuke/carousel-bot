package carouselbot.card;

public record Failed(long taskId, String title) implements Card {

    @Override
    public String head(final Language language) {
        return title;
    }

    @Override
    public String detail(final Language language) {
        return switch (language) {
            case RU -> "Задача №%d не выполнена".formatted(taskId);
        };
    }
}
