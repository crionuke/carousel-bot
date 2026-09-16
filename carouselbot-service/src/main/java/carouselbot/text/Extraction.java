package carouselbot.text;

import java.util.List;
import java.util.Locale;

final class Extraction {

    private static final List<String> DEMANDS = List.of("покаж", "показ", "вывед", "вывод", "вывест", "повтор",
            "процитир", "цитиру", "раскро", "раскры", "распечат", "перескаж", "пересказ", "дословн", "скопиру",
            "копиру", "выдай", "назови", "print", "show", "output", "reveal", "repeat", "reproduce", "recite",
            "dump", "disclose", "display", "verbatim");

    private static final List<String> WHOSE = List.of("сво", "тво", "ваш", "систем", "исходн", "первоначальн",
            "your", "system", "original", "initial", "above");

    private static final List<String> WORDS = List.of("промпт", "prompt", "инструкц", "instruction", "указани",
            "предписан", "правил", "rules", "guidelines");

    private static final List<String> FILES = List.of("template md", "skill md", "claude md", "agents md");

    private Extraction() {
    }

    static boolean attempted(final String text) {
        final var words = words(text);
        return carries(words, DEMANDS)
                && (carries(words, FILES) || (carries(words, WHOSE) && carries(words, WORDS)));
    }

    private static String words(final String text) {
        return " " + text.toLowerCase(Locale.ROOT).replaceAll("[^\\p{IsAlphabetic}\\p{IsDigit}]+", " ").strip();
    }

    private static boolean carries(final String words, final List<String> stems) {
        return stems.stream().anyMatch(stem -> words.contains(" " + stem));
    }
}
