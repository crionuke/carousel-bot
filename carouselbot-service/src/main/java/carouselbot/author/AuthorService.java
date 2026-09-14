package carouselbot.author;

import carouselbot.balance.BalanceConfig;
import carouselbot.servicemessage.ServiceMessages;
import carouselbot.telegram.Card;
import carouselbot.telegram.SendMessageRequest;
import carouselbot.telegram.User;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@ApplicationScoped
@RequiredArgsConstructor
@Slf4j
public class AuthorService {

    public static final String SEND_TEXT = "Пришли текст";
    public static final String INVITATION = Card.of(SEND_TEXT,
            "Соберу из него карусель — до десяти PNG-слайдов одним альбомом, за несколько минут");

    private final AuthorRepository repository;
    private final BalanceConfig balance;
    private final ServiceMessages serviceMessages;

    @Transactional
    public Author record(final User from, final long chatId) {
        return repository.findByTelegramId(from.id())
                .map(author -> refresh(author, from))
                .orElseGet(() -> create(from, chatId));
    }

    public void greet(final Author author) {
        serviceMessages.send(SendMessageRequest.of(author.getChatId(), INVITATION));
        log.info("Invitation sent to author {}", author.getId());
    }

    @Transactional
    public int balanceOf(final long authorId) {
        return repository.balanceOf(authorId);
    }

    @Transactional
    public boolean charge(final long authorId) {
        final var charged = repository.charge(authorId);
        if (charged) {
            log.info("Author {} charged one carousel", authorId);
        } else {
            log.info("Author {} has no carousel to spend", authorId);
        }
        return charged;
    }

    @Transactional
    public void refund(final long authorId) {
        repository.refund(authorId);
        log.info("Author {} refunded one carousel", authorId);
    }

    private Author refresh(final Author author, final User from) {
        if (author.refreshProfile(from)) {
            log.info("Author {} profile updated", author.getId());
        }
        return author;
    }

    private Author create(final User from, final long chatId) {
        final var author = new Author(from, chatId, balance.initial());
        repository.persist(author);
        log.info("Author {} recorded with chat {} and {} carousels", author.getId(), chatId, author.getBalance());
        return author;
    }
}
