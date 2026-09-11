package carouselbot.text;

import carouselbot.BotApiMock;
import carouselbot.author.Author;
import carouselbot.author.AuthorRepository;
import carouselbot.message.Message;
import carouselbot.message.MessageRepository;
import carouselbot.servicemessage.ServiceMessageRepository;
import carouselbot.task.Task;
import carouselbot.task.TaskRepository;
import carouselbot.task.TaskService;
import com.github.tomakehurst.wiremock.matching.RequestPatternBuilder;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.util.Objects;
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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
@QuarkusTestResource(BotApiMock.class)
class TextTest {

    static final long ADMIN = BotApiMock.THIRD_ADMIN_TELEGRAM_ID;
    static final long STRANGER = 300;
    static final long CONFIRMATION_MESSAGE_ID = 777;
    static final long DROPPED_MESSAGE_ID = 778;

    @Inject
    AuthorRepository authors;

    @Inject
    MessageRepository messages;

    @Inject
    TaskRepository tasks;

    @Inject
    TaskService taskService;

    @Inject
    ServiceMessageRepository serviceMessages;

    @Test
    void adminTextIsConfirmedWithTheButton() {
        final var telegramMessageId = sendText(ADMIN, "a text to draw");

        final var message = awaitMessage(ADMIN, "a text to draw");
        await().untilAsserted(() -> BotApiMock.server.verify(1, sent(ADMIN, TextService.CONFIRMATION)
                .withRequestBody(matchingJsonPath("$.reply_parameters.message_id",
                        equalTo(String.valueOf(telegramMessageId))))
                .withRequestBody(matchingJsonPath("$.reply_markup.inline_keyboard[0][0].text",
                        equalTo(TextService.LAUNCH)))
                .withRequestBody(matchingJsonPath("$.reply_markup.inline_keyboard[0][0].callback_data",
                        equalTo(String.valueOf(message.getId()))))));
        assertTrue(taskOf(message).isEmpty());
        assertEquals(0, scheduled(ADMIN, telegramMessageId));
    }

    @Test
    void pressCreatesTheTaskAndReportsIt() {
        final var telegramMessageId = sendText(ADMIN, "press me");
        final var message = awaitMessage(ADMIN, "press me");

        final var deleted = confirmationDeletions(ADMIN, CONFIRMATION_MESSAGE_ID);

        sendPress("q-first", ADMIN, String.valueOf(message.getId()));

        final var task = awaitTask(message);
        assertEquals(Task.Status.WAITING, task.getStatus());
        awaitAnswer("q-first", null);
        awaitConfirmationDeleted(ADMIN, CONFIRMATION_MESSAGE_ID, deleted + 1);
        await().untilAsserted(() -> BotApiMock.server.verify(1,
                sent(ADMIN, TextService.CREATED.formatted(task.getId(), taskService.countAhead(task)))
                        .withRequestBody(matchingJsonPath("$.reply_parameters.message_id",
                                equalTo(String.valueOf(telegramMessageId))))));
        final var press = awaitPressMessage(ADMIN);
        assertNull(press.getText());
        assertNull(press.getTelegramMessageId());
        assertTrue(press.getPayload().contains("q-first"));
    }

    @Test
    void secondPressReportsTheExistingTask() {
        sendText(ADMIN, "press twice");
        final var message = awaitMessage(ADMIN, "press twice");
        final var deleted = confirmationDeletions(ADMIN, CONFIRMATION_MESSAGE_ID);
        sendPress("q-once", ADMIN, String.valueOf(message.getId()));
        final var task = awaitTask(message);
        awaitAnswer("q-once", null);
        awaitConfirmationDeleted(ADMIN, CONFIRMATION_MESSAGE_ID, deleted + 1);

        sendPress("q-twice", ADMIN, String.valueOf(message.getId()));

        awaitAnswer("q-twice", TextService.ALREADY_CREATED.formatted(task.getId()));
        assertEquals(task.getId(), taskOf(message).orElseThrow().getId());
        awaitConfirmationDeleted(ADMIN, CONFIRMATION_MESSAGE_ID, deleted + 2);
    }

