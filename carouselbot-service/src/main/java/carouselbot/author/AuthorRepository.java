package carouselbot.author;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;

@ApplicationScoped
public class AuthorRepository implements PanacheRepository<Author> {

    public Optional<Author> findByTelegramId(final long telegramId) {
        return find("telegramId", telegramId).firstResultOptional();
    }
}
