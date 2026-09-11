package carouselbot.slide;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
@AllArgsConstructor
@Slf4j
public class SlideService {

    private final SlideRepository repository;

    @Transactional
    public void store(final long taskId, final List<SlideSpec> specs) {
        specs.forEach(spec -> repository.persist(new Slide(taskId, spec)));
        log.info("Task {} slides stored: {}", taskId, specs.size());
    }

    @Transactional
    public List<Slide> listOfTask(final long taskId) {
        return repository.findByTaskIdOrderByName(taskId);
    }

    @Transactional
    public List<String> listNamesOfTask(final long taskId) {
        return repository.findNamesByTaskIdOrderByName(taskId);
    }

    @Transactional
    public Optional<byte[]> getContentOfTask(final long taskId, final String name) {
        return repository.findByTaskIdAndName(taskId, name).map(Slide::getContent);
    }
}
