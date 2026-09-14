package carouselbot.status;

import carouselbot.author.Author;
import carouselbot.balance.BalanceService;
import carouselbot.message.Message;
import carouselbot.servicemessage.ServiceMessages;
import carouselbot.site.CarouselLink;
import carouselbot.task.StatusView;
import carouselbot.task.Task;
import carouselbot.task.TaskService;
import carouselbot.telegram.AnswerCallbackQueryRequest;
import carouselbot.telegram.CallbackQuery;
import carouselbot.telegram.Card;
import carouselbot.telegram.EditMessageTextRequest;
import carouselbot.telegram.Html;
import carouselbot.telegram.InlineKeyboardButton;
import carouselbot.telegram.SendMessageRequest;
import carouselbot.telegram.TelegramApi;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.time.Duration;
import java.util.Optional;
import java.util.stream.Collectors;

@ApplicationScoped
@RequiredArgsConstructor
@Slf4j
public class StatusService {

    public static final String TASKS = "Задачи";
    public static final String EMPTY = "Пока ни одной";
    public static final String LINE = "№%d «%s» — %s%s";
    public static final String STATUS_WAITING = "в очереди";
    public static final String STATUS_IN_WORK = "в работе";
    public static final String STATUS_DONE = "готова";
    public static final String STATUS_FAILED = "не выполнена";
    public static final String JUST_NOW = "только что";
    public static final String MINUTES_AGO = "%d мин назад";
    public static final String HOURS_AGO = "%d ч %d мин назад";
    public static final String SINCE_TAKEN = ", взята %s";
    public static final String SINCE_FINISHED = ", %s";
    public static final String REFRESH = "Обновить";
    public static final String CREATED = "Задача создана";
    public static final String AHEAD = ", перед ней %d";

    public static final String REFRESH_DATA = "status";
    public static final String TASK_REFRESH_DATA = REFRESH_DATA + ":%d";

    private static final String TASK_REFRESH_PREFIX = REFRESH_DATA + ":";

    private final BalanceService balances;
    private final TaskService tasks;
    private final CarouselLink links;
    private final ServiceMessages serviceMessages;
    @RestClient
    private final TelegramApi telegramApi;

    public static boolean handles(final String data) {
        return data != null && (REFRESH_DATA.equals(data) || data.startsWith(TASK_REFRESH_PREFIX));
    }

    public void report(final Author author) {
        serviceMessages.send(SendMessageRequest.of(author.getChatId(), snapshot(author), refreshButton()));
        log.info("Status reported to author {}", author.getId());
    }

    public void report(final Author author, final Message message, final Task task) {
        final var snapshot = taskSnapshot(author, task.getId()).orElseThrow();
        serviceMessages.send(SendMessageRequest.reply(author.getChatId(), message.getTelegramMessageId(), snapshot,
                        taskRefreshButton(task.getId())))
                .ifPresent(messageId -> tasks.attachNotice(task.getId(), messageId));
        log.info("Task {} reported to author {}", task.getId(), author.getId());
    }

    public void refresh(final Author author, final CallbackQuery query) {
        telegramApi.answerCallbackQuery(new AnswerCallbackQueryRequest(query.id(), null));
        final var pressed = taskPressed(query.data());
        final var snapshot = pressed.map(taskId -> taskSnapshot(author, taskId))
                .orElseGet(() -> Optional.of(snapshot(author)));
        if (snapshot.isEmpty()) {
            log.warn("Refresh by author {} ignored: callback data {} names no task of theirs", author.getId(),
                    query.data());
            return;
        }
        final var chatId = query.message().chat().id();
        final var messageId = query.message().messageId();
        final var button = pressed.map(StatusService::taskRefreshButton).orElseGet(StatusService::refreshButton);
        serviceMessages.expire(chatId, messageId);
        try {
            telegramApi.editMessageText(EditMessageTextRequest.of(chatId, messageId, snapshot.get(), button));
            log.info("Status {} re-rendered for author {}", messageId, author.getId());
        } catch (final Exception e) {
            log.warn("Status {} not re-rendered: {}", messageId, e.getMessage());
        }
    }

    private String snapshot(final Author author) {
        final var listed = tasks.listForAuthor(author.getId());
        return Card.of(TASKS,
                listed.isEmpty() ? EMPTY : listed.stream().map(this::line).collect(Collectors.joining("\n")));
    }

    private Optional<String> taskSnapshot(final Author author, final long taskId) {
        return tasks.findForAuthor(taskId, author.getId())
                .map(view -> Card.of(CREATED, line(view), balances.remaining(author)));
    }

    private static Optional<Long> taskPressed(final String data) {
        if (data == null || !data.startsWith(TASK_REFRESH_PREFIX)) {
            return Optional.empty();
        }
        try {
            return Optional.of(Long.parseLong(data.substring(TASK_REFRESH_PREFIX.length())));
        } catch (final NumberFormatException e) {
            return Optional.empty();
        }
    }

    private static InlineKeyboardButton refreshButton() {
        return new InlineKeyboardButton(REFRESH, REFRESH_DATA);
    }

    private static InlineKeyboardButton taskRefreshButton(final long taskId) {
        return new InlineKeyboardButton(REFRESH, TASK_REFRESH_DATA.formatted(taskId));
    }

    private String line(final StatusView task) {
        return LINE.formatted(task.id(), title(task), name(task.status()), suffix(task));
    }

    private String title(final StatusView task) {
        return links.get(task.token())
                .map(url -> Html.link(task.title(), url))
                .orElseGet(() -> Html.escape(task.title()));
    }

    private static String suffix(final StatusView task) {
        return switch (task.status()) {
            case WAITING -> ahead(task.ahead());
            case IN_WORK -> task.takenAgo().map(since -> SINCE_TAKEN.formatted(ago(since))).orElse("");
            case DONE, FAILED -> task.finishedAgo().map(since -> SINCE_FINISHED.formatted(ago(since))).orElse("");
        };
    }

    public static String ahead(final long count) {
        return count == 0 ? "" : AHEAD.formatted(count);
    }

    private static String name(final Task.Status status) {
        return switch (status) {
            case WAITING -> STATUS_WAITING;
            case IN_WORK -> STATUS_IN_WORK;
            case DONE -> STATUS_DONE;
            case FAILED -> STATUS_FAILED;
        };
    }

    private static String ago(final Duration since) {
        final var minutes = since.toMinutes();
        if (minutes < 1) {
            return JUST_NOW;
        }
        return minutes < 60 ? MINUTES_AGO.formatted(minutes) : HOURS_AGO.formatted(minutes / 60, minutes % 60);
    }
}
