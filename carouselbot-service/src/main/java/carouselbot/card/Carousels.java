package carouselbot.card;

public record Carousels(int count) {

    public String text(final Language language) {
        return switch (language) {
            case RU -> russian();
        };
    }

    private String russian() {
        if (count % 100 >= 11 && count % 100 <= 14) {
            return "каруселей";
        }
        return switch (count % 10) {
            case 1 -> "карусель";
            case 2, 3, 4 -> "карусели";
            default -> "каруселей";
        };
    }
}
