package carouselbot.message;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class MessageRepository implements PanacheRepository<Message> {

    public List<Message> findByAuthorIdOrderById(final long authorId) {
        return list("authorId = ?1 order by id", authorId);
    }

    public Optional<Message> findByIdAndAuthorId(final long id, final long authorId) {
        return find("id = ?1 and authorId = ?2", id, authorId).firstResultOptional();
    }
}
