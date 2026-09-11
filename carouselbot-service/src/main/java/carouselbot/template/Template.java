package carouselbot.template;

public record Template(String key, String title, Long owner, byte[] archive) {

    public boolean common() {
        return owner == null;
    }

    public boolean availableTo(final long telegramId) {
        return common() || owner == telegramId;
    }
}
