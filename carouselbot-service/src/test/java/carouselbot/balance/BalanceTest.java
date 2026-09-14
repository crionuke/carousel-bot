package carouselbot.balance;

import carouselbot.BotApiMock;
import carouselbot.author.Author;
import carouselbot.author.AuthorRepository;
import carouselbot.message.Message;
import carouselbot.message.MessageRepository;
import carouselbot.status.StatusService;
import carouselbot.task.Task;
import carouselbot.task.TaskRepository;
import carouselbot.task.TaskService;
import carouselbot.text.TextService;
import com.github.tomakehurst.wiremock.matching.RequestPatternBuilder;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.matchingJsonPath;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
@QuarkusTestResource(BotApiMock.class)
class BalanceTest {

    static final long ADMIN = BotApiMock.FOURTH_ADMIN_TELEGRAM_ID;
    static final long CONFIRMATION_MESSAGE_ID = 778;
    static final String TEMPLATE = "light";

    @Inject
    AuthorRepository authors;

    @Inject
    MessageRepository messages;

    @Inject
    TaskRepository tasks;

    @Inject
    TaskService taskService;

    @Inject
    BalanceConfig config;

    private final List<Long> created = new ArrayList<>();

    @AfterEach
    void removeCreatedTasksSoNoWorkerTakesThem() {
        QuarkusTransaction.requiringNew().run(() -> created.forEach(tasks::deleteById));
        created.clear();
    }

    @Test
    void newAuthorStartsWithTheInitialBalance() {
        sendText(400, "a first text");

        assertEquals(config.initial(), balanceOf(400));
    }

    @Test
    void balanceCommandReportsWhatIsLeft() {
        sendText(401, "/balance");

        awaitReply(401, BalanceService.LEFT.formatted(config.initial(),
                BalanceService.carousels(config.initial())));
    }

    @Test
    void balanceCommandCarriesTheBotName() {
        sendText(402, "/balance@carouselbot");

        awaitReply(402, BalanceService.LEFT.formatted(config.initial(),
                BalanceService.carousels(config.initial())));
    }

    @Test
    void balanceCommandReportsAnAdminUnlimited() {
        sendText(ADMIN, "/balance");

        awaitReply(ADMIN, BalanceService.UNLIMITED);
    }

    @Test
    void pressSpendsOneCarouselAndReportsTheRemainder() {
        final var telegramMessageId = sendText(403, "a text to pay for");
        final var message = awaitMessage(403, "a text to pay for");

        sendPress("b-spend", 403, press(message));

        final var task = awaitTask(message);
        assertTrue(task.isCharged());
        await().untilAsserted(() -> assertEquals(config.initial() - 1, balanceOf(403)));
        final var left = config.initial() - 1;
        await().untilAsserted(() -> BotApiMock.server.verify(1, sent(403,
                StatusService.CREATED.formatted(task.getId())
                        + StatusService.AHEAD.formatted(taskService.countAhead(task.getId()))
                        + " " + BalanceService.REMAINING.formatted(left, BalanceService.carousels(left)) + "\n"
                        + StatusService.LINE.formatted(task.getId(), "a text to pay for",
                                StatusService.STATUS_WAITING, ""))
                .withRequestBody(matchingJsonPath("$.reply_parameters.message_id",
                        equalTo(String.valueOf(telegramMessageId))))));
    }

    @Test
    void emptyBalanceLeavesTheTextWithoutAButton() {
        sendText(404, "a first text");
        awaitMessage(404, "a first text");
        drain(404);

        sendText(404, "a text with no balance");

        final var message = awaitMessage(404, "a text with no balance");
        awaitReply(404, empty());
        BotApiMock.server.verify(0, sent(404, TextService.CONFIRMATION)
                .withRequestBody(matchingJsonPath("$.reply_markup.inline_keyboard[0][0].callback_data",
                        equalTo(press(message)))));
    }

    @Test
    void emptyBalanceLeavesThePressWithoutATask() {
        sendText(405, "a text to press late");
        final var message = awaitMessage(405, "a text to press late");
        drain(405);

        sendPress("b-late", 405, press(message));

        awaitReply(405, empty());
        assertTrue(taskOf(message).isEmpty());
        assertEquals(0, balanceOf(405));
    }

