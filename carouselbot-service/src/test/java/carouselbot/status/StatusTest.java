package carouselbot.status;

import carouselbot.BotApiMock;
import carouselbot.author.Author;
import carouselbot.author.AuthorRepository;
import carouselbot.balance.BalanceConfig;
import carouselbot.card.Card;
import carouselbot.card.Created;
import carouselbot.card.Label;
import carouselbot.card.Language;
import carouselbot.card.Status;
import carouselbot.card.StatusLine;
import carouselbot.message.Message;
import carouselbot.message.MessageRepository;
import carouselbot.servicemessage.ServiceMessageRepository;
import carouselbot.site.CarouselLink;
import carouselbot.task.StatusView;
import carouselbot.task.Task;
import carouselbot.task.TaskRepository;
import carouselbot.task.TaskService;
import carouselbot.task.Title;
import carouselbot.template.Template;
import carouselbot.template.TemplateService;
import carouselbot.telegram.Html;
import com.github.tomakehurst.wiremock.matching.RequestPatternBuilder;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.IntStream;

import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.matchingJsonPath;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

@QuarkusTest
@QuarkusTestResource(BotApiMock.class)
class StatusTest {

    static final long BUSY = 600;
    static final long QUIET = 601;
    static final long REFRESHING = 602;
    static final long TITLED = 603;
    static final long TASK_REFRESHING = 604;
    static final long FOREIGN = 605;
    static final long READY = 606;
    static final long MARKUP = 607;
    static final long HISTORY = 608;
    static final long ORPHANED = 609;
    static final long NOTICE_REFRESHING = 610;
    static final long STATUS_MESSAGE_ID = 888;
    static final String TOKEN = "1f2e3d4c5b6a7908";
    static final String TEMPLATE = "light";
    static final String GONE_TEMPLATE = "vanished";
    static final String LONG_TEXT = "Пять привычек, которые сделают день продуктивнее любой системы планирования";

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

    @Inject
    BalanceConfig config;

    @Inject
    TemplateService templates;

    @Inject
    CarouselLink links;

    @Test
    void statusListsTheQueueTheTaskInWorkAndTheFinishedNewestFirst() {
        final var author = recordAuthor(BUSY);
        final var inWork = task(author, LONG_TEXT, Task.Status.IN_WORK, minutesAgo(5), null);
        final var waiting = task(author, "Текст\nс переносом", Task.Status.WAITING, null, null);
        final var hours = task(author, "Давняя", Task.Status.DONE, minutesAgo(70), minutesAgo(65));
        final var justNow = task(author, "Свежая", Task.Status.FAILED, minutesAgo(3), secondsAgo(30));
        final var minutes = task(author, "Недавняя", Task.Status.DONE, minutesAgo(20), minutesAgo(17));

        sendText(BUSY, "/status");

        awaitSnapshot(BUSY, List.of(
                line(inWork, LONG_TEXT.substring(0, Title.LENGTH) + Title.CUT, Task.Status.IN_WORK, minutesAgo(5),
                        null),
                line(waiting, "Текст с переносом", Task.Status.WAITING, null, null),
                line(justNow, "Свежая", Task.Status.FAILED, minutesAgo(3), secondsAgo(30)),
                line(minutes, "Недавняя", Task.Status.DONE, minutesAgo(20), minutesAgo(17)),
                line(hours, "Давняя", Task.Status.DONE, minutesAgo(70), minutesAgo(65))));
    }

    @Test
    void statusListsNoFinishedTaskPastTheLastListed() {
        final var author = recordAuthor(HISTORY);
        task(author, "Лишняя", Task.Status.DONE, minutesAgo(12), minutesAgo(11));
        final var listed = IntStream.rangeClosed(1, TaskService.FINISHED_LISTED)
                .mapToObj(ago -> line(
                        task(author, "Готовая " + ago, Task.Status.DONE, minutesAgo(ago + 1), minutesAgo(ago)),
                        "Готовая " + ago, Task.Status.DONE, minutesAgo(ago + 1), minutesAgo(ago)))
                .toList();

        sendText(HISTORY, "/status");

        awaitSnapshot(HISTORY, listed);
    }

    @Test
    void statusNamesATaskByTheTitleTheWorkerGaveIt() {
        final var author = recordAuthor(TITLED);
        final var done = titled(task(author, LONG_TEXT, Task.Status.DONE, minutesAgo(5), minutesAgo(4)), "Привычки");

        sendText(TITLED, "/status");

        awaitSnapshot(TITLED, List.of(line(done, "Привычки", Task.Status.DONE, minutesAgo(5), minutesAgo(4))));
    }

    @Test
    void statusNamesAReadyCarouselByALinkToItsPage() {
        final var author = recordAuthor(READY);
        final var ready = tokened(task(author, "Готовая", Task.Status.DONE, minutesAgo(9), minutesAgo(8)), TOKEN);

        sendText(READY, "/status");

        awaitSnapshot(READY, List.of(linkedLine(ready, "Готовая", TOKEN, minutesAgo(9), minutesAgo(8))));
    }