    @Test
    void pressOnDroppedConfirmationStillCreatesTheTask() {
        dropConfirmation();
        sendText(ADMIN, "confirmation is gone");
        final var message = awaitMessage(ADMIN, "confirmation is gone");

        sendPress("q-dropped", ADMIN, String.valueOf(message.getId()), DROPPED_MESSAGE_ID);

        final var task = awaitTask(message);
        awaitConfirmationDeleted(ADMIN, DROPPED_MESSAGE_ID, 1);
        awaitReplies(ADMIN, TextService.CREATED.formatted(task.getId(), taskService.countAhead(task)), 1);
    }

    @Test
    void pressOnNoTextOfTheAdminCreatesNothing() {
        sendText(STRANGER, "foreign text");
        final var foreign = awaitMessage(STRANGER, "foreign text");
        final var before = taskCount();

        sendPress("q-garbage", ADMIN, "garbage");
        sendPress("q-missing", ADMIN, "999999");
        sendPress("q-foreign", ADMIN, String.valueOf(foreign.getId()));

        awaitAnswer("q-garbage", null);
        awaitAnswer("q-missing", null);
        awaitAnswer("q-foreign", null);
        assertEquals(before, taskCount());
        assertTrue(taskOf(foreign).isEmpty());
    }

    @Test
    void adminMessageWithoutTextIsAskedForOneAndScheduledForDeletion() {
        final var telegramMessageId = BotApiMock.messageIds.incrementAndGet();
        sendUpdate("{\"message_id\":%d,\"photo\":[{\"file_id\":\"f1\"}],\"from\":{\"id\":%d},"
                .formatted(telegramMessageId, ADMIN)
                + "\"chat\":{\"id\":%d,\"type\":\"private\"}}".formatted(ADMIN));

        awaitReplies(ADMIN, TextService.TEXT_ONLY, 1);
        await().untilAsserted(() -> assertEquals(1, scheduled(ADMIN, telegramMessageId)));
    }

    private long sendText(final long telegramId, final String text) {
        final var messageId = BotApiMock.messageIds.incrementAndGet();
        sendUpdate("{\"message_id\":%d,\"text\":\"%s\",\"from\":{\"id\":%d},\"chat\":{\"id\":%d,\"type\":\"private\"}}"
                .formatted(messageId, text, telegramId, telegramId));
        return messageId;
    }

    private void sendPress(final String queryId, final long telegramId, final String data) {
        sendPress(queryId, telegramId, data, CONFIRMATION_MESSAGE_ID);
    }

    private void sendPress(final String queryId, final long telegramId, final String data,
                           final long confirmationMessageId) {
        final var updateId = BotApiMock.updateIds.incrementAndGet();
        final var update = ("{\"update_id\":%d,\"callback_query\":{\"id\":\"%s\",\"from\":{\"id\":%d},"
                + "\"message\":{\"message_id\":%d,\"chat\":{\"id\":%d,\"type\":\"private\"},"
                + "\"text\":\"%s\"},\"data\":\"%s\"}}")
                .formatted(updateId, queryId, telegramId, confirmationMessageId, telegramId,
                        TextService.CONFIRMATION, data);
        stubUpdate(updateId, update);
    }

    private void sendUpdate(final String message) {
        final var updateId = BotApiMock.updateIds.incrementAndGet();
        stubUpdate(updateId, "{\"update_id\":%d,\"message\":%s}".formatted(updateId, message));
    }

    private void stubUpdate(final long updateId, final String update) {
        BotApiMock.server.stubFor(get(urlPathEqualTo("/getUpdates"))
                .withQueryParam("offset", equalTo(String.valueOf(updateId)))
                .willReturn(okJson("{\"ok\":true,\"result\":[%s]}".formatted(update))));
    }

