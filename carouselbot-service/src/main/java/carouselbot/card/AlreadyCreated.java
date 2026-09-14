package carouselbot.card;

public record AlreadyCreated(long taskId) {

    public String text(final Language language) {
        return switch (language) {
            case RU -> "Уже запущено: задача №%d.".formatted(taskId);
        };
    }
}
