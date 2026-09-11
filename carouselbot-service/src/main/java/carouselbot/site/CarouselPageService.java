package carouselbot.site;

import carouselbot.slide.SlideService;
import carouselbot.task.Task;
import carouselbot.task.TaskService;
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

    @Transactional
    public CarouselView getRequired(final String token) {
        final var task = getRequiredTask(token);
        log.info("Task {} page served", task.getId());
        return CarouselView.of(task, slides.listNamesOfTask(task.getId()));
    }

    @Transactional
    public byte[] getRequiredSlide(final String token, final String name) {
        final var task = getRequiredTask(token);
        return slides.getContentOfTask(task.getId(), name)
                .orElseThrow(() -> new NoSuchElementException(
                        "Task %d carries no slide %s".formatted(task.getId(), name)));
    }

    private Task getRequiredTask(final String token) {
        return tasks.getByToken(token)
                .orElseThrow(() -> new NoSuchElementException("No carousel carries the token"));
    }
}
