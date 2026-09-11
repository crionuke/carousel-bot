package carouselbot.task;

public final class Title {

    public static final int LENGTH = 60;
    public static final String CUT = "…";

    private Title() {
    }

    static String of(final String title, final String text) {
        final var line = (title == null || title.isBlank() ? text : title).strip().replaceAll("\\s+", " ");
        return line.length() <= LENGTH ? line : line.substring(0, LENGTH) + CUT;
    }
}
