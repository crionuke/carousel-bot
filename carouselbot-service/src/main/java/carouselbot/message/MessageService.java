package carouselbot.message;

import carouselbot.author.Author;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

@ApplicationScoped
@AllArgsConstructor
@Slf4j
public class MessageService {

    private final MessageRepository repository;

    @Transactional
    public Message record(final Author author, final carouselbot.telegram.Message received, final String payload) {
        return record(new Message(author.getId(), received.chat().id(), received.messageId(), received.text(),
                payload), author);
    }

    @Transactional
    public Message recordPress(final Author author, final long chatId, final String payload) {
        return record(new Message(author.getId(), chatId, null, null, payload), author);
    }

    @Transactional
    public Optional<Message> getText(final long id, final Author author) {
        return repository.findByIdAndAuthorId(id, author.getId()).filter(message -> message.getText() != null);
    }

    private Message record(final Message message, final Author author) {
        repository.persist(message);
        log.info("Message {} stored for author {}", message.getId(), author.getId());
        return message;
    }
}
