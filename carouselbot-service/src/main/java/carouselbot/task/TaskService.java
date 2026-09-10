package carouselbot.task;

import carouselbot.message.Message;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@ApplicationScoped
@AllArgsConstructor
@Slf4j
public class TaskService {

    private final TaskRepository repository;
    private final SlideRepository slides;

    @Transactional
    public Task create(final Message message) {
        final var task = new Task(message);
        repository.persist(task);
        log.info("Task {} created from message {}", task.getId(), message.getId());
        return task;
    }

    @Transactional
    public Optional<Task> getByMessageId(final long messageId) {
        return repository.findByMessageId(messageId);
    }

    @Transactional
    public long countAhead(final Task task) {
        return repository.countByStatus(Task.Status.IN_WORK)
                + repository.countByStatusAndIdLessThan(Task.Status.WAITING, task.getId());
    }

    @Transactional
    public List<TaskView> listAll() {
        return repository.findAllOrderById().stream()
                .map(task -> TaskView.of(task, slides.findNamesByTaskIdOrderByName(task.getId())))
                .toList();
    }

    @Transactional
    public Optional<NextTaskView> takeNext() {
        return repository.findFirstByStatusOrderById(Task.Status.IN_WORK)
                .or(() -> repository.findFirstByStatusOrderById(Task.Status.WAITING).map(this::take))
                .map(NextTaskView::of);
    }

    @Transactional
    public String getText(final long id) {
        return getRequired(id).getMessage().getText();
    }

    @Transactional
    public Optional<String> complete(final long id, final List<SlideSpec> result) {
        final var task = getRequired(id);
        try {
            Carousel.require(result);
        } catch (final ResultRejectedException e) {
            task.fail(e.getMessage());
            log.warn("Task {} failed: {}", id, e.getMessage());
            return Optional.of(e.getMessage());
        }
        task.complete();
        result.forEach(slide -> slides.persist(new Slide(task, slide)));
        log.info("Task {} done: {} slides stored", id, result.size());
        return Optional.empty();
    }

    @Transactional
    public List<Slide> listSlides(final long id) {
        return slides.findByTaskIdOrderByName(id);
    }

    @Transactional
    public void fail(final long id, final String reason) {
        getRequired(id).fail(reason);
        log.warn("Task {} failed: {}", id, reason);
    }

    private Task take(final Task task) {
        task.take();
        log.info("Task {} handed out", task.getId());
        return task;
    }

    @Transactional
    public Task getRequired(final long id) {
        return repository.findByIdOptional(id)
                .orElseThrow(() -> new NoSuchElementException("Task %d does not exist".formatted(id)));
    }
}
