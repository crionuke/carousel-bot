package carouselbot.author;

import carouselbot.admin.Admins;
import carouselbot.telegram.SendMessageRequest;
import carouselbot.telegram.TelegramApi;
import carouselbot.telegram.User;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@ApplicationScoped
@RequiredArgsConstructor
@Slf4j
public class AuthorService {

    public static final String INVITATION = """
            Пришли текст — я соберу из него карусель: до десяти PNG-слайдов одним альбомом. \
            Это займёт несколько минут.""";
    public static final String CLOSED = "Бот работает в закрытом режиме: доступ выдаётся вручную.";

    private final AuthorRepository repository;
    private final Admins admins;
    @RestClient
    private final TelegramApi telegramApi;

    @Transactional
    public Author record(final User from, final long chatId) {
        return repository.findByTelegramId(from.id())
                .map(author -> refresh(author, from))
                .orElseGet(() -> create(from, chatId));
    }

    public void greet(final Author author) {
        if (admins.includes(author.getTelegramId())) {
            send(author, INVITATION);
            log.info("Invitation sent to author {}", author.getId());
        } else {
            decline(author);
        }
    }

    public void decline(final Author author) {
        send(author, CLOSED);
        log.info("Author {} declined", author.getId());
    }

    private Author refresh(final Author author, final User from) {
        if (author.refreshProfile(from)) {
            log.info("Author {} profile updated", author.getId());
        }
        return author;
    }

    private Author create(final User from, final long chatId) {
        final var author = new Author(from, chatId);
        repository.persist(author);
        log.info("Author {} recorded with chat {}", author.getId(), chatId);
        return author;
    }

    private void send(final Author author, final String text) {
        telegramApi.sendMessage(new SendMessageRequest(author.getChatId(), text));
    }
}
