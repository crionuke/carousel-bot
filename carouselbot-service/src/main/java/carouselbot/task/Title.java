package carouselbot.task;

import java.util.Optional;

public final class Title {

    public static final int LENGTH = 60;
    public static final String CUT = "…";

    private Title() {
    }

    static String of(final String title, final String text) {
        return written(title).orElseGet(() -> cut(text));
    }

    // The line the Worker itself wrote, where it wrote one. A Task it left unnamed answers with
    // nothing rather than with the head of the Text.
    static Optional<String> written(final String title) {
        return title == null || title.isBlank() ? Optional.empty() : Optional.of(cut(title));
    }

    private static String cut(final String line) {
        final var one = line.strip().replaceAll("\\s+", " ");
        return one.length() <= LENGTH ? one : one.substring(0, LENGTH) + CUT;
    }
}
