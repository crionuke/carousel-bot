package carouselbot.task;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

public record StatusView(long id, String title, Task.Status status, Instant finishedAt) {

    public static final int TITLE_LENGTH = 60;
    public static final String CUT = "…";

    static StatusView of(final Task task) {
        return new StatusView(task.getId(), titleOf(task.getMessage().getText()), task.getStatus(),
                task.getFinishedAt());
    }

    public Optional<Duration> finishedAgo() {
        return Optional.ofNullable(finishedAt).map(finished -> Duration.between(finished, Instant.now()));
    }

    // Until the Worker titles a Task, the title is the head of the Text on one line.
    private static String titleOf(final String text) {
        final var line = text.strip().replaceAll("\\s+", " ");
        return line.length() <= TITLE_LENGTH ? line : line.substring(0, TITLE_LENGTH) + CUT;
    }
}
