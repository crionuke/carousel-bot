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

import static io.quarkus.scheduler.Scheduled.ConcurrentExecution.SKIP;

// Every reply the bot writes about itself goes out through here, and the Author's Message that prompted one is put
// on the same clock; a Carousel and the notice of a Failure are no Service Messages and go through TelegramApi
// itself.
@ApplicationScoped
@RequiredArgsConstructor
@Slf4j
public class ServiceMessages {

    private final ServiceMessageRepository repository;
    private final TelegramConfig config;
    @RestClient
    private final TelegramApi telegramApi;

    public void send(final SendMessageRequest request) {
        final var sent = telegramApi.sendMessage(request).result();
        if (sent == null || sent.messageId() == null) {
            log.warn("Service message in chat {} carries no id, its deletion is not scheduled", request.chatId());
            return;
        }
        expire(request.chatId(), sent.messageId());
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
    void sweep() {
        repository.findDue(Instant.now()).forEach(due -> delete(due.getChatId(), due.getTelegramMessageId()));
    }
}
