package carouselbot.task;

import carouselbot.template.Template;
import carouselbot.template.TemplateService;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

@ApplicationScoped
@RequiredArgsConstructor
public class Scrub {

    public static final int LENGTH = 200;
    public static final String CUT = "…";
    static final int RUN = 5;

    private static final Pattern WORD = Pattern.compile("[\\p{IsAlphabetic}\\p{IsDigit}]+");
    private static final List<List<String>> NAMES = Stream.of("template md", "skill md", "claude md", "agents md",
                    "generate carousel", "render mjs", "index html", "data kind", "data slot", "data name",
                    "home worker", "system prompt", "системный промпт")
            .map(name -> List.of(name.split(" ")))
            .toList();

    private final TemplateService templates;

    private volatile Set<String> guarded;

    public String of(final String line) {
        return line == null || line.isBlank() ? line : redact(cut(line));
    }

    private static String cut(final String line) {
        final var one = line.strip().replaceAll("\\s+", " ");
        return one.length() <= LENGTH ? one : one.substring(0, LENGTH) + CUT;
    }

    private String redact(final String line) {
        final var words = words(line);
        final var kept = new StringBuilder();
        var written = 0;
        var at = 0;
        while (at < words.size()) {
            var run = guardedAt(words, at);
            if (run == 0) {
                at++;
                continue;
            }
            var end = at + run;
            while (end < words.size() && (run = guardedAt(words, end)) > 0) {
                end += run;
            }
            kept.append(line, written, words.get(at).start()).append(CUT);
            written = words.get(end - 1).end();
            at = end;
        }
        return kept.append(line, written, line.length()).toString().strip();
    }

    private int guardedAt(final List<Word> words, final int at) {
        for (final var name : NAMES) {
            if (named(words, at, name)) {
                return name.size();
            }
        }
        return at + RUN <= words.size() && guarded().contains(run(words, at)) ? RUN : 0;
    }

    private static boolean named(final List<Word> words, final int at, final List<String> name) {
        return at + name.size() <= words.size()
                && IntStream.range(0, name.size()).allMatch(i -> words.get(at + i).text().equals(name.get(i)));
    }

    private Set<String> guarded() {
        var runs = guarded;
        if (runs == null) {
            runs = templates.all().stream()
                    .map(Template::rules)
                    .flatMap(rules -> runsOf(words(rules)))
                    .collect(Collectors.toUnmodifiableSet());
            guarded = runs;
        }
        return runs;
    }

    private static Stream<String> runsOf(final List<Word> words) {
        return IntStream.rangeClosed(0, words.size() - RUN).mapToObj(at -> run(words, at));
    }

    private static String run(final List<Word> words, final int at) {
        return words.subList(at, at + RUN).stream().map(Word::text).collect(Collectors.joining(" "));
    }

    private static List<Word> words(final String line) {
        return WORD.matcher(line).results()
                .map(found -> new Word(found.group().toLowerCase(Locale.ROOT), found.start(), found.end()))
                .toList();
    }

    private record Word(String text, int start, int end) {
    }
}
