package carouselbot.contact;

import carouselbot.author.Author;
import carouselbot.telegram.SendMessageRequest;
import carouselbot.telegram.TelegramApi;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.util.Optional;

@ApplicationScoped
@RequiredArgsConstructor
@Slf4j
public class ContactService {

    public static final String CONTACT = "Связаться можно здесь: %s.";
    public static final String NO_CONTACT = "Контакт не указан.";

    private final ContactConfig config;
    @RestClient
    private final TelegramApi telegramApi;

    public Optional<String> text() {
        return config.text().filter(text -> !text.isBlank());
    }

    public void report(final Author author) {
        telegramApi.sendMessage(new SendMessageRequest(author.getChatId(), reply()));
        log.info("Contact reported to author {}", author.getId());
    }

    String reply() {
        return text().map(CONTACT::formatted).orElse(NO_CONTACT);
    }
}
