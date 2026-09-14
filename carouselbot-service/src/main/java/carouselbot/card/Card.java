package carouselbot.card;

import carouselbot.telegram.Html;

import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public interface Card {

    String SEPARATOR = " · ";

    String head(Language language);

    String detail(Language language);

    default String foot(final Language language) {
        return "";
    }

    default String render(final Language language) {
        final var body = Html.bold(head(language)) + "\n" + detail(language);
        final var foot = foot(language);
        return foot.isEmpty() ? body : body + "\n\n" + foot;
    }

    @SafeVarargs
    static String links(final Optional<String>... links) {
        return Stream.of(links).flatMap(Optional::stream).collect(Collectors.joining(SEPARATOR));
    }
}
