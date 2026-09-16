package carouselbot.template;

public record Template(String key, String title, int order, Long owner, byte[] archive, String rules) {

    public boolean common() {
        return owner == null;
    }

    public boolean availableTo(final long telegramId) {
        return common() || owner == telegramId;
    }
}
