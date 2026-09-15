package carouselbot.task;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

public record StatusView(long id, String title, String token, String templateKey, Task.Status status, long ahead,
                         Instant takenAt, Instant finishedAt) {

    static StatusView of(final Task task, final long ahead) {
        return new StatusView(task.getId(), task.getTitle(), task.getToken(), task.getTemplateKey(), task.getStatus(),
                ahead, task.getTakenAt(), task.getFinishedAt());
    }

    public Optional<Duration> takenAgo() {
        return since(takenAt);
    }

    public Optional<Duration> finishedAgo() {
        return since(finishedAt);
    }

    private static Optional<Duration> since(final Instant moment) {
        return Optional.ofNullable(moment).map(from -> Duration.between(from, Instant.now()));
    }
}
