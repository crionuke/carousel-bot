package carouselbot.text;

import carouselbot.author.Author;
import carouselbot.balance.BalanceService;
import carouselbot.card.AlreadyCreated;
import carouselbot.card.Confirmation;
import carouselbot.card.Language;
import carouselbot.card.Refused;
import carouselbot.card.TextOnly;
import carouselbot.message.Message;
import carouselbot.message.MessageService;
import carouselbot.servicemessage.ServiceMessages;
import carouselbot.status.StatusService;
import carouselbot.task.TaskService;
import carouselbot.template.Template;
import carouselbot.template.TemplateService;
import carouselbot.telegram.AnswerCallbackQueryRequest;
import carouselbot.telegram.CallbackQuery;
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

    private final BalanceService balances;
    private final MessageService messages;
    private final ServiceMessages serviceMessages;
    private final StatusService statuses;
    private final TaskService tasks;
    private final TemplateService templates;
    @RestClient
    private final TelegramApi telegramApi;

    public void confirm(final Author author, final Message message) {
        if (Extraction.attempted(message.getText())) {
            serviceMessages.send(SendMessageRequest.of(author.getChatId(), new Refused().render(Language.RU)));
            log.info("Text in message {} refused: it asks for the prompt", message.getId());
            return;
        }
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
        final var buttons = offered.stream().map(template -> button(message, template)).toList();
        serviceMessages.sendLasting(SendMessageRequest.reply(author.getChatId(), message.getTelegramMessageId(),
                new Confirmation().render(Language.RU), buttons));
        log.info("Text received in message {}: {} characters, {} templates offered", message.getId(),
                message.getText().length(), offered.size());
    }

    public void askForText(final Author author) {
        serviceMessages.send(SendMessageRequest.of(author.getChatId(), new TextOnly().render(Language.RU)));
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
            answer(query, new AlreadyCreated(existing.get().getId()).text(Language.RU));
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