    @Test
    void statusEscapesATitleTelegramWouldReadAsMarkup() {
        final var author = recordAuthor(MARKUP);
        final var done = task(author, "Теги <b> и <i>", Task.Status.DONE, minutesAgo(6), minutesAgo(5));

        sendText(MARKUP, "/status");

        awaitSnapshot(MARKUP, List.of(line(done, "Теги <b> и <i>", Task.Status.DONE, minutesAgo(6), minutesAgo(5))));
    }

    @Test
    void statusOfAnAuthorWithoutTasksSaysSo() {
        recordAuthor(QUIET);

        sendText(QUIET, "/status");

        awaitSnapshot(QUIET, List.of());
    }

    @Test
    void statusNamesNoTemplateWhereTheOneTheTaskDrewWithIsGone() {
        final var author = recordAuthor(ORPHANED);
        final var orphaned = task(author, "Осиротевшая", Task.Status.WAITING, null, null, GONE_TEMPLATE);

        sendText(ORPHANED, "/status");

        final var line = line(orphaned, "Осиротевшая", Task.Status.WAITING, null, null);
        assertFalse(line.text(Language.RU).contains(Card.SEPARATOR));
        awaitSnapshot(ORPHANED, List.of(line));
    }

    @Test
    void refreshPressReRendersTheSameMessage() {
        final var author = recordAuthor(REFRESHING);
        sendText(REFRESHING, "/status");
        awaitSnapshot(REFRESHING, List.of());
        final var waiting = task(author, "Появилась", Task.Status.WAITING, null, null);

        sendPress("q-refresh", REFRESHING, StatusService.REFRESH_DATA);

        final var snapshot = new Status(List.of(line(waiting, "Появилась", Task.Status.WAITING, null, null)))
                .render(Language.RU);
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

    @Test
    void taskRefreshPressReRendersTheNoticeWithTheCurrentStatus() {
        final var author = recordAuthor(TASK_REFRESHING);
        final var inWork = task(author, "Взятая", Task.Status.IN_WORK, minutesAgo(2), null);

        sendPress("q-task", TASK_REFRESHING, StatusService.TASK_REFRESH_DATA.formatted(inWork.getId()));

        awaitReRendered(TASK_REFRESHING,
                new Created(line(inWork, "Взятая", Task.Status.IN_WORK, minutesAgo(2), null), config.initial())
                        .render(Language.RU),
                StatusService.TASK_REFRESH_DATA.formatted(inWork.getId()));
    }

    @Test
    void taskRefreshPressOnATaskOfAnotherAuthorReRendersNothing() {
        final var stranger = recordAuthor(FOREIGN);
        final var foreign = task(stranger, "Чужая", Task.Status.WAITING, null, null);
        recordAuthor(TASK_REFRESHING);
        final var edits = edits(TASK_REFRESHING);

        sendPress("q-foreign-task", TASK_REFRESHING, StatusService.TASK_REFRESH_DATA.formatted(foreign.getId()));

        awaitAnswered("q-foreign-task");
        assertEquals(edits, edits(TASK_REFRESHING));
    }

    @Test
    void taskRefreshPressLeavesTheNoticeUnscheduled() {
        final var author = recordAuthor(NOTICE_REFRESHING);
        final var inWork = task(author, "Рисуется", Task.Status.IN_WORK, minutesAgo(1), null);

        sendPress("q-notice", NOTICE_REFRESHING, StatusService.TASK_REFRESH_DATA.formatted(inWork.getId()));

        awaitReRendered(NOTICE_REFRESHING,
                new Created(line(inWork, "Рисуется", Task.Status.IN_WORK, minutesAgo(1), null), config.initial())
                        .render(Language.RU),
                StatusService.TASK_REFRESH_DATA.formatted(inWork.getId()));
        assertEquals(0, scheduled(NOTICE_REFRESHING, STATUS_MESSAGE_ID));
    }

    @Test
    void refreshPressPutsOffTheDeletionOfTheMessage() {
        recordAuthor(TASK_REFRESHING);
        final var early = Instant.now().plus(Duration.ofSeconds(10));
        QuarkusTransaction.requiringNew()
                .run(() -> serviceMessages.schedule(TASK_REFRESHING, STATUS_MESSAGE_ID, early));

        sendPress("q-put-off", TASK_REFRESHING, StatusService.REFRESH_DATA);

        await().until(() -> deleteAt(TASK_REFRESHING, STATUS_MESSAGE_ID).isAfter(early));
        assertEquals(1, scheduled(TASK_REFRESHING, STATUS_MESSAGE_ID));
    }

    private void awaitReRendered(final long chatId, final String text, final String data) {
        await().untilAsserted(() -> BotApiMock.server.verify(1,
                postRequestedFor(urlPathEqualTo("/editMessageText"))
                        .withRequestBody(matchingJsonPath("$.chat_id", equalTo(String.valueOf(chatId))))
                        .withRequestBody(matchingJsonPath("$.message_id", equalTo(String.valueOf(STATUS_MESSAGE_ID))))
                        .withRequestBody(matchingJsonPath("$.text", equalTo(text)))
                        .withRequestBody(matchingJsonPath("$.parse_mode", equalTo(Html.MODE)))
                        .withRequestBody(matchingJsonPath("$.link_preview_options.is_disabled", equalTo("true")))
                        .withRequestBody(matchingJsonPath("$.reply_markup.inline_keyboard[0][0].callback_data",
                                equalTo(data)))));
    }

    private void awaitAnswered(final String queryId) {
        await().untilAsserted(() -> BotApiMock.server.verify(1,
                postRequestedFor(urlPathEqualTo("/answerCallbackQuery"))
                        .withRequestBody(equalToJson("{\"callback_query_id\":\"%s\"}".formatted(queryId)))));
    }

    private int edits(final long chatId) {
        return BotApiMock.server.findAll(postRequestedFor(urlPathEqualTo("/editMessageText"))
                .withRequestBody(matchingJsonPath("$.chat_id", equalTo(String.valueOf(chatId))))).size();
    }

    private Instant deleteAt(final long chatId, final long messageId) {
        return QuarkusTransaction.requiringNew()
                .call(() -> serviceMessages.find("chatId = ?1 and telegramMessageId = ?2", chatId, messageId)
                        .firstResult().getDeleteAt());
    }

    private long scheduled(final long chatId, final long messageId) {
        return QuarkusTransaction.requiringNew()
                .call(() -> serviceMessages.count("chatId = ?1 and telegramMessageId = ?2", chatId, messageId));
    }

    private StatusLine line(final Task task, final String title, final Task.Status status, final Instant takenAt,
                            final Instant finishedAt) {
        return new StatusLine(view(task, title, status, takenAt, finishedAt), Optional.empty(), templateTitle(task));
    }

    private StatusLine linkedLine(final Task task, final String title, final String token, final Instant takenAt,
                                  final Instant finishedAt) {
        return new StatusLine(view(task, title, Task.Status.DONE, takenAt, finishedAt), links.get(token),
                templateTitle(task));
    }

    private StatusView view(final Task task, final String title, final Task.Status status, final Instant takenAt,
                            final Instant finishedAt) {
        final var ahead = status == Task.Status.WAITING ? taskService.countAhead(task.getId()) : 0;
        return new StatusView(task.getId(), title, null, task.getTemplateKey(), status, ahead, takenAt, finishedAt);
    }

    private Optional<String> templateTitle(final Task task) {
        return templates.find(task.getTemplateKey()).map(Template::title);
    }

    private static Instant minutesAgo(final int minutes) {
        return Instant.now().minus(Duration.ofMinutes(minutes));
    }

    private static Instant secondsAgo(final int seconds) {
        return Instant.now().minus(Duration.ofSeconds(seconds));
    }

    private void awaitSnapshot(final long chatId, final List<StatusLine> lines) {
        await().untilAsserted(() -> BotApiMock.server.verify(1, sent(chatId, new Status(lines).render(Language.RU))
                .withRequestBody(matchingJsonPath("$.reply_markup.inline_keyboard[0][0].text",
                        equalTo(Label.REFRESH.text(Language.RU))))
                .withRequestBody(matchingJsonPath("$.reply_markup.inline_keyboard[0][0].callback_data",
                        equalTo(StatusService.REFRESH_DATA)))));
    }

    private RequestPatternBuilder sent(final long chatId, final String text) {
        return postRequestedFor(urlPathEqualTo("/sendMessage"))
                .withRequestBody(matchingJsonPath("$.chat_id", equalTo(String.valueOf(chatId))))
                .withRequestBody(matchingJsonPath("$.text", equalTo(text)))
                .withRequestBody(matchingJsonPath("$.parse_mode", equalTo(Html.MODE)))
                .withRequestBody(matchingJsonPath("$.link_preview_options.is_disabled", equalTo("true")));
    }

    private Author recordAuthor(final long telegramId) {
        sendText(telegramId, "/start");
        return await().until(
                () -> QuarkusTransaction.requiringNew().call(() -> authors.findByTelegramId(telegramId).orElse(null)),
                Objects::nonNull);
    }

    private Task task(final Author author, final String text, final Task.Status status, final Instant takenAt,
                      final Instant finishedAt) {
        return task(author, text, status, takenAt, finishedAt, TEMPLATE);
    }

    private Task task(final Author author, final String text, final Task.Status status, final Instant takenAt,
                      final Instant finishedAt, final String templateKey) {
        return QuarkusTransaction.requiringNew().call(() -> {
            final var message = new Message(author.getId(), author.getChatId(),
                    BotApiMock.messageIds.incrementAndGet(), text, "{}");
            messages.persist(message);
            final var task = new Task(message, templateKey);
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

    private Task tokened(final Task task, final String token) {
        QuarkusTransaction.requiringNew().run(() -> tasks.update("token = ?1 where id = ?2", token, task.getId()));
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
