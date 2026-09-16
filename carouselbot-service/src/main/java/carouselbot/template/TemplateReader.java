package carouselbot.template;

import io.quarkus.runtime.util.ClassPathUtils;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Stream;

final class TemplateReader {

    static final String INDEX = "index.html";
    static final String RULES = "TEMPLATE.md";
    static final int KEY_LENGTH = 32;

    private static final String COMMON = "common";
    private static final String AUTHORS = "authors";
    private static final Pattern KEY = Pattern.compile("[a-z]+(-[a-z]+)*");
    private static final String FRONT_MATTER = "---";
    private static final String TITLE = "title:";
    private static final String ORDER = "order:";

    private TemplateReader() {
    }

    static Map<String, Template> readClasspath(final String root) {
        final var templates = new LinkedHashMap<String, Template>();
        try {
            ClassPathUtils.consumeAsPaths(root, path -> read(path, templates));
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
        return templates;
    }

    static Map<String, Template> readDirectory(final Path root) {
        final var templates = new LinkedHashMap<String, Template>();
        read(root, templates);
        return templates;
    }

    private static void read(final Path root, final Map<String, Template> templates) {
        Stream.concat(directories(root.resolve(COMMON)).map(directory -> of(directory, null)),
                        directories(root.resolve(AUTHORS)).flatMap(TemplateReader::owned))
                .forEach(template -> {
                    if (templates.put(template.key(), template) != null) {
                        throw new IllegalStateException("template key %s is repeated".formatted(template.key()));
                    }
                });
    }

    private static Stream<Template> owned(final Path author) {
        final var owner = ownerOf(author.getFileName().toString());
        return directories(author).map(directory -> of(directory, owner));
    }

    private static long ownerOf(final String telegramId) {
        try {
            return Long.parseLong(telegramId);
        } catch (final NumberFormatException e) {
            throw new IllegalStateException("template owner %s is no telegram id".formatted(telegramId));
        }
    }

    private static Stream<Path> directories(final Path parent) {
        if (!Files.isDirectory(parent)) {
            return Stream.empty();
        }
        try (var children = Files.list(parent)) {
            return children.filter(Files::isDirectory).sorted().toList().stream();
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static Template of(final Path directory, final Long owner) {
        final var key = directory.getFileName().toString();
        if (key.length() > KEY_LENGTH || !KEY.matcher(key).matches()) {
            throw new IllegalStateException(
                    "template key %s is not lowercase ASCII words joined with hyphens, at most %d characters"
                            .formatted(key, KEY_LENGTH));
        }
        require(directory, key, INDEX);
        final var rules = require(directory, key, RULES);
        return new Template(key, titleOf(rules, key), orderOf(rules, key), owner, Tar.of(directory), rules);
    }

    private static String require(final Path directory, final String key, final String name) {
        final var file = directory.resolve(name);
        try {
            final var content = Files.isRegularFile(file) ? Files.readString(file) : "";
            if (content.isBlank()) {
                throw new IllegalStateException("template %s has no %s".formatted(key, name));
            }
            return content;
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String titleOf(final String rules, final String key) {
        return frontMatterOf(rules, TITLE)
                .orElseThrow(() -> new IllegalStateException("template %s has no title".formatted(key)));
    }

    private static int orderOf(final String rules, final String key) {
        final var order = frontMatterOf(rules, ORDER)
                .orElseThrow(() -> new IllegalStateException("template %s has no order".formatted(key)));
        try {
            return Integer.parseInt(order);
        } catch (final NumberFormatException e) {
            throw new IllegalStateException("template %s has order %s that is no number".formatted(key, order));
        }
    }

    private static Optional<String> frontMatterOf(final String rules, final String field) {
        final var lines = rules.lines().toList();
        if (FRONT_MATTER.equals(lines.getFirst().strip())) {
            for (final var line : lines.subList(1, lines.size())) {
                if (FRONT_MATTER.equals(line.strip())) {
                    break;
                }
                if (line.startsWith(field) && !line.substring(field.length()).isBlank()) {
                    return Optional.of(line.substring(field.length()).strip());
                }
            }
        }
        return Optional.empty();
    }
}
