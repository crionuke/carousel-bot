package carouselbot.carousel;

import carouselbot.message.Message;
import carouselbot.site.CarouselLink;
import carouselbot.slide.Slide;
import carouselbot.slide.SlideService;
import carouselbot.slide.SlideSpec;
import carouselbot.task.TaskService;
import carouselbot.task.Usage;
import carouselbot.telegram.InlineKeyboardButton;
import carouselbot.telegram.InputFile;
import carouselbot.telegram.InputMediaPhoto;
import carouselbot.telegram.ReplyParameters;
import carouselbot.telegram.SendMediaGroupRequest;
import carouselbot.telegram.SendMessageRequest;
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

    public static final String DELIVERED = "Задача №%d «%s»: карусель из %d слайдов.";
    public static final String PAGE = "Слайды в полном размере, без сжатия Telegram.";
    public static final String OPEN = "Открыть карусель";
    public static final String FAILED = "Задача №%d не выполнена.";

    private final TaskService tasks;
    private final SlideService slides;
    private final CarouselLink links;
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
        final var files = slides.listOfTask(taskId).stream().map(CarouselService::fileOf).toList();
        final var caption = DELIVERED.formatted(taskId, task.getTitle(), files.size());
        final var media = IntStream.range(0, files.size())
                .mapToObj(i -> InputMediaPhoto.of(files.get(i), i == 0 ? caption : null))
                .toList();
        try {
            telegramApi.sendMediaGroup(new SendMediaGroupRequest(message.getChatId(), replyTo(message), media, files)
                    .toForm(objectMapper));
            log.info("Task {} album sent: {} slides", taskId, files.size());
        } catch (final Exception e) {
            log.error("Task {} album not sent: {}", taskId, e.getMessage(), e);
        }
        links.get(task.getToken()).ifPresent(link -> offerPage(taskId, message, link));
    }

    private void offerPage(final long taskId, final Message message, final String link) {
        try {
            telegramApi.sendMessage(SendMessageRequest.reply(message.getChatId(), message.getTelegramMessageId(),
                    PAGE, List.of(InlineKeyboardButton.link(OPEN, link))));
            log.info("Task {} page offered", taskId);
        } catch (final Exception e) {
            log.error("Task {} page not offered: {}", taskId, e.getMessage(), e);
        }
    }

    @Transactional
    public void reportFailure(final long taskId) {
        final var message = tasks.getRequired(taskId).getMessage();
        try {
            telegramApi.sendMessage(SendMessageRequest.reply(message.getChatId(), message.getTelegramMessageId(),
                    FAILED.formatted(taskId)));
            log.info("Task {} failure reported", taskId);
        } catch (final Exception e) {
            log.error("Task {} failure not reported: {}", taskId, e.getMessage(), e);
        }
    }

    private static InputFile fileOf(final Slide slide) {
        return new InputFile(slide.getName(), slide.getContent());
    }

    private static ReplyParameters replyTo(final Message message) {
        return new ReplyParameters(message.getTelegramMessageId());
    }
}
