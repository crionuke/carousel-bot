package carouselbot.task;

import java.time.Instant;

public record TaskView(long id, Task.Status status, String reason, Instant createdAt, String text) {

    static TaskView of(final Task task) {
        return new TaskView(task.getId(), task.getStatus(), task.getReason(), task.getCreatedAt(),
                task.getMessage().getText());
    }
}
