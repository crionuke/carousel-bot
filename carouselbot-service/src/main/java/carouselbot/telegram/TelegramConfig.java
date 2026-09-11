package carouselbot.telegram;

import io.smallrye.config.ConfigMapping;

import java.time.Duration;

@ConfigMapping(prefix = "telegram")
public interface TelegramConfig {

    int pollTimeout();

    String botToken();

    Duration serviceMessageTtl();
}
