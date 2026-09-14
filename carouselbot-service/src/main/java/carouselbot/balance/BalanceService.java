package carouselbot.balance;

import carouselbot.author.Author;
import carouselbot.author.AuthorService;
import carouselbot.contact.ContactService;
import carouselbot.servicemessage.ServiceMessages;
import carouselbot.telegram.SendMessageRequest;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@ApplicationScoped
@RequiredArgsConstructor
@Slf4j
public class BalanceService {

    public static final String LEFT = "Баланс: %d %s.";
    public static final String EMPTY = "Баланс исчерпан.";
    public static final String EMPTY_WITH_CONTACT = "Баланс исчерпан. Пополнение по запросу: %s.";
    public static final String REMAINING = "Остаток: %d %s.";

    private final AuthorService authors;
    private final ContactService contacts;
    private final ServiceMessages serviceMessages;

    public static String carousels(final int count) {
        if (count % 100 >= 11 && count % 100 <= 14) {
            return "каруселей";
        }
        return switch (count % 10) {
            case 1 -> "карусель";
            case 2, 3, 4 -> "карусели";
            default -> "каруселей";
        };
    }

    public boolean isEmpty(final Author author) {
        return authors.balanceOf(author.getId()) == 0;
    }

    public boolean charge(final long authorId) {
        return authors.charge(authorId);
    }

    public void refund(final long authorId) {
        authors.refund(authorId);
    }

    public String remaining(final Author author) {
        final var left = authors.balanceOf(author.getId());
        return " " + REMAINING.formatted(left, carousels(left));
    }

    public void report(final Author author) {
        final var left = authors.balanceOf(author.getId());
        send(author, left == 0 ? emptyText() : LEFT.formatted(left, carousels(left)));
        log.info("Balance reported to author {}", author.getId());
    }

    public void reportEmpty(final Author author) {
        send(author, emptyText());
        log.info("Author {} told the balance is empty", author.getId());
    }

    private String emptyText() {
        return contacts.text().map(EMPTY_WITH_CONTACT::formatted).orElse(EMPTY);
    }

    private void send(final Author author, final String text) {
        serviceMessages.send(new SendMessageRequest(author.getChatId(), text));
    }
}
