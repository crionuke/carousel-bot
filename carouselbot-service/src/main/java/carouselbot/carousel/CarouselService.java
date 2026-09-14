package carouselbot.carousel;

import carouselbot.author.Author;
import carouselbot.message.Message;
import carouselbot.servicemessage.ServiceMessages;
import carouselbot.site.CarouselLink;
import carouselbot.slide.Slide;
import carouselbot.slide.SlideService;
import carouselbot.slide.SlideSpec;
import carouselbot.task.Task;
import carouselbot.task.TaskService;
import carouselbot.task.Usage;
import carouselbot.telegram.Html;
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
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

@ApplicationScoped
@RequiredArgsConstructor
@Slf4j
public class CarouselService {

    public static final String HEAD = "<b>%s</b>";
    public static final String DELIVERED = "Задача №%d, карусель из %d слайдов";
    public static final String SHARED = "Карусель из %d слайдов";
    public static final String UNNAMED = "Карусель №%d";
    public static final String SLIDES = "%d слайдов";
    public static final String OPEN = "Открыть карусель";
    public static final String SHARE = "Поделиться";
    public static final String SEPARATOR = " · ";
    public static final String FAILED = "Задача №%d не выполнена.";

    private final TaskService tasks;
    private final SlideService slides;
    private final CarouselLink links;
    private final ShareLink shareLinks;
    private final ServiceMessages serviceMessages;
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
        final var caption = captionOf(taskId, task.getTitle(), files.size(), links.get(task.getToken()),
                shareLinks.get(task.getToken()));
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
        final var caption = sharedCaptionOf(task.getId(), task.getWrittenTitle(), files.size(), links.get(token),
                shareLinks.get(token));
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
        final var message = task.getMessage();
        try {
            telegramApi.sendMessage(SendMessageRequest.reply(message.getChatId(), message.getTelegramMessageId(),
                    FAILED.formatted(taskId)));
            log.info("Task {} failure reported", taskId);
            deleteNotice(task);
        } catch (final Exception e) {
            log.error("Task {} failure not reported: {}", taskId, e.getMessage(), e);
        }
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

    static String captionOf(final long taskId, final String title, final int slides, final Optional<String> page,
                            final Optional<String> share) {
        return lines(HEAD.formatted(Html.escape(title)), DELIVERED.formatted(taskId, slides), page, share);
    }

    static String sharedCaptionOf(final long taskId, final Optional<String> title, final int slides,
                                  final Optional<String> page, final Optional<String> share) {
        return title.map(written -> lines(HEAD.formatted(Html.escape(written)), SHARED.formatted(slides), page, share))
                .orElseGet(() -> lines(HEAD.formatted(UNNAMED.formatted(taskId)), SLIDES.formatted(slides), page,
                        share));
    }

    private static String lines(final String head, final String detail, final Optional<String> page,
                                final Optional<String> share) {
        final var links = Stream.of(page.map(url -> Html.link(OPEN, url)), share.map(url -> Html.link(SHARE, url)))
                .flatMap(Optional::stream)
                .collect(Collectors.joining(SEPARATOR));
        return head + "\n" + detail + (links.isEmpty() ? "" : "\n\n" + links);
    }

    private static InputFile fileOf(final Slide slide) {
        return new InputFile(slide.getName(), slide.getContent());
    }

    private static ReplyParameters replyTo(final Message message) {
        return new ReplyParameters(message.getTelegramMessageId());
    }
}
