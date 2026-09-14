package carouselbot.card;

public enum Label {
    REFRESH,
    OPEN,
    SHARE;

    public String text(final Language language) {
        return switch (language) {
            case RU -> switch (this) {
                case REFRESH -> "Обновить";
                case OPEN -> "Открыть карусель";
                case SHARE -> "Поделиться";
            };
        };
    }
}
