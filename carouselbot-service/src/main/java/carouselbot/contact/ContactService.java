package carouselbot.contact;

import carouselbot.author.Author;
import carouselbot.servicemessage.ServiceMessages;
import carouselbot.telegram.Card;
import carouselbot.telegram.Html;
import carouselbot.telegram.SendMessageRequest;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

@ApplicationScoped
@RequiredArgsConstructor
@Slf4j
public class ContactService {

    public static final String CONTACT = "Контакт";
    public static final String NO_CONTACT = "Не указан";

    private final ContactConfig config;
    private final ServiceMessages serviceMessages;

    public Optional<String> text() {
        return config.text().filter(text -> !text.isBlank());
    }

    public void report(final Author author) {
        serviceMessages.send(SendMessageRequest.of(author.getChatId(), reply()));
        log.info("Contact reported to author {}", author.getId());
    }

    String reply() {
        return Card.of(CONTACT, text().map(Html::escape).orElse(NO_CONTACT));
    }
}
