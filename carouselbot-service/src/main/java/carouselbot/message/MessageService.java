package carouselbot.message;

import carouselbot.author.Author;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@ApplicationScoped
@AllArgsConstructor
@Slf4j
public class MessageService {

    private final MessageRepository repository;

    @Transactional
    public Message record(final Author author, final carouselbot.telegram.Message received, final String payload) {
        final var message = new Message(author.getId(), received.chat().id(), received.messageId(), received.text(),
                payload);
        repository.persist(message);
        log.info("Message {} stored for author {}", message.getId(), author.getId());
        return message;
    }
}
