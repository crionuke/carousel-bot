package carouselbot.card;

import java.util.List;
import java.util.stream.Collectors;

public record Status(List<StatusLine> lines) implements Card {

    @Override
    public String head(final Language language) {
        return switch (language) {
            case RU -> "Задачи";
        };
    }

    @Override
    public String detail(final Language language) {
        if (lines.isEmpty()) {
            return switch (language) {
                case RU -> "Пока ни одной";
            };
        }
        return lines.stream().map(line -> line.text(language)).collect(Collectors.joining("\n"));
    }
}
