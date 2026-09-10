package carouselbot.telegram;

import carouselbot.admin.Admins;
import carouselbot.author.AuthorService;
import carouselbot.log.Trace;
import carouselbot.message.MessageService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.runtime.ShutdownEvent;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@ApplicationScoped
@RequiredArgsConstructor
@Slf4j
public class UpdatePoller {

    static final String START = "/start";

    @RestClient
    private final TelegramApi telegramApi;
    private final ObjectMapper objectMapper;
    private final Admins admins;
    private final AuthorService authors;
    private final MessageService messages;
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
            if (update.message() == null) {
                log.info("Update {} ignored: no message", updateId);
            } else {
                handleMessage(update.message(), payload.toString());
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
        messages.record(author, message, payload);
        final var text = message.text() == null ? "" : message.text();
        if (isStart(text)) {
            authors.greet(author);
        } else if (admins.includes(author.getTelegramId())) {
            log.info("Text received: {} characters", text.length());
        } else {
            authors.decline(author);
        }
    }

    private boolean isStart(final String text) {
        return text.equals(START) || text.startsWith(START + " ");
    }

    private void pause() {
        try {
            Thread.sleep(2000);
        } catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
