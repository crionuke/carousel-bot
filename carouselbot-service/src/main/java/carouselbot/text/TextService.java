package carouselbot.text;

import carouselbot.author.Author;
import carouselbot.balance.BalanceService;
import carouselbot.message.Message;
import carouselbot.message.MessageService;
import carouselbot.task.Task;
import carouselbot.task.TaskService;
import carouselbot.template.Template;
import carouselbot.telegram.AnswerCallbackQueryRequest;
import carouselbot.telegram.CallbackQuery;
import carouselbot.telegram.DeleteMessageRequest;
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
public class TextService {

    public static final String CONFIRMATION = "Запустить генерацию карусели из этого текста?";
    public static final String LAUNCH = "Запустить генерацию";
    public static final String CREATED = "Задача №%d создана. Перед ней в очереди: %d.";
    public static final String ALREADY_CREATED = "Уже запущено: задача №%d.";
    public static final String TEXT_ONLY = "Пришли текст — картинки, стикеры и файлы я не читаю.";

    private final BalanceService balances;
    private final MessageService messages;
    private final TaskService tasks;
    @RestClient
    private final TelegramApi telegramApi;

    public void confirm(final Author author, final Message message) {
        if (balances.isEmpty(author)) {
            balances.reportEmpty(author);
            return;
        }
        final var button = new InlineKeyboardButton(LAUNCH, String.valueOf(message.getId()));
        telegramApi.sendMessage(SendMessageRequest.reply(author.getChatId(), message.getTelegramMessageId(),
                CONFIRMATION, button));
        log.info("Text received in message {}: {} characters, confirmation sent", message.getId(),
                message.getText().length());
    }

    public void askForText(final Author author) {
        telegramApi.sendMessage(new SendMessageRequest(author.getChatId(), TEXT_ONLY));
        log.info("Author {} asked for a text", author.getId());
    }

    public void launch(final Author author, final CallbackQuery query) {
        final var text = textOf(author, query.data());
        if (text.isEmpty()) {
            log.warn("Press by author {} ignored: no text for callback data {}", author.getId(), query.data());
            answer(query, null);
            return;
        }
        final var message = text.get();
        final var existing = tasks.getByMessageId(message.getId());
        if (existing.isPresent()) {
            log.info("Press repeated: task {} exists for message {}", existing.get().getId(), message.getId());
            answer(query, ALREADY_CREATED.formatted(existing.get().getId()));
            deleteConfirmation(query);
            return;
        }
        final var task = tasks.create(message, Template.BASIC, !balances.unlimited(author));
        answer(query, null);
        deleteConfirmation(query);
        task.ifPresentOrElse(created -> report(author, message, created), () -> balances.reportEmpty(author));
    }

    private Optional<Message> textOf(final Author author, final String data) {
        try {
            return messages.getText(Long.parseLong(data), author);
        } catch (final NumberFormatException e) {
            return Optional.empty();
        }
    }

    private void report(final Author author, final Message message, final Task task) {
        final var ahead = tasks.countAhead(task);
        telegramApi.sendMessage(SendMessageRequest.reply(author.getChatId(), message.getTelegramMessageId(),
                CREATED.formatted(task.getId(), ahead) + balances.remaining(author)));
        log.info("Task {} reported to author {}: {} ahead", task.getId(), author.getId(), ahead);
    }

    private void answer(final CallbackQuery query, final String text) {
        telegramApi.answerCallbackQuery(new AnswerCallbackQueryRequest(query.id(), text));
    }

    private void deleteConfirmation(final CallbackQuery query) {
        final var messageId = query.message().messageId();
        try {
            telegramApi.deleteMessage(new DeleteMessageRequest(query.message().chat().id(), messageId));
        } catch (final Exception e) {
            log.warn("Confirmation {} not deleted: {}", messageId, e.getMessage());
        }
    }
}
