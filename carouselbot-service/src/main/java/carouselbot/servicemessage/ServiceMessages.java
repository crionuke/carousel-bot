package carouselbot.servicemessage;

import carouselbot.telegram.DeleteMessageRequest;
import carouselbot.telegram.SendMessageRequest;
import carouselbot.telegram.TelegramApi;
import carouselbot.telegram.TelegramConfig;
import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.time.Instant;
import java.util.Optional;

import static io.quarkus.scheduler.Scheduled.ConcurrentExecution.SKIP;

@ApplicationScoped
@RequiredArgsConstructor
@Slf4j
public class ServiceMessages {

    private final ServiceMessageRepository repository;
    private final TelegramConfig config;
    @RestClient
    private final TelegramApi telegramApi;

    public Optional<Long> send(final SendMessageRequest request) {
        final var sent = sendLasting(request);
        sent.ifPresent(messageId -> expire(request.chatId(), messageId));
        return sent;
    }

    public Optional<Long> sendLasting(final SendMessageRequest request) {
        final var sent = telegramApi.sendMessage(request).result();
        if (sent == null || sent.messageId() == null) {
            log.warn("Service message in chat {} carries no id, the bot cannot take it back", request.chatId());
            return Optional.empty();
        }
        return Optional.of(sent.messageId());
    }

    public void expire(final long chatId, final long messageId) {
        repository.schedule(chatId, messageId, Instant.now().plus(config.serviceMessageTtl()));
    }

    public void delete(final long chatId, final long messageId) {
        repository.forget(chatId, messageId);
        try {
            telegramApi.deleteMessage(new DeleteMessageRequest(chatId, messageId));
            log.info("Service message {} deleted in chat {}", messageId, chatId);
        } catch (final Exception e) {
            log.warn("Service message {} not deleted: {}", messageId, e.getMessage());
        }
    }

    @Scheduled(every = "1s", concurrentExecution = SKIP)
    void sweep() throws InterruptedException {
        final var due = repository.findDue(Instant.now()).iterator();
        while (due.hasNext()) {
            final var message = due.next();
            delete(message.getChatId(), message.getTelegramMessageId());
            if (due.hasNext()) {
                Thread.sleep(config.serviceMessageDeletePause());
            }
        }
    }
}
