package carouselbot.telegram;

import carouselbot.author.AuthorService;
import carouselbot.balance.BalanceService;
import carouselbot.carousel.CarouselService;
import carouselbot.contact.ContactService;
import carouselbot.log.Trace;
import carouselbot.message.MessageService;
import carouselbot.servicemessage.ServiceMessages;
import carouselbot.status.StatusService;
import carouselbot.text.TextService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.runtime.ShutdownEvent;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.util.Optional;

@ApplicationScoped
@RequiredArgsConstructor
@Slf4j
public class UpdatePoller {

    static final String START = "/start";
    static final String BALANCE = "/balance";
    static final String CONTACT = "/contact";
    static final String STATUS = "/status";

    @RestClient
    private final TelegramApi telegramApi;
    private final ObjectMapper objectMapper;
    private final AuthorService authors;
    private final BalanceService balances;
    private final CarouselService carousels;
    private final ContactService contacts;
    private final MessageService messages;
    private final ServiceMessages serviceMessages;
    private final StatusService statuses;
    private final TextService texts;
    private final TelegramConfig config;

    private volatile boolean running;
    private Thread thread;

    void onStart(@Observes final StartupEvent event) {
        running = true;
        thread = Thread.ofVirtual().name("telegram-poller").start(this::poll);
    }

    void onStop(@Observes final ShutdownEvent event) {
        running = false;
        thread.interrupt();
    }

    private void poll() {
        var lastUpdateId = 0L;
        var failures = 0;
        while (running) {
            try {
                final var updates = telegramApi.getUpdates(lastUpdateId + 1, config.pollTimeout()).result();
                if (failures > 0) {
                    log.info("Polling recovered after {} failures", failures);
                    failures = 0;
                }
                for (final var payload : updates) {
                    lastUpdateId = handle(payload);
                }
            } catch (final Exception e) {
                if (!running) {
                    return;
                }
                if (failures++ == 0) {
                    log.error("Polling failed: {}", e.getMessage(), e);
                }
                pause();
            }
        }
    }

    private long handle(final JsonNode payload) {
        final var updateId = payload.path("update_id").asLong();
        try (var ignored = Trace.start()) {
            final var update = objectMapper.treeToValue(payload, Update.class);
            if (update.callbackQuery() != null) {
                handlePress(update.callbackQuery(), payload.toString());
            } else if (update.message() != null) {
                handleMessage(update.message(), payload.toString());
            } else {
                log.info("Update {} ignored: no message", updateId);
            }
        } catch (final Exception e) {
            log.error("Handling update {} failed: {}", updateId, e.getMessage(), e);
        }
        return updateId;
    }

    private void handleMessage(final Message message, final String payload) {
        if (message.from() == null) {
            log.info("Message ignored: no sender");
            return;
        }
        Trace.telegramId(message.from().id());
        if (!message.chat().isPrivate()) {
            log.info("Message ignored: not a private chat");
            return;
        }
        final var author = authors.record(message.from(), message.chat().id());
        final var recorded = messages.record(author, message, payload);
        final var text = message.text() == null ? "" : message.text();
        if (isText(text)) {
            texts.confirm(author, recorded);
            return;
        }
        if (isCommand(text, START)) {
            authors.greet(author);
            parameterOf(text).ifPresent(token -> carousels.share(author, token));
        } else if (isCommand(text, BALANCE)) {
            balances.report(author);
        } else if (isCommand(text, CONTACT)) {
            contacts.report(author);
        } else if (isCommand(text, STATUS)) {
            statuses.report(author);
        } else {
            texts.askForText(author);
        }
        serviceMessages.expire(message.chat().id(), message.messageId());
    }

    private void handlePress(final CallbackQuery query, final String payload) {
        if (query.from() == null) {
            log.info("Press ignored: no sender");
            return;
        }
        Trace.telegramId(query.from().id());
        if (query.message() == null || !query.message().chat().isPrivate()) {
            log.info("Press ignored: no message or not a private chat");
            return;
        }
        final var chatId = query.message().chat().id();
        final var author = authors.record(query.from(), chatId);
        messages.recordPress(author, chatId, payload);
        if (StatusService.handles(query.data())) {
            statuses.refresh(author, query);
        } else {
            texts.launch(author, query);
        }
    }

    private boolean isText(final String text) {
        return !text.isEmpty() && !isCommand(text);
    }

    private boolean isCommand(final String text) {
        return isCommand(text, START) || isCommand(text, BALANCE) || isCommand(text, CONTACT)
                || isCommand(text, STATUS);
    }

    private boolean isCommand(final String text, final String command) {
        final var head = text.split(" ", 2)[0];
        return head.equals(command) || head.startsWith(command + "@");
    }

    private static Optional<String> parameterOf(final String text) {
        final var parts = text.split(" ", 2);
        return parts.length < 2 || parts[1].isBlank() ? Optional.empty() : Optional.of(parts[1].strip());
    }

    private void pause() {
        try {
            Thread.sleep(2000);
        } catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
