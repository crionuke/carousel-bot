package carouselbot.carousel;

import carouselbot.author.Author;
import carouselbot.card.Delivered;
import carouselbot.card.Failed;
import carouselbot.card.Language;
import carouselbot.card.Links;
import carouselbot.card.Refused;
import carouselbot.card.Shared;
import carouselbot.message.Message;
import carouselbot.servicemessage.ServiceMessages;
import carouselbot.site.CarouselLink;
import carouselbot.slide.Slide;
import carouselbot.slide.SlideService;
import carouselbot.slide.SlideSpec;
import carouselbot.task.Task;
import carouselbot.task.TaskService;
import carouselbot.task.Usage;
import carouselbot.template.Template;
import carouselbot.template.TemplateService;
import carouselbot.telegram.InputFile;
import carouselbot.telegram.InputMediaPhoto;
import carouselbot.telegram.ReplyParameters;
import carouselbot.telegram.SendMediaGroupRequest;
import carouselbot.telegram.SendMessageRequest;
import carouselbot.telegram.ShareLink;
import carouselbot.telegram.TelegramApi;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

@ApplicationScoped
@RequiredArgsConstructor
@Slf4j
public class CarouselService {

    private final TaskService tasks;
    private final SlideService slides;
    private final CarouselLink links;
    private final ShareLink shareLinks;
    private final ServiceMessages serviceMessages;
    private final TemplateService templates;
    private final ObjectMapper objectMapper;
    @RestClient
    private final TelegramApi telegramApi;

    @Transactional
    public Optional<String> accept(final long taskId, final String title, final Usage usage,
                                   final List<SlideSpec> result) {
        try {
            Carousel.require(result);
        } catch (final ResultRejectedException e) {
            tasks.fail(taskId, e.getMessage(), usage);
            return Optional.of(e.getMessage());
        }
        tasks.complete(taskId, title, usage);
        slides.store(taskId, result);
        return Optional.empty();
    }

    @Transactional
    public void deliver(final long taskId) {
        final var task = tasks.getRequired(taskId);
        final var message = task.getMessage();
        final var files = filesOf(taskId);
        final var caption = new Delivered(taskId, task.getTitle(), files.size(), templateOf(task),
                linksOf(task.getToken())).render(Language.RU);
        try {
            sendAlbum(message.getChatId(), replyTo(message), files, caption);
            log.info("Task {} album sent: {} slides", taskId, files.size());
            deleteNotice(task);
        } catch (final Exception e) {
            log.error("Task {} album not sent: {}", taskId, e.getMessage(), e);
        }
    }

    @Transactional
    public void share(final Author author, final String token) {
        final var found = tasks.getByToken(token);
        if (found.isEmpty()) {
            log.warn("Nothing shared with author {}: unknown start parameter", author.getId());
            return;
        }
        final var task = found.get();
        final var files = filesOf(task.getId());
        final var caption = new Shared(task.getId(), task.getWrittenTitle(), files.size(), linksOf(token))
                .render(Language.RU);
        try {
            sendAlbum(author.getChatId(), null, files, caption);
            log.info("Task {} album shared with author {}: {} slides", task.getId(), author.getId(), files.size());
        } catch (final Exception e) {
            log.error("Task {} album not shared with author {}: {}", task.getId(), author.getId(), e.getMessage(), e);
        }
    }

    @Transactional
    public void reportFailure(final long taskId) {
        final var task = tasks.getRequired(taskId);
        reply(task, new Failed(taskId, task.getTitle(), templateOf(task)).render(Language.RU), "failure");
    }

    @Transactional
    public void reportRefusal(final long taskId) {
        reply(tasks.getRequired(taskId), new Refused().render(Language.RU), "refusal");
    }

    private void reply(final Task task, final String text, final String what) {
        final var message = task.getMessage();
        try {
            telegramApi.sendMessage(
                    SendMessageRequest.reply(message.getChatId(), message.getTelegramMessageId(), text));
            log.info("Task {} {} reported", task.getId(), what);
            deleteNotice(task);
        } catch (final Exception e) {
            log.error("Task {} {} not reported: {}", task.getId(), what, e.getMessage(), e);
        }
    }

    private Optional<String> templateOf(final Task task) {
        return templates.find(task.getTemplateKey()).map(Template::title);
    }

    private List<InputFile> filesOf(final long taskId) {
        return slides.listOfTask(taskId).stream().map(CarouselService::fileOf).toList();
    }

    private void sendAlbum(final long chatId, final ReplyParameters reply, final List<InputFile> files,
                           final String caption) {
        final var media = IntStream.range(0, files.size())
                .mapToObj(i -> i == 0 ? InputMediaPhoto.of(files.get(i), caption) : InputMediaPhoto.of(files.get(i)))
                .toList();
        telegramApi.sendMediaGroup(new SendMediaGroupRequest(chatId, reply, media, files).toForm(objectMapper));
    }

    private void deleteNotice(final Task task) {
        task.getNoticeMessageId().ifPresent(id -> serviceMessages.delete(task.getMessage().getChatId(), id));
    }

    private Links linksOf(final String token) {
        return new Links(links.get(token), shareLinks.get(token));
    }

    private static InputFile fileOf(final Slide slide) {
        return new InputFile(slide.getName(), slide.getContent());
    }

    private static ReplyParameters replyTo(final Message message) {
        return new ReplyParameters(message.getTelegramMessageId());
    }
}
