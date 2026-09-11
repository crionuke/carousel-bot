package carouselbot.template;

import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.Optional;

@ApplicationScoped
@RequiredArgsConstructor
@Slf4j
public class TemplateService {

    private final TemplateConfig config;

    private volatile Map<String, Template> templates = Map.of();

    void onStart(@Observes final StartupEvent event) {
        templates = TemplateReader.readClasspath(config.root());
        log.info("Templates read from {}: {}", config.root(), templates.keySet());
    }

    public Optional<Template> find(final String key) {
        return Optional.ofNullable(templates.get(key));
    }
}
