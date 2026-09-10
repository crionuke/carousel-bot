package carouselbot.message;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class MessageRepository implements PanacheRepository<Message> {

    public List<Message> findByAuthorIdOrderById(final long authorId) {
        return list("authorId = ?1 order by id", authorId);
    }
}
