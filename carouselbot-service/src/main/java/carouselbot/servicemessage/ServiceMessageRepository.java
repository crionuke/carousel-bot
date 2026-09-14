package carouselbot.servicemessage;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.time.Instant;
import java.util.List;

@ApplicationScoped
public class ServiceMessageRepository implements PanacheRepository<ServiceMessage> {

    @Transactional
    public void schedule(final long chatId, final long telegramMessageId, final Instant deleteAt) {
        final var redated = update("deleteAt = ?1, updatedAt = ?1 where chatId = ?2 and telegramMessageId = ?3",
                deleteAt, chatId, telegramMessageId);
        if (redated == 0) {
            persist(new ServiceMessage(chatId, telegramMessageId, deleteAt));
        }
    }

    @Transactional
    public List<ServiceMessage> findDue(final Instant now) {
        return list("deleteAt <= ?1 order by deleteAt", now);
    }

    @Transactional
    public void forget(final long chatId, final long telegramMessageId) {
        delete("chatId = ?1 and telegramMessageId = ?2", chatId, telegramMessageId);
    }
}
