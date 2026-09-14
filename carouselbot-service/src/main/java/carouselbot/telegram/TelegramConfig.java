package carouselbot.telegram;

import io.smallrye.config.ConfigMapping;

import java.time.Duration;
import java.util.Optional;

@ConfigMapping(prefix = "telegram")
public interface TelegramConfig {

    int pollTimeout();

    String botToken();

    Optional<String> botUsername();

    Duration serviceMessageTtl();

    Duration serviceMessageDeletePause();
}
