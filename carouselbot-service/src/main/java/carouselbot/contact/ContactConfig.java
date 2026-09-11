package carouselbot.contact;

import io.smallrye.config.ConfigMapping;

import java.util.Optional;

@ConfigMapping(prefix = "contact")
public interface ContactConfig {

    Optional<String> text();
}
