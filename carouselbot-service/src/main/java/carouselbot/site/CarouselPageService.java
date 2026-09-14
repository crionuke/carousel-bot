package carouselbot.site;

import carouselbot.slide.SlideService;
import carouselbot.task.Task;
import carouselbot.task.TaskService;
import carouselbot.telegram.ShareLink;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.NoSuchElementException;

@ApplicationScoped
@AllArgsConstructor
@Slf4j
public class CarouselPageService {

    private final TaskService tasks;
    private final SlideService slides;
    private final ShareLink shareLinks;

    @Transactional
    public CarouselView getRequired(final String token) {
        final var task = getRequiredTask(token);
        log.info("Task {} page served", task.getId());
        return CarouselView.of(task, slides.listNamesOfTask(task.getId()), shareLinks.get(token));
    }

    @Transactional
    public byte[] getRequiredSlide(final String token, final String name) {
        return contentOf(getRequiredTask(token), name);
    }

    @Transactional
    public Download getRequiredSlideDownload(final String token, final String name) {
        final var task = getRequiredTask(token);
        return Download.ofSlide(task.getId(), name, contentOf(task, name));
    }

    @Transactional
    public Download getRequiredArchive(final String token) {
        final var task = getRequiredTask(token);
        final var stored = slides.listOfTask(task.getId());
        log.info("Task {} archive served: {} slides", task.getId(), stored.size());
        return Download.ofArchive(task.getId(), Zip.of(stored));
    }

    private byte[] contentOf(final Task task, final String name) {
        return slides.getContentOfTask(task.getId(), name)
                .orElseThrow(() -> new NoSuchElementException(
                        "Task %d carries no slide %s".formatted(task.getId(), name)));
    }

    private Task getRequiredTask(final String token) {
        return tasks.getByToken(token)
                .orElseThrow(() -> new NoSuchElementException("No carousel carries the token"));
    }
}
