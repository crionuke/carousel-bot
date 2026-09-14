package carouselbot.contact;

import carouselbot.author.Author;
import carouselbot.card.Contact;
import carouselbot.card.Language;
import carouselbot.servicemessage.ServiceMessages;
import carouselbot.telegram.SendMessageRequest;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

@ApplicationScoped
@RequiredArgsConstructor
@Slf4j
public class ContactService {

    private final ContactConfig config;
    private final ServiceMessages serviceMessages;

    public Optional<String> text() {
        return config.text().filter(text -> !text.isBlank());
    }

    public void report(final Author author) {
        serviceMessages.send(SendMessageRequest.of(author.getChatId(), card().render(Language.RU)));
        log.info("Contact reported to author {}", author.getId());
    }

    Contact card() {
        return new Contact(text());
    }
}
