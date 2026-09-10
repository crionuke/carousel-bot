package carouselbot.admin;

import io.smallrye.config.ConfigMapping;

import java.util.List;
import java.util.Optional;

@ConfigMapping(prefix = "admin")
public interface AdminConfig {

    Optional<List<Long>> telegramIds();
}
