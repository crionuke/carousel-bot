package carouselbot.site;

import carouselbot.task.Task;

import java.util.List;
import java.util.stream.IntStream;

public record CarouselView(long id, String token, List<SlideView> slides) {

    public static final String HEADING = "Карусель №%d";
    public static final String DOWNLOAD_ALL = "Скачать все";
    public static final String PREVIOUS = "Предыдущий слайд";
    public static final String NEXT = "Следующий слайд";

    static final String ARCHIVE_URL = CarouselResource.PATH + "/%s/download";

    static CarouselView of(final Task task, final List<String> names) {
        return new CarouselView(task.getId(), task.getToken(),
                IntStream.range(0, names.size())
                        .mapToObj(i -> SlideView.of(task.getToken(), names.get(i), i + 1))
                        .toList());
    }

    public String heading() {
        return HEADING.formatted(id);
    }

    public String downloadAll() {
        return DOWNLOAD_ALL;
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
