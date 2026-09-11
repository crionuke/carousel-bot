package carouselbot.site;

import io.smallrye.config.ConfigMapping;

import java.util.Optional;

@ConfigMapping(prefix = "site")
public interface SiteConfig {

    Optional<String> baseUrl();
}
