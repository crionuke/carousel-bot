package carouselbot.balance;

import carouselbot.author.Author;
import carouselbot.author.AuthorService;
import carouselbot.card.Balance;
import carouselbot.card.BalanceEmpty;
import carouselbot.card.Card;
import carouselbot.card.Language;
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

    private final AuthorService authors;
    private final ContactService contacts;
    private final ServiceMessages serviceMessages;

    public boolean isEmpty(final Author author) {
        return authors.balanceOf(author.getId()) == 0;
    }

    public boolean charge(final long authorId) {
        return authors.charge(authorId);
    }

    public void refund(final long authorId) {
        authors.refund(authorId);
    }

    public int left(final Author author) {
        return authors.balanceOf(author.getId());
    }

    public void report(final Author author) {
        final var left = left(author);
        send(author, left == 0 ? empty() : new Balance(left));
        log.info("Balance reported to author {}", author.getId());
    }

    public void reportEmpty(final Author author) {
        send(author, empty());
        log.info("Author {} told the balance is empty", author.getId());
    }

    private BalanceEmpty empty() {
        return new BalanceEmpty(contacts.text());
    }

    private void send(final Author author, final Card card) {
        serviceMessages.send(SendMessageRequest.of(author.getChatId(), card.render(Language.RU)));
    }
}
