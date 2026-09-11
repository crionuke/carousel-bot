package carouselbot.task;

public record NextTaskView(long id, Task.Status status, String templateKey) {

    static NextTaskView of(final Task task) {
        return new NextTaskView(task.getId(), task.getStatus(), task.getTemplateKey());
    }
}
