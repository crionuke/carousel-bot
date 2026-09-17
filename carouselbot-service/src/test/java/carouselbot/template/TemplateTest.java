package carouselbot.template;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TemplateTest {

    static final String INDEX = "<template data-kind=\"title\"><section class=\"slide\"></section></template>";
    static final String RULES = "---\ntitle:  Базовый \norder: 1\n---\n\nThe rules.\n";

    @TempDir
    Path root;

    @Test
    void readsTheTemplatesTheServiceShips() {
        final var templates = TemplateReader.readClasspath("templates");

        assertEquals(Set.of("sheet", "poster", "landscape", "lavender", "notebook", "night", "binding", "drawing",
                "sticker", "book", "breakdown", "journal"), templates.keySet());
        assertEquals("Лист", templates.get("sheet").title());
        assertEquals("Плакат", templates.get("poster").title());
        assertEquals("Пейзаж", templates.get("landscape").title());
        assertEquals("Лаванда", templates.get("lavender").title());
        assertEquals("Тетрадь", templates.get("notebook").title());
        assertEquals("Ночь", templates.get("night").title());
        assertEquals("Переплёт", templates.get("binding").title());
        assertEquals("Рисунок", templates.get("drawing").title());
        assertEquals("Стикер", templates.get("sticker").title());
        assertEquals("Книга", templates.get("book").title());
        assertEquals("Разбор", templates.get("breakdown").title());
        assertEquals("Журнал", templates.get("journal").title());
        assertEquals(List.of("sheet", "poster", "landscape", "lavender", "notebook", "night", "binding", "drawing",
                "sticker", "book"), TemplateService.offered(templates.values(), 900).stream().map(Template::key)
                .toList());
        assertTrue(templates.get("sheet").common());
        assertEquals(100000001L, templates.get("breakdown").owner());
        assertEquals(100000001L, templates.get("journal").owner());
        assertEquals(List.of("breakdown", "journal", "sheet", "poster", "landscape", "lavender", "notebook", "night",
                "binding", "drawing", "sticker", "book"), TemplateService.offered(templates.values(), 100000001)
                .stream().map(Template::key).toList());
        assertTrue(new String(templates.get("night").archive(), StandardCharsets.ISO_8859_1)
                .contains("rubik-cyrillic.woff2"));
        assertTrue(new String(templates.get("notebook").archive(), StandardCharsets.ISO_8859_1)
                .contains("caveat-cyrillic.woff2"));
        assertTrue(new String(templates.get("lavender").archive(), StandardCharsets.ISO_8859_1)
                .contains("nunito-cyrillic.woff2"));
        assertTrue(new String(templates.get("landscape").archive(), StandardCharsets.ISO_8859_1)
                .contains("photo-1.webp"));
        assertTrue(new String(templates.get("poster").archive(), StandardCharsets.ISO_8859_1)
                .contains("alumnisans-cyrillic.woff2"));
        assertTrue(new String(templates.get("sheet").archive(), StandardCharsets.ISO_8859_1)
                .contains("golostext-cyrillic.woff2"));
        assertTrue(new String(templates.get("drawing").archive(), StandardCharsets.ISO_8859_1)
                .contains("caveat-cyrillic.woff2"));
        assertTrue(new String(templates.get("sticker").archive(), StandardCharsets.ISO_8859_1)
                .contains("oswald-cyrillic.woff2"));
        assertTrue(new String(templates.get("book").archive(), StandardCharsets.ISO_8859_1)
                .contains("photo.webp"));
    }

    @Test
    void readsACommonTemplateAndAnAuthorsOwn() {
        write("common/basic", INDEX, RULES);
        write("authors/900/mine", INDEX, RULES);

        final var templates = TemplateReader.readDirectory(root);

        assertEquals(Set.of("basic", "mine"), templates.keySet());
        assertEquals("Базовый", templates.get("basic").title());
        assertNull(templates.get("basic").owner());
        assertEquals(900L, (long) templates.get("mine").owner());
        assertTrue(templates.get("mine").availableTo(900));
        assertTrue(templates.get("basic").availableTo(901));
    }

    @Test
    void offersTheAuthorsOwnFirstThenTheCommonOnesByOrder() {
        write("common/beta", INDEX, rules(1, "Бета"));
        write("common/alpha", INDEX, rules(2, "Альфа"));
        write("authors/900/mine", INDEX, rules(2, "Своя"));
        write("authors/900/also-mine", INDEX, rules(1, "Ещё своя"));

        assertEquals(List.of("also-mine", "mine", "beta", "alpha"), offeredTo(900));
    }

    @Test
    void offersTemplatesOfOneOrderByTitle() {
        write("common/beta", INDEX, rules(1, "Бета"));
        write("common/alpha", INDEX, rules(1, "Альфа"));

        assertEquals(List.of("alpha", "beta"), offeredTo(900));
    }

    @Test
    void offersNoTemplateOfAnotherAuthor() {
        write("common/basic", INDEX, RULES);
        write("authors/900/mine", INDEX, rules(1, "Своя"));

        assertEquals(List.of("basic"), offeredTo(901));
    }

    @Test
    void offersNoMoreThanTheKeyboardHolds() {
        for (var n = 0; n <= TemplateService.OFFERED; n++) {
            write("common/set-" + (char) ('a' + n), INDEX, rules(n, "Набор " + n));
        }

        assertEquals(TemplateService.OFFERED, offeredTo(900).size());
    }

    @Test
    void failsOnAnOwnerThatIsNoTelegramId() {
        write("authors/nobody/mine", INDEX, RULES);

        assertEquals("template owner nobody is no telegram id", failure());
    }

    @Test
    void failsOnAMissingIndex() {
        write("common/basic", null, RULES);

        assertEquals("template basic has no index.html", failure());
    }

    @Test
    void failsOnAnEmptyIndex() {
        write("common/basic", "", RULES);

        assertEquals("template basic has no index.html", failure());
    }

    @Test
    void failsOnMissingRules() {
        write("common/basic", INDEX, null);

        assertEquals("template basic has no TEMPLATE.md", failure());
    }

    @Test
    void failsOnEmptyRules() {
        write("common/basic", INDEX, "");

        assertEquals("template basic has no TEMPLATE.md", failure());
    }

    @Test
    void failsOnRulesWithoutATitle() {
        write("common/basic", INDEX, "---\norder: 1\n---\n\nThe rules.\n");

        assertEquals("template basic has no title", failure());
    }

    @Test
    void failsOnRulesWithoutAnOrder() {
        write("common/basic", INDEX, "---\ntitle: Базовый\n---\n\nThe rules.\n");

        assertEquals("template basic has no order", failure());
    }

    @Test
    void failsOnAnOrderThatIsNoNumber() {
        write("common/basic", INDEX, "---\ntitle: Базовый\norder: first\n---\n\nThe rules.\n");

        assertEquals("template basic has order first that is no number", failure());
    }

    @Test
    void failsOnAKeyOfAnAuthorRepeatingACommonOne() {
        write("common/basic", INDEX, RULES);
        write("authors/900/basic", INDEX, RULES);

        assertEquals("template key basic is repeated", failure());
    }

    @Test
    void failsOnAKeyThatIsNoKey() {
        write("common/Basic", INDEX, RULES);

        assertEquals("template key Basic is not lowercase ASCII words joined with hyphens, at most 32 characters",
                failure());
    }

    @Test
    void failsOnAKeyTooLong() {
        final var key = "a".repeat(TemplateReader.KEY_LENGTH + 1);
        write("common/" + key, INDEX, RULES);

        assertEquals("template key %s is not lowercase ASCII words joined with hyphens, at most 32 characters"
                .formatted(key), failure());
    }

    private static String rules(final int order, final String title) {
        return "---\ntitle: %s\norder: %d\n---\n\nThe rules.\n".formatted(title, order);
    }

    private List<String> offeredTo(final long telegramId) {
        return TemplateService.offered(TemplateReader.readDirectory(root).values(), telegramId).stream()
                .map(Template::key)
                .toList();
    }

    private void write(final String directory, final String index, final String rules) {
        try {
            final var path = Files.createDirectories(root.resolve(directory));
            if (index != null) {
                Files.writeString(path.resolve(TemplateReader.INDEX), index);
            }
            if (rules != null) {
                Files.writeString(path.resolve(TemplateReader.RULES), rules);
            }
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private String failure() {
        return assertThrows(IllegalStateException.class, () -> TemplateReader.readDirectory(root)).getMessage();
    }
}
