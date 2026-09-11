package carouselbot.task;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

public record StatusView(long id, String title, Task.Status status, Instant takenAt, Instant finishedAt) {

    static StatusView of(final Task task) {
        return new StatusView(task.getId(), task.getTitle(), task.getStatus(), task.getTakenAt(),
                task.getFinishedAt());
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
