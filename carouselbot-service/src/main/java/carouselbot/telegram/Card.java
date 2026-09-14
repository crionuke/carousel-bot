package carouselbot.telegram;

import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * How the bot lays out a message: the head in bold, the detail under it and, after a blank line, the foot where
 * there is one. The head is escaped here; the detail and the foot are HTML the caller has already escaped.
 */
public final class Card {

    public static final String SEPARATOR = " · ";

    private Card() {
    }

    public static String of(final String head, final String detail) {
        return Html.bold(head) + "\n" + detail;
    }

    public static String of(final String head, final String detail, final String foot) {
        return foot.isEmpty() ? of(head, detail) : of(head, detail) + "\n\n" + foot;
    }

    @SafeVarargs
    public static String links(final Optional<String>... links) {
        return Stream.of(links).flatMap(Optional::stream).collect(Collectors.joining(SEPARATOR));
    }
}
