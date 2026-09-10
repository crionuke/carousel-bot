package carouselbot.task;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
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
