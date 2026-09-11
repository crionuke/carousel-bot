package carouselbot.text;

import java.util.Optional;

record Press(long messageId, String templateKey) {

    private static final String SEPARATOR = ":";

    static Optional<Press> of(final String data) {
        final var separator = data == null ? -1 : data.indexOf(SEPARATOR);
        if (separator < 0) {
            return Optional.empty();
        }
        try {
            return Optional.of(new Press(Long.parseLong(data, 0, separator, 10), data.substring(separator + 1)));
        } catch (final NumberFormatException e) {
            return Optional.empty();
        }
    }

    String data() {
        return messageId + SEPARATOR + templateKey;
    }
}