    @Test
    void failureGivesTheCarouselBack() {
        sendText(406, "a text that fails");
        final var message = awaitMessage(406, "a text that fails");
        sendPress("b-fail", 406, press(message));
        final var task = awaitTask(message);
        await().untilAsserted(() -> assertEquals(config.initial() - 1, balanceOf(406)));

        takeIntoWork(task);
        taskService.fail(task.getId(), "no slides drawn", null);

        assertEquals(config.initial(), balanceOf(406));
    }

    @Test
    void adminSpendsNothing() {
        sendText(ADMIN, "an admin text");
        final var message = awaitMessage(ADMIN, "an admin text");
        final var before = balanceOf(ADMIN);

        sendPress("b-admin", ADMIN, press(message));

        final var task = awaitTask(message);
        assertFalse(task.isCharged());
        assertEquals(before, balanceOf(ADMIN));
    }

    private String empty() {
        return BalanceService.EMPTY_WITH_CONTACT.formatted(BotApiMock.CONTACT_TEXT);
    }

    private static String press(final Message message) {
        return message.getId() + ":" + TEMPLATE;
    }

    private long sendText(final long telegramId, final String text) {
        final var messageId = BotApiMock.messageIds.incrementAndGet();
        final var updateId = BotApiMock.updateIds.incrementAndGet();
        stubUpdate(updateId, ("{\"update_id\":%d,\"message\":{\"message_id\":%d,\"text\":\"%s\","
                + "\"from\":{\"id\":%d},\"chat\":{\"id\":%d,\"type\":\"private\"}}}")
                .formatted(updateId, messageId, text, telegramId, telegramId));
        return messageId;
    }

    private void sendPress(final String queryId, final long telegramId, final String data) {
        final var updateId = BotApiMock.updateIds.incrementAndGet();
        stubUpdate(updateId, ("{\"update_id\":%d,\"callback_query\":{\"id\":\"%s\",\"from\":{\"id\":%d},"
                + "\"message\":{\"message_id\":%d,\"chat\":{\"id\":%d,\"type\":\"private\"},"
                + "\"text\":\"%s\"},\"data\":\"%s\"}}")
                .formatted(updateId, queryId, telegramId, CONFIRMATION_MESSAGE_ID, telegramId,
                        TextService.CONFIRMATION, data));
    }

    private void stubUpdate(final long updateId, final String update) {
        BotApiMock.server.stubFor(get(urlPathEqualTo("/getUpdates"))
                .withQueryParam("offset", equalTo(String.valueOf(updateId)))
                .willReturn(okJson("{\"ok\":true,\"result\":[%s]}".formatted(update))));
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

    private int balanceOf(final long telegramId) {
        final var author = awaitAuthor(telegramId);
        return QuarkusTransaction.requiringNew().call(() -> authors.balanceOf(author.getId()));
    }

    private void drain(final long telegramId) {
        final var author = awaitAuthor(telegramId);
        QuarkusTransaction.requiringNew().run(() -> authors.update("balance = 0 where id = ?1", author.getId()));
    }

    private void takeIntoWork(final Task task) {
        QuarkusTransaction.requiringNew()
                .run(() -> tasks.update("status = ?1 where id = ?2", Task.Status.IN_WORK, task.getId()));
    }

    private Optional<Task> taskOf(final Message message) {
        return QuarkusTransaction.requiringNew().call(() -> tasks.findByMessageId(message.getId()));
    }

    private Task awaitTask(final Message message) {
        final var task = await().until(() -> taskOf(message), Optional::isPresent).orElseThrow();
        created.add(task.getId());
        return task;
    }

    private RequestPatternBuilder sent(final long chatId, final String text) {
        return postRequestedFor(urlPathEqualTo("/sendMessage"))
                .withRequestBody(matchingJsonPath("$.chat_id", equalTo(String.valueOf(chatId))))
                .withRequestBody(matchingJsonPath("$.text", equalTo(text)));
    }

    private void awaitReply(final long chatId, final String text) {
        await().untilAsserted(() -> BotApiMock.server.verify(1, sent(chatId, text)));
    }
}
