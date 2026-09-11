package carouselbot.status;

import carouselbot.BotApiMock;
import carouselbot.author.Author;
import carouselbot.author.AuthorRepository;
import carouselbot.message.Message;
import carouselbot.message.MessageRepository;
import carouselbot.task.Task;
import carouselbot.task.TaskRepository;
import carouselbot.task.Title;
import carouselbot.template.Template;
import com.github.tomakehurst.wiremock.matching.RequestPatternBuilder;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.matchingJsonPath;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.awaitility.Awaitility.await;

@QuarkusTest
@QuarkusTestResource(BotApiMock.class)
class StatusTest {

    static final long BUSY = 600;
    static final long QUIET = 601;
    static final long REFRESHING = 602;
    static final long TITLED = 603;
    static final long STATUS_MESSAGE_ID = 888;
    static final String LONG_TEXT = "Пять привычек, которые сделают день продуктивнее любой системы планирования";

    @Inject
    AuthorRepository authors;

    @Inject
    MessageRepository messages;

    @Inject
    TaskRepository tasks;

    @Test
    void statusListsTheQueueTheTaskInWorkAndTheThreeLastFinished() {
        final var author = greet(BUSY);
        final var inWork = task(author, LONG_TEXT, Task.Status.IN_WORK, minutesAgo(5), null);
        final var waiting = task(author, "Текст\nс переносом", Task.Status.WAITING, null, null);
        final var hours = task(author, "Давняя", Task.Status.DONE, minutesAgo(70), minutesAgo(65));
        final var justNow = task(author, "Свежая", Task.Status.FAILED, minutesAgo(3), secondsAgo(30));
        final var minutes = task(author, "Недавняя", Task.Status.DONE, minutesAgo(20), minutesAgo(17));
        task(author, "Забытая", Task.Status.DONE, minutesAgo(95), minutesAgo(90));

        sendText(BUSY, "/status");

        awaitSnapshot(BUSY, String.join("\n",
                line(inWork, LONG_TEXT.substring(0, Title.LENGTH) + Title.CUT,
                        StatusService.STATUS_IN_WORK, taken(StatusService.MINUTES_AGO.formatted(5))),
                line(waiting, "Текст с переносом", StatusService.STATUS_WAITING, ""),
                line(justNow, "Свежая", StatusService.STATUS_FAILED, finished(StatusService.JUST_NOW)),
                line(minutes, "Недавняя", StatusService.STATUS_DONE,
                        finished(StatusService.MINUTES_AGO.formatted(17))),
                line(hours, "Давняя", StatusService.STATUS_DONE,
                        finished(StatusService.HOURS_AGO.formatted(1, 5)))));
    }

    @Test
    void statusNamesATaskByTheTitleTheWorkerGaveIt() {
        final var author = greet(TITLED);
        final var done = titled(task(author, LONG_TEXT, Task.Status.DONE, minutesAgo(5), minutesAgo(4)), "Привычки");

        sendText(TITLED, "/status");

        awaitSnapshot(TITLED,
                line(done, "Привычки", StatusService.STATUS_DONE, finished(StatusService.MINUTES_AGO.formatted(4))));
    }

    @Test
    void statusOfAnAuthorWithoutTasksSaysSo() {
        greet(QUIET);

        sendText(QUIET, "/status");

        awaitSnapshot(QUIET, StatusService.EMPTY);
    }

    @Test
    void refreshPressReRendersTheSameMessage() {
        final var author = greet(REFRESHING);
        sendText(REFRESHING, "/status");
        awaitSnapshot(REFRESHING, StatusService.EMPTY);
        final var waiting = task(author, "Появилась", Task.Status.WAITING, null, null);

        sendPress("q-refresh", REFRESHING, StatusService.REFRESH_DATA);

        final var snapshot = line(waiting, "Появилась", StatusService.STATUS_WAITING, "");
        await().untilAsserted(() -> BotApiMock.server.verify(1,
                postRequestedFor(urlPathEqualTo("/editMessageText"))
                        .withRequestBody(matchingJsonPath("$.chat_id", equalTo(String.valueOf(REFRESHING))))
                        .withRequestBody(matchingJsonPath("$.message_id", equalTo(String.valueOf(STATUS_MESSAGE_ID))))
                        .withRequestBody(matchingJsonPath("$.text", equalTo(snapshot)))
                        .withRequestBody(matchingJsonPath("$.reply_markup.inline_keyboard[0][0].callback_data",
                                equalTo(StatusService.REFRESH_DATA)))));
        await().untilAsserted(() -> BotApiMock.server.verify(1,
                postRequestedFor(urlPathEqualTo("/answerCallbackQuery"))
                        .withRequestBody(equalToJson("{\"callback_query_id\":\"q-refresh\"}"))));
    }

