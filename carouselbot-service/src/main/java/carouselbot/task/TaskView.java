package carouselbot.task;

import java.time.Instant;
import java.util.List;

public record TaskView(long id, Task.Status status, String reason, Instant createdAt, String text,
                       List<String> slides) {

    static TaskView of(final Task task, final List<String> slides) {
        return new TaskView(task.getId(), task.getStatus(), task.getReason(), task.getCreatedAt(),
                task.getMessage().getText(), slides);
    }
}
