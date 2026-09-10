package carouselbot.telegram;

import io.smallrye.config.ConfigMapping;

@ConfigMapping(prefix = "telegram")
public interface TelegramConfig {

    int pollTimeout();

    String botToken();
}