    private static String taken(final String ago) {
        return StatusService.SINCE_TAKEN.formatted(ago);
    }

    private static String finished(final String ago) {
        return StatusService.SINCE_FINISHED.formatted(ago);
    }

    private static String line(final Task task, final String title, final String status, final String ago) {
        return StatusService.LINE.formatted(task.getId(), title, status, ago);
    }

    private static Instant minutesAgo(final int minutes) {
        return Instant.now().minus(Duration.ofMinutes(minutes));
    }

    private static Instant secondsAgo(final int seconds) {
        return Instant.now().minus(Duration.ofSeconds(seconds));
    }

    private void awaitSnapshot(final long chatId, final String text) {
        await().untilAsserted(() -> BotApiMock.server.verify(1, sent(chatId, text)
                .withRequestBody(matchingJsonPath("$.reply_markup.inline_keyboard[0][0].text",
                        equalTo(StatusService.REFRESH)))
                .withRequestBody(matchingJsonPath("$.reply_markup.inline_keyboard[0][0].callback_data",
                        equalTo(StatusService.REFRESH_DATA)))));
    }

    private RequestPatternBuilder sent(final long chatId, final String text) {
        return postRequestedFor(urlPathEqualTo("/sendMessage"))
                .withRequestBody(matchingJsonPath("$.chat_id", equalTo(String.valueOf(chatId))))
                .withRequestBody(matchingJsonPath("$.text", equalTo(text)));
    }

    // The first contact records the Author, whose id the Tasks below are hung on.
    private Author greet(final long telegramId) {
        sendText(telegramId, "/start");
        return await().until(
                () -> QuarkusTransaction.requiringNew().call(() -> authors.findByTelegramId(telegramId).orElse(null)),
                Objects::nonNull);
    }

    private Task task(final Author author, final String text, final Task.Status status, final Instant takenAt,
                      final Instant finishedAt) {
        return QuarkusTransaction.requiringNew().call(() -> {
            final var message = new Message(author.getId(), author.getChatId(),
                    BotApiMock.messageIds.incrementAndGet(), text, "{}");
            messages.persist(message);
            final var task = new Task(message, Template.BASIC, true);
            tasks.persist(task);
            tasks.update("status = ?1, takenAt = ?2, finishedAt = ?3 where id = ?4", status, takenAt, finishedAt,
                    task.getId());
            return task;
        });
    }

    private Task titled(final Task task, final String title) {
        QuarkusTransaction.requiringNew().run(() -> tasks.update("title = ?1 where id = ?2", title, task.getId()));
        return task;
    }

    private void sendText(final long telegramId, final String text) {
        sendUpdate("\"message\":{\"message_id\":%d,\"text\":\"%s\",\"from\":{\"id\":%d},\"chat\":{\"id\":%d,"
                .formatted(BotApiMock.messageIds.incrementAndGet(), text, telegramId, telegramId)
                + "\"type\":\"private\"}}");
    }

    private void sendPress(final String queryId, final long telegramId, final String data) {
        sendUpdate("\"callback_query\":{\"id\":\"%s\",\"from\":{\"id\":%d},\"message\":{\"message_id\":%d,"
                .formatted(queryId, telegramId, STATUS_MESSAGE_ID)
                + "\"chat\":{\"id\":%d,\"type\":\"private\"}},\"data\":\"%s\"}".formatted(telegramId, data));
    }

    private void sendUpdate(final String body) {
        final var updateId = BotApiMock.updateIds.incrementAndGet();
        BotApiMock.server.stubFor(get(urlPathEqualTo("/getUpdates"))
                .withQueryParam("offset", equalTo(String.valueOf(updateId)))
                .willReturn(okJson("{\"ok\":true,\"result\":[{\"update_id\":%d,%s}]}".formatted(updateId, body))));
    }
}
