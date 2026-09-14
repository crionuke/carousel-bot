package carouselbot.telegram;

public final class Html {

    public static final String MODE = "HTML";

    private Html() {
    }

    public static String escape(final String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public static String bold(final String text) {
        return "<b>" + escape(text) + "</b>";
    }

    public static String link(final String text, final String url) {
        return "<a href=\"%s\">%s</a>".formatted(url, escape(text));
    }
}
