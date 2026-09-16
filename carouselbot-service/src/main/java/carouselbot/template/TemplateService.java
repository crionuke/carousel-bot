package carouselbot.template;

import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@ApplicationScoped
@RequiredArgsConstructor
@Slf4j
public class TemplateService {

    static final int OFFERED = 13;

    private static final Comparator<Template> BY_OWN_THEN_ORDER = Comparator.comparing(Template::common)
            .thenComparingInt(Template::order)
            .thenComparing(Template::title);

    private final TemplateConfig config;

    private volatile Map<String, Template> templates = Map.of();

    void onStart(@Observes final StartupEvent event) {
        templates = TemplateReader.readClasspath(config.root());
        log.info("Templates read from {}: {}", config.root(), templates.keySet());
    }

    public Collection<Template> all() {
        return templates.values();
    }

    public Optional<Template> find(final String key) {
        return Optional.ofNullable(templates.get(key));
    }

    public Optional<Template> findAvailable(final String key, final long telegramId) {
        return find(key).filter(template -> template.availableTo(telegramId));
    }

    public List<Template> listFor(final long telegramId) {
        return offered(templates.values(), telegramId);
    }

    static List<Template> offered(final Collection<Template> templates, final long telegramId) {
        return templates.stream()
                .filter(template -> template.availableTo(telegramId))
                .sorted(BY_OWN_THEN_ORDER)
                .limit(OFFERED)
                .toList();
    }
}
