package carouselbot.telegram;

import carouselbot.author.Authors;
import carouselbot.log.Trace;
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

    @RestClient
    private final TelegramApi telegramApi;
    private final Authors authors;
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
                updates.forEach(this::handle);
                if (!updates.isEmpty()) {
                    lastUpdateId = updates.getLast().updateId();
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

    private void handle(final Update update) {
        try (var ignored = Trace.start()) {
            if (update.message() == null) {
                log.info("Update {} ignored: no message", update.updateId());
            } else {
                handleMessage(update.message());
            }
        } catch (final Exception e) {
            log.error("Handling update {} failed: {}", update.updateId(), e.getMessage(), e);
        }
    }

    private void handleMessage(final Message message) {
        if (message.from() == null) {
            log.info("Message ignored: no sender");
            return;
        }
        Trace.telegramId(message.from().id());
        if (!authors.includes(message.from().id())) {
            log.info("Message ignored: not from an Author");
            return;
        }
        // TODO: a Text from an Author becomes a Task; the Carousel comes back as one album.
        log.info("Text received: {} characters", message.text() == null ? 0 : message.text().length());
    }

    private void pause() {
        try {
            Thread.sleep(2000);
        } catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
