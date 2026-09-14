package carouselbot;

import carouselbot.author.Author;
import carouselbot.author.AuthorRepository;
import carouselbot.author.AuthorService;
import carouselbot.message.Message;
import carouselbot.message.MessageRepository;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Objects;

import static com.github.tomakehurst.wiremock.client.WireMock.aMultipart;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.matchingJsonPath;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
@QuarkusTestResource(BotApiMock.class)
class StartTest {

    @Inject
    AuthorRepository authors;

    @Inject
    MessageRepository messages;

    @Test
    void adminStartIsInvited() {
        sendUpdate(message(BotApiMock.ADMIN_TELEGRAM_ID, "/start",
                "{\"id\":1,\"username\":\"admin\",\"language_code\":\"en-US\"}"));

        final var author = awaitAuthor(BotApiMock.ADMIN_TELEGRAM_ID);
        assertEquals(BotApiMock.ADMIN_TELEGRAM_ID, author.getChatId());
        assertEquals("admin", author.getUsername());
        assertEquals("en-US", author.getLanguageCode());
        awaitReplies(BotApiMock.ADMIN_TELEGRAM_ID, AuthorService.INVITATION, 1);
        awaitMessages(author, "/start");
    }

    @Test
    void authorStartIsInvited() {
        sendUpdate(message(100, "/start param", "{\"id\":100,\"first_name\":\"Alice\",\"last_name\":\"Liddell\"}"));

        final var author = awaitAuthor(100);
        assertEquals("Alice", author.getFirstName());
        assertEquals("Liddell", author.getLastName());
        assertNull(author.getUsername());
        awaitReplies(100, AuthorService.INVITATION, 1);
        awaitMessages(author, "/start param");
        BotApiMock.server.verify(0, postRequestedFor(urlPathEqualTo("/sendMediaGroup"))
                .withRequestBodyPart(aMultipart().withName("chat_id").withBody(equalTo("100")).build()));
    }

    @Test
    void repeatedStartRefreshesProfileWithoutSecondAuthor() {
        final var bob = "{\"id\":110,\"username\":\"bob\",\"first_name\":\"Bob\",\"language_code\":\"ru\"}";
        sendUpdate(message(110, "/start", bob));
        final var started = awaitAuthor(110);
        assertEquals("ru", started.getLanguageCode());
        awaitReplies(110, AuthorService.INVITATION, 1);

        sendUpdate(message(110, "/start", bob));
        awaitReplies(110, AuthorService.INVITATION, 2);
        assertEquals(started.getUpdatedAt(), awaitAuthor(110).getUpdatedAt());

        sendUpdate(message(110, "/start", "{\"id\":110,\"first_name\":\"Robert\"}"));
        await().untilAsserted(() -> assertEquals("Robert", awaitAuthor(110).getFirstName()));
        final var refreshed = awaitAuthor(110);
        assertEquals(started.getId(), refreshed.getId());
        assertNull(refreshed.getUsername());
        assertNull(refreshed.getLanguageCode());
        assertTrue(refreshed.getUpdatedAt().isAfter(started.getUpdatedAt()));
        assertEquals(1, authorCount(110));
        awaitMessages(refreshed, "/start", "/start", "/start");
    }

    @Test
    void authorTextIsNoStartCommand() {
        sendUpdate(message(120, "hello", "{\"id\":120}"));

        final var author = awaitAuthor(120);
        awaitMessages(author, "hello");
        awaitReplies(120, AuthorService.INVITATION, 0);
    }

    @Test
    void adminTextIsReceivedWithoutReply() {
        final var admin = BotApiMock.SECOND_ADMIN_TELEGRAM_ID;
        sendUpdate(message(admin, "/startle", "{\"id\":2}"));
        sendUpdate(message(admin, "a text", "{\"id\":2}"));

        final var author = awaitAuthor(admin);
        awaitMessages(author, "/startle", "a text");
        awaitReplies(admin, AuthorService.INVITATION, 0);
    }

    @Test
    void groupMessageAndUpdateWithoutMessageAreIgnored() {
        sendUpdate(null);
        sendUpdate("{\"message_id\":1,\"text\":\"/start\",\"from\":{\"id\":130},\"chat\":{\"id\":-130,\"type\":\"group\"}}");
        sendUpdate(message(131, "/start", "{\"id\":131}"));

        awaitAuthor(131);
        awaitReplies(131, AuthorService.INVITATION, 1);
        assertEquals(0, authorCount(130));
        awaitReplies(-130, AuthorService.INVITATION, 0);
    }

    @Test
    void messageKeepsThePayloadAsDelivered() {
        sendUpdate("{\"message_id\":1,\"text\":\"photo\",\"photo\":[{\"file_id\":\"f1\"}],\"from\":{\"id\":140},"
                + "\"chat\":{\"id\":140,\"type\":\"private\"}}");

        final var author = awaitAuthor(140);
        awaitMessages(author, "photo");
        final var payload = QuarkusTransaction.requiringNew()
                .call(() -> messages.findByAuthorIdOrderById(author.getId()).getFirst().getPayload());
        assertTrue(payload.contains("\"file_id\": \"f1\"") || payload.contains("\"file_id\":\"f1\""));
        assertTrue(payload.contains("\"update_id\""));
    }

    private void sendUpdate(final String message) {
        final var updateId = BotApiMock.updateIds.incrementAndGet();
        final var update = message == null
                ? "{\"update_id\":%d}".formatted(updateId)
                : "{\"update_id\":%d,\"message\":%s}".formatted(updateId, message);
        BotApiMock.server.stubFor(get(urlPathEqualTo("/getUpdates"))
                .withQueryParam("offset", equalTo(String.valueOf(updateId)))
                .willReturn(okJson("{\"ok\":true,\"result\":[%s]}".formatted(update))));
    }

    private String message(final long telegramId, final String text, final String from) {
        return "{\"message_id\":%d,\"text\":\"%s\",\"from\":%s,\"chat\":{\"id\":%d,\"type\":\"private\"}}"
                .formatted(BotApiMock.messageIds.incrementAndGet(), text, from, telegramId);
    }

    private Author awaitAuthor(final long telegramId) {
        return await().until(
                () -> QuarkusTransaction.requiringNew().call(() -> authors.findByTelegramId(telegramId).orElse(null)),
                Objects::nonNull);
    }

    private long authorCount(final long telegramId) {
        return QuarkusTransaction.requiringNew().call(() -> authors.count("telegramId", telegramId));
    }

    private List<String> texts(final Author author) {
        return QuarkusTransaction.requiringNew().call(() -> messages.findByAuthorIdOrderById(author.getId()).stream()
                .map(Message::getText).toList());
    }

    private void awaitMessages(final Author author, final String... texts) {
        await().untilAsserted(() -> assertEquals(List.of(texts), texts(author)));
    }

    private void awaitReplies(final long chatId, final String text, final int count) {
        await().untilAsserted(() -> BotApiMock.server.verify(count,
                postRequestedFor(urlPathEqualTo("/sendMessage"))
                        .withRequestBody(matchingJsonPath("$.chat_id", equalTo(String.valueOf(chatId))))
                        .withRequestBody(matchingJsonPath("$.text", equalTo(text)))));
    }
}
