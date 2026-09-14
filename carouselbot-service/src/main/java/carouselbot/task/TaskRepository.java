package carouselbot.task;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class TaskRepository implements PanacheRepository<Task> {

    public List<Task> findAllOrderById() {
        return list("order by id");
    }

    public Optional<Task> findByMessageId(final long messageId) {
        return find("message.id", messageId).firstResultOptional();
    }

    public Optional<Task> findByToken(final String token) {
        return find("token", token).firstResultOptional();
    }

    public List<Task> findActiveByAuthorIdOrderById(final long authorId) {
        return list("message.authorId = ?1 and status in ?2 order by id", authorId,
                List.of(Task.Status.WAITING, Task.Status.IN_WORK));
    }

    public List<Task> findLastFinishedByAuthorId(final long authorId, final int limit) {
        return find("message.authorId = ?1 and status in ?2 order by finishedAt desc", authorId,
                List.of(Task.Status.DONE, Task.Status.FAILED)).page(Page.ofSize(limit)).list();
    }

    public List<Task> findAllByStatusOrderById(final Task.Status status) {
        return list("status = ?1 order by id", status);
    }

    public Optional<Task> findFirstByStatusOrderById(final Task.Status status) {
        return find("status = ?1 order by id", status).firstResultOptional();
    }

    public long countByStatus(final Task.Status status) {
        return count("status", status);
    }

    public long countByStatusAndIdLessThan(final Task.Status status, final long id) {
        return count("status = ?1 and id < ?2", status, id);
    }
}
