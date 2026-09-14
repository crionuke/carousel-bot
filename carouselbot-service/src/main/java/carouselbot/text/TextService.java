package carouselbot.text;

import carouselbot.author.Author;
import carouselbot.author.AuthorService;
import carouselbot.balance.BalanceService;
import carouselbot.message.Message;
import carouselbot.message.MessageService;
import carouselbot.servicemessage.ServiceMessages;
import carouselbot.status.StatusService;
import carouselbot.task.TaskService;
import carouselbot.template.Template;
import carouselbot.template.TemplateService;
import carouselbot.telegram.AnswerCallbackQueryRequest;
import carouselbot.telegram.CallbackQuery;
import carouselbot.telegram.Card;
import carouselbot.telegram.InlineKeyboardButton;
import carouselbot.telegram.SendMessageRequest;
import carouselbot.telegram.TelegramApi;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@ApplicationScoped
@RequiredArgsConstructor
@Slf4j
public class TextService {

    public static final String CONFIRMATION = Card.of("Выбери шаблон", "Соберу карусель из этого текста");
    public static final String ALREADY_CREATED = "Уже запущено: задача №%d.";
    public static final String TEXT_ONLY = Card.of(AuthorService.SEND_TEXT, "Картинки, стикеры и файлы я не читаю");

    private final BalanceService balances;
    private final MessageService messages;
    private final ServiceMessages serviceMessages;
    private final StatusService statuses;
    private final TaskService tasks;
    private final TemplateService templates;
    @RestClient
    private final TelegramApi telegramApi;

    public void confirm(final Author author, final Message message) {
        if (balances.isEmpty(author)) {
            balances.reportEmpty(author);
            return;
        }
        final var offered = templates.listFor(author.getTelegramId());
        if (offered.isEmpty()) {
            log.error("Text in message {} left without buttons: no template is available to author {}",
                    message.getId(), author.getId());
            return;
        }
        serviceMessages.send(SendMessageRequest.reply(author.getChatId(), message.getTelegramMessageId(),
                CONFIRMATION, offered.stream().map(template -> button(message, template)).toList()));
        log.info("Text received in message {}: {} characters, {} templates offered", message.getId(),
                message.getText().length(), offered.size());
    }

    public void askForText(final Author author) {
        serviceMessages.send(SendMessageRequest.of(author.getChatId(), TEXT_ONLY));
        log.info("Author {} asked for a text", author.getId());
    }

    public void launch(final Author author, final CallbackQuery query) {
        final var press = Press.of(query.data());
        final var text = press.flatMap(pressed -> messages.getText(pressed.messageId(), author));
        final var template = press.flatMap(
                pressed -> templates.findAvailable(pressed.templateKey(), author.getTelegramId()));
        if (text.isEmpty() || template.isEmpty()) {
            log.warn("Press by author {} ignored: callback data {} names no text or no template", author.getId(),
                    query.data());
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
        final var task = tasks.create(message, template.get().key());
        answer(query, null);
        deleteConfirmation(query);
        task.ifPresentOrElse(created -> statuses.report(author, message, created),
                () -> balances.reportEmpty(author));
    }

    private static InlineKeyboardButton button(final Message message, final Template template) {
        return new InlineKeyboardButton(template.title(), new Press(message.getId(), template.key()).data());
    }

    private void answer(final CallbackQuery query, final String text) {
        telegramApi.answerCallbackQuery(new AnswerCallbackQueryRequest(query.id(), text));
    }

    private void deleteConfirmation(final CallbackQuery query) {
        serviceMessages.delete(query.message().chat().id(), query.message().messageId());
    }
}
