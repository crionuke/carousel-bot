package carouselbot.site;

import carouselbot.task.Task;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

public record CarouselView(long id, String token, String title, String shareUrl, List<SlideView> slides) {

    public static final String HEADING = "Карусель №%d";
    public static final String NUMBER = "№%d";
    public static final String DOWNLOAD_ALL = "Скачать все";
    public static final String SAVE_ALL = "Сохранить все";
    public static final String SHARE = "Поделиться";
    public static final String SAVING = "Сохраняю";
    public static final String FAILED = "Не вышло";
    public static final String PREVIOUS = "Предыдущий слайд";
    public static final String NEXT = "Следующий слайд";

    static final String ARCHIVE_URL = CarouselResource.PATH + "/%s/download";

    // The title is the Worker's own line or nothing: Task.getTitle falls back to the head of the
    // Text, and that fallback on a Page would hand the Text to whoever holds the link.
    static CarouselView of(final Task task, final List<String> names, final Optional<String> shareUrl) {
        return new CarouselView(task.getId(), task.getToken(), task.getWrittenTitle().orElse(null),
                shareUrl.orElse(null),
                IntStream.range(0, names.size())
                        .mapToObj(i -> SlideView.of(task.getId(), task.getToken(), names.get(i), i + 1))
                        .toList());
    }

    public String heading() {
        return named() ? title : HEADING.formatted(id);
    }

    public boolean named() {
        return title != null;
    }

    public String number() {
        return NUMBER.formatted(id);
    }

    public String downloadAll() {
        return DOWNLOAD_ALL;
    }

    public String saveAll() {
        return SAVE_ALL;
    }

    public boolean shared() {
        return shareUrl != null;
    }

    public String share() {
        return SHARE;
    }

    public String saving() {
        return SAVING;
    }

    public String failed() {
        return FAILED;
    }

    public String previous() {
        return PREVIOUS;
    }

    public String next() {
        return NEXT;
    }

    public String archiveUrl() {
        return ARCHIVE_URL.formatted(token);
    }
}
