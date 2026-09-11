package carouselbot.site;

import carouselbot.task.Task;

import java.util.List;

public record CarouselView(long id, String token, List<String> slides) {

    public static final String HEADING = "Карусель №%d";

    static CarouselView of(final Task task, final List<String> slides) {
        return new CarouselView(task.getId(), task.getToken(), slides);
    }

    public String heading() {
        return HEADING.formatted(id);
    }
}
