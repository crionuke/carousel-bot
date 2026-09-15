package carouselbot.status;

import carouselbot.author.Author;
import carouselbot.balance.BalanceService;
import carouselbot.card.Created;
import carouselbot.card.Label;
import carouselbot.card.Language;
import carouselbot.card.Status;
import carouselbot.card.StatusLine;
import carouselbot.message.Message;
import carouselbot.servicemessage.ServiceMessages;
import carouselbot.site.CarouselLink;
import carouselbot.task.StatusView;
import carouselbot.task.Task;
import carouselbot.task.TaskService;
import carouselbot.template.Template;
import carouselbot.template.TemplateService;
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

import java.util.Optional;

@ApplicationScoped
@RequiredArgsConstructor
@Slf4j
public class StatusService {

    public static final String REFRESH_DATA = "status";
    public static final String TASK_REFRESH_DATA = REFRESH_DATA + ":%d";

    private static final String TASK_REFRESH_PREFIX = REFRESH_DATA + ":";

    private final BalanceService balances;
    private final TaskService tasks;
    private final CarouselLink links;
    private final ServiceMessages serviceMessages;
    private final TemplateService templates;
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
        serviceMessages.sendLasting(SendMessageRequest.reply(author.getChatId(), message.getTelegramMessageId(),
                        snapshot, taskRefreshButton(task.getId())))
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
        if (pressed.isEmpty()) {
            serviceMessages.expire(chatId, messageId);
        }
        try {
            telegramApi.editMessageText(EditMessageTextRequest.of(chatId, messageId, snapshot.get(), button));
            log.info("Status {} re-rendered for author {}", messageId, author.getId());
        } catch (final Exception e) {
            log.warn("Status {} not re-rendered: {}", messageId, e.getMessage());
        }
    }

    private String snapshot(final Author author) {
        final var lines = tasks.listForAuthor(author.getId()).stream().map(this::line).toList();
        return new Status(lines).render(Language.RU);
    }

    private Optional<String> taskSnapshot(final Author author, final long taskId) {
        return tasks.findForAuthor(taskId, author.getId())
                .map(view -> new Created(line(view), balances.left(author)).render(Language.RU));
    }

    private StatusLine line(final StatusView view) {
        return new StatusLine(view, links.get(view.token()), templates.find(view.templateKey()).map(Template::title));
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
        return new InlineKeyboardButton(Label.REFRESH.text(Language.RU), REFRESH_DATA);
    }

    private static InlineKeyboardButton taskRefreshButton(final long taskId) {
        return new InlineKeyboardButton(Label.REFRESH.text(Language.RU), TASK_REFRESH_DATA.formatted(taskId));
    }
}