    private void dropConfirmation() {
        BotApiMock.server.stubFor(post(urlPathEqualTo("/deleteMessage")).atPriority(1)
                .withRequestBody(matchingJsonPath("$.message_id", equalTo(String.valueOf(DROPPED_MESSAGE_ID))))
                .willReturn(jsonResponse("{\"ok\":false,\"error_code\":400,"
                        + "\"description\":\"Bad Request: message to delete not found\"}", 400)));
    }

    private Author awaitAuthor(final long telegramId) {
        return await().until(
                () -> QuarkusTransaction.requiringNew().call(() -> authors.findByTelegramId(telegramId).orElse(null)),
                Objects::nonNull);
    }

    private Message awaitMessage(final long telegramId, final String text) {
        final var author = awaitAuthor(telegramId);
        return await().until(() -> QuarkusTransaction.requiringNew().call(() -> messages
                        .findByAuthorIdOrderById(author.getId()).stream()
                        .filter(message -> text.equals(message.getText())).findFirst()),
                Optional::isPresent).orElseThrow();
    }

    private Message awaitPressMessage(final long telegramId) {
        final var author = awaitAuthor(telegramId);
        return await().until(() -> QuarkusTransaction.requiringNew().call(() -> messages
                        .findByAuthorIdOrderById(author.getId()).stream()
                        .filter(message -> message.getText() == null).findFirst()),
                Optional::isPresent).orElseThrow();
    }

    private Optional<Task> taskOf(final Message message) {
        return QuarkusTransaction.requiringNew().call(() -> tasks.findByMessageId(message.getId()));
    }

    private Task awaitTask(final Message message) {
        return await().until(() -> taskOf(message), Optional::isPresent).orElseThrow();
    }

    private long scheduled(final long chatId, final long telegramMessageId) {
        return QuarkusTransaction.requiringNew().call(() -> serviceMessages
                .count("chatId = ?1 and telegramMessageId = ?2", chatId, telegramMessageId));
    }

    private long taskCount() {
        return QuarkusTransaction.requiringNew().call(() -> tasks.count());
    }

    private RequestPatternBuilder sent(final long chatId, final String text) {
        return postRequestedFor(urlPathEqualTo("/sendMessage"))
                .withRequestBody(matchingJsonPath("$.chat_id", equalTo(String.valueOf(chatId))))
                .withRequestBody(matchingJsonPath("$.text", equalTo(text)));
    }

    private void awaitReplies(final long chatId, final String text, final int count) {
        await().untilAsserted(() -> BotApiMock.server.verify(count, sent(chatId, text)));
    }

    private void awaitAnswer(final String queryId, final String text) {
        final var body = text == null
                ? "{\"callback_query_id\":\"%s\"}".formatted(queryId)
                : "{\"callback_query_id\":\"%s\",\"text\":\"%s\"}".formatted(queryId, text);
        await().untilAsserted(() -> BotApiMock.server.verify(1,
                postRequestedFor(urlPathEqualTo("/answerCallbackQuery")).withRequestBody(equalToJson(body))));
    }

    private RequestPatternBuilder confirmationDeletion(final long chatId, final long messageId) {
        return postRequestedFor(urlPathEqualTo("/deleteMessage"))
                .withRequestBody(equalToJson("{\"chat_id\":%d,\"message_id\":%d}".formatted(chatId, messageId)));
    }

    private int confirmationDeletions(final long chatId, final long messageId) {
        return BotApiMock.server.countRequestsMatching(confirmationDeletion(chatId, messageId).build()).getCount();
    }

    private void awaitConfirmationDeleted(final long chatId, final long messageId, final int count) {
        await().untilAsserted(() -> BotApiMock.server.verify(count, confirmationDeletion(chatId, messageId)));
    }
}
