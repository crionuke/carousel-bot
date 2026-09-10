package carouselbot.author;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;

@ApplicationScoped
public class AuthorRepository implements PanacheRepository<Author> {

    public Optional<Author> findByTelegramId(final long telegramId) {
        return find("telegramId", telegramId).firstResultOptional();
    }

    public int balanceOf(final long id) {
        return getEntityManager().createQuery("select a.balance from Author a where a.id = ?1", Integer.class)
                .setParameter(1, id)
                .getSingleResult();
    }

    public boolean charge(final long id) {
        return update("balance = balance - 1 where id = ?1 and balance > 0", id) == 1;
    }

    public void refund(final long id) {
        update("balance = balance + 1 where id = ?1", id);
    }
}
