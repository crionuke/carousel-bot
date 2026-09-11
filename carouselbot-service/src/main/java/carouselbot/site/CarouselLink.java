package carouselbot.site;

import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;

import java.util.Optional;

@ApplicationScoped
@AllArgsConstructor
public class CarouselLink {

    private final SiteConfig config;

    public Optional<String> get(final String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        return config.baseUrl()
                .map(url -> url.strip().replaceAll("/+$", ""))
                .filter(url -> !url.isEmpty())
                .map(url -> url + CarouselResource.PATH + "/" + token);
    }
}
