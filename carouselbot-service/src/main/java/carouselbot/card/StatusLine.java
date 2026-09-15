package carouselbot.card;

import carouselbot.task.StatusView;
import carouselbot.telegram.Html;

import java.util.Optional;

public record StatusLine(StatusView task, Optional<String> pageUrl, Optional<String> template) {

    public String text(final Language language) {
        return Card.join(Optional.of(line(language)), template.map(Html::escape));
    }

    private String line(final Language language) {
        return switch (language) {
            case RU -> "№%d «%s» — %s%s".formatted(task.id(), title(), status(language), suffix(language));
        };
    }

    private String title() {
        return pageUrl.map(url -> Html.link(task.title(), url)).orElseGet(() -> Html.escape(task.title()));
    }

    private String status(final Language language) {
        return switch (language) {
            case RU -> switch (task.status()) {
                case WAITING -> "в очереди";
                case IN_WORK -> "в работе";
                case DONE -> "готова";
                case FAILED -> "не выполнена";
            };
        };
    }

    private String suffix(final Language language) {
        return switch (language) {
            case RU -> switch (task.status()) {
                case WAITING -> task.ahead() == 0 ? "" : ", перед ней %d".formatted(task.ahead());
                case IN_WORK -> task.takenAgo().map(since -> ", взята %s".formatted(new Ago(since).text(language)))
                        .orElse("");
                case DONE, FAILED -> task.finishedAgo().map(since -> ", %s".formatted(new Ago(since).text(language)))
                        .orElse("");
            };
        };
    }
}
