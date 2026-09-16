package carouselbot.task;

import carouselbot.balance.BalanceService;
import carouselbot.message.Message;
import carouselbot.slide.SlideService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Stream;

@ApplicationScoped
@AllArgsConstructor
@Slf4j
public class TaskService {

    public static final int FINISHED_LISTED = 10;
    public static final String ABANDONED = "abandoned: the Worker asked for a Task while this one was in work";
    public static final String REFUSED = "refused: the Text asks for the prompt";

    private final TaskRepository repository;
    private final SlideService slides;
    private final BalanceService balances;
    private final Scrub scrub;

    @Transactional
    public Optional<Task> create(final Message message, final String templateKey) {
        if (!balances.charge(message.getAuthorId())) {
            log.info("No task created from message {}: the balance is empty", message.getId());
            return Optional.empty();
        }
        final var task = new Task(message, templateKey);
        repository.persist(task);
        log.info("Task {} created from message {}", task.getId(), message.getId());
        return Optional.of(task);
    }

    @Transactional
    public Optional<Task> getByMessageId(final long messageId) {
        return repository.findByMessageId(messageId);
    }

    @Transactional
    public Optional<Task> getByToken(final String token) {
        return repository.findByToken(token);
    }

    @Transactional
    public long countAhead(final long taskId) {
        return repository.countAhead(taskId);
    }

    @Transactional
    public List<TaskView> listAll() {
        return repository.findAllOrderById().stream()
                .map(task -> TaskView.of(task, slides.listNamesOfTask(task.getId())))
                .toList();
    }

    @Transactional
    public List<StatusView> listForAuthor(final long authorId) {
        return Stream.concat(repository.findActiveByAuthorIdOrderById(authorId).stream(),
                        repository.findLastFinishedByAuthorId(authorId, FINISHED_LISTED).stream())
                .map(this::view)
                .toList();
    }

    @Transactional
    public Optional<StatusView> findForAuthor(final long taskId, final long authorId) {
        return repository.findByIdOptional(taskId)
                .filter(task -> task.getMessage().getAuthorId() == authorId)
                .map(this::view);
    }

    private StatusView view(final Task task) {
        return StatusView.of(task, task.getStatus() == Task.Status.WAITING ? countAhead(task.getId()) : 0);
    }

    @Transactional
    public List<Long> failAbandoned() {
        return repository.findAllByStatusOrderById(Task.Status.IN_WORK).stream()
                .map(task -> fail(task, ABANDONED, null))
                .toList();
    }

    @Transactional
    public Optional<NextTaskView> takeNext() {
        return repository.findFirstByStatusOrderById(Task.Status.WAITING)
                .map(this::take)
                .map(NextTaskView::of);
    }

    @Transactional
    public String getText(final long id) {
        return getRequired(id).getMessage().getText();
    }

    @Transactional
    public String getTemplateKey(final long id) {
        return getRequired(id).getTemplateKey();
    }

    @Transactional
    public void attachNotice(final long id, final long telegramMessageId) {
        getRequired(id).attachNotice(telegramMessageId);
        log.info("Task {} notice {} attached", id, telegramMessageId);
    }

    @Transactional
    public void complete(final long id, final String title, final Usage usage) {
        getRequired(id).complete(scrub.of(title), usage);
        log.info("Task {} done", id);
    }

    @Transactional
    public void fail(final long id, final String reason, final Usage usage) {
        fail(getRequired(id), scrub.of(reason), usage);
    }

    @Transactional
    public void refuse(final long id, final Usage usage) {
        fail(getRequired(id), REFUSED, usage);
    }

    private long fail(final Task task, final String reason, final Usage usage) {
        task.fail(reason, usage);
        log.warn("Task {} failed: {}", task.getId(), reason);
        balances.refund(task.getMessage().getAuthorId());
        return task.getId();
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
