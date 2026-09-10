package carouselbot.author;

import io.smallrye.config.ConfigMapping;

import java.util.List;
import java.util.Optional;

@ConfigMapping(prefix = "author")
public interface AuthorConfig {

    Optional<List<Long>> telegramIds();
}
