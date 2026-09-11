package carouselbot.status;

import carouselbot.author.Author;
import carouselbot.servicemessage.ServiceMessages;
import carouselbot.task.StatusView;
import carouselbot.task.Task;
import carouselbot.task.TaskService;
import carouselbot.telegram.AnswerCallbackQueryRequest;
import carouselbot.telegram.CallbackQuery;
import carouselbot.telegram.EditMessageTextRequest;
import carouselbot.telegram.InlineKeyboardButton;
import carouselbot.telegram.SendMessageRequest;
import carouselbot.telegram.TelegramApi;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.time.Duration;
import java.util.stream.Collectors;

@ApplicationScoped
@RequiredArgsConstructor
@Slf4j
public class StatusService {

    public static final String EMPTY = "Задач нет.";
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

    public static final String REFRESH_DATA = "status";

    private final TaskService tasks;
    private final ServiceMessages serviceMessages;
    @RestClient
    private final TelegramApi telegramApi;

    public void report(final Author author) {
        serviceMessages.send(SendMessageRequest.withButton(author.getChatId(), snapshot(author), refreshButton()));
        log.info("Status reported to author {}", author.getId());
    }

    public void refresh(final Author author, final CallbackQuery query) {
        telegramApi.answerCallbackQuery(new AnswerCallbackQueryRequest(query.id(), null));
        final var messageId = query.message().messageId();
        try {
            telegramApi.editMessageText(EditMessageTextRequest.withButton(query.message().chat().id(), messageId,
                    snapshot(author), refreshButton()));
            log.info("Status {} re-rendered for author {}", messageId, author.getId());
        } catch (final Exception e) {
            log.warn("Status {} not re-rendered: {}", messageId, e.getMessage());
        }
    }

    private String snapshot(final Author author) {
        final var listed = tasks.listForAuthor(author.getId());
        return listed.isEmpty() ? EMPTY : listed.stream().map(StatusService::line).collect(Collectors.joining("\n"));
    }

    private static InlineKeyboardButton refreshButton() {
        return new InlineKeyboardButton(REFRESH, REFRESH_DATA);
    }

    private static String line(final StatusView task) {
        return LINE.formatted(task.id(), task.title(), name(task.status()), suffix(task));
    }

    private static String suffix(final StatusView task) {
        return switch (task.status()) {
            case WAITING -> "";
            case IN_WORK -> task.takenAgo().map(since -> SINCE_TAKEN.formatted(ago(since))).orElse("");
            case DONE, FAILED -> task.finishedAgo().map(since -> SINCE_FINISHED.formatted(ago(since))).orElse("");
        };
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
