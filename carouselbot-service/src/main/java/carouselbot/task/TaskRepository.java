package carouselbot.task;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Page;
import io.quarkus.panache.common.Parameters;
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

    public long countAhead(final long id) {
        return count("(status = :inWork and id <> :id) or (status = :waiting and id < :id)",
                Parameters.with("id", id).and("inWork", Task.Status.IN_WORK).and("waiting", Task.Status.WAITING));
    }
}
