package carouselbot.servicemessage;

import carouselbot.BotApiMock;
import carouselbot.card.Contact;
import carouselbot.card.Language;
import carouselbot.telegram.TelegramConfig;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.jsonResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.matchingJsonPath;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
@QuarkusTestResource(BotApiMock.class)
class ServiceMessageTest {

    static final long TELEGRAM_ID = 700;
    static final long SWEPT_CHAT_ID = 701;
    static final long REFUSED_CHAT_ID = 702;
    static final long PACED_CHAT_ID = 703;
    static final long SWEPT_MESSAGE_ID = 70001;
    static final long REFUSED_MESSAGE_ID = 70002;
    static final long FIRST_PACED_MESSAGE_ID = 70003;
    static final long SECOND_PACED_MESSAGE_ID = 70004;

    @Inject
    ServiceMessageRepository repository;

    @Inject
    TelegramConfig config;

    @Test
    void aCommandAndTheServiceReplyToItAreBothScheduledForDeletion() {
        final var commandId = sendText(TELEGRAM_ID, "/contact");

        awaitReply(TELEGRAM_ID, new Contact(Optional.of(BotApiMock.CONTACT_TEXT)).render(Language.RU));
        final var scheduled = awaitScheduled(TELEGRAM_ID, commandId);
        assertTrue(scheduled.getDeleteAt().isAfter(Instant.now()));
        assertTrue(scheduled.getDeleteAt().isBefore(Instant.now().plus(config.serviceMessageTtl())));
        await().until(() -> count(TELEGRAM_ID) == 2);
    }

    @Test
    void aDueServiceMessageIsDeletedAndForgotten() {
        schedule(SWEPT_CHAT_ID, SWEPT_MESSAGE_ID);

        awaitDeleted(SWEPT_CHAT_ID, SWEPT_MESSAGE_ID);
        awaitForgotten(SWEPT_CHAT_ID);
    }

    @Test
    void aDeleteTelegramRefusesIsSwallowed() {
        BotApiMock.server.stubFor(post(urlPathEqualTo("/deleteMessage")).atPriority(1)
                .withRequestBody(matchingJsonPath("$.message_id", equalTo(String.valueOf(REFUSED_MESSAGE_ID))))
                .willReturn(jsonResponse("{\"ok\":false,\"error_code\":400,"
                        + "\"description\":\"Bad Request: message to delete not found\"}", 400)));

        schedule(REFUSED_CHAT_ID, REFUSED_MESSAGE_ID);

        awaitDeleted(REFUSED_CHAT_ID, REFUSED_MESSAGE_ID);
        awaitForgotten(REFUSED_CHAT_ID);
    }

    @Test
    void twoDueServiceMessagesAreDeletedAPauseApart() {
        schedule(PACED_CHAT_ID, FIRST_PACED_MESSAGE_ID);
        schedule(PACED_CHAT_ID, SECOND_PACED_MESSAGE_ID);

        awaitDeleted(PACED_CHAT_ID, FIRST_PACED_MESSAGE_ID);
        awaitDeleted(PACED_CHAT_ID, SECOND_PACED_MESSAGE_ID);
        final var deletes = BotApiMock.server.findAll(postRequestedFor(urlPathEqualTo("/deleteMessage"))
                .withRequestBody(matchingJsonPath("$.chat_id", equalTo(String.valueOf(PACED_CHAT_ID)))));
        assertEquals(2, deletes.size());
        final var apart = Duration.between(deletes.get(0).getLoggedDate().toInstant(),
                deletes.get(1).getLoggedDate().toInstant());
        assertTrue(apart.compareTo(config.serviceMessageDeletePause()) >= 0, "deleted %s apart".formatted(apart));
    }

    private void schedule(final long chatId, final long messageId) {
        repository.schedule(chatId, messageId, Instant.now().minusSeconds(1));
    }

    private long sendText(final long telegramId, final String text) {
        final var messageId = BotApiMock.messageIds.incrementAndGet();
        final var updateId = BotApiMock.updateIds.incrementAndGet();
        BotApiMock.server.stubFor(get(urlPathEqualTo("/getUpdates"))
                .withQueryParam("offset", equalTo(String.valueOf(updateId)))
                .willReturn(okJson("{\"ok\":true,\"result\":[%s]}".formatted(
                        ("{\"update_id\":%d,\"message\":{\"message_id\":%d,\"text\":\"%s\","
                                + "\"from\":{\"id\":%d},\"chat\":{\"id\":%d,\"type\":\"private\"}}}")
                                .formatted(updateId, messageId, text, telegramId, telegramId)))));
        return messageId;
    }

    private void awaitReply(final long chatId, final String text) {
        await().untilAsserted(() -> BotApiMock.server.verify(1, postRequestedFor(urlPathEqualTo("/sendMessage"))
                .withRequestBody(matchingJsonPath("$.chat_id", equalTo(String.valueOf(chatId))))
                .withRequestBody(matchingJsonPath("$.text", equalTo(text)))));
    }

    private ServiceMessage awaitScheduled(final long chatId, final long messageId) {
        return await().until(() -> QuarkusTransaction.requiringNew()
                        .call(() -> repository.find("chatId = ?1 and telegramMessageId = ?2", chatId, messageId)
                                .firstResultOptional()),
                Optional::isPresent).orElseThrow();
    }

    private void awaitDeleted(final long chatId, final long messageId) {
        await().untilAsserted(() -> BotApiMock.server.verify(1, postRequestedFor(urlPathEqualTo("/deleteMessage"))
                .withRequestBody(equalToJson("{\"chat_id\":%d,\"message_id\":%d}".formatted(chatId, messageId)))));
    }

    private long count(final long chatId) {
        return QuarkusTransaction.requiringNew().call(() -> repository.count("chatId", chatId));
    }

    private void awaitForgotten(final long chatId) {
        await().until(() -> count(chatId) == 0);
    }
}
