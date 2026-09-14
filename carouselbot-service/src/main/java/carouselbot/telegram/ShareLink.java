package carouselbot.telegram;

import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

@ApplicationScoped
@AllArgsConstructor
public class ShareLink {

    static final String BOT = "https://t.me/%s?start=%s";
    static final String SHARE = "https://t.me/share/url?url=%s";

    private final TelegramConfig config;

    public Optional<String> get(final String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        return config.botUsername()
                .map(username -> username.strip().replaceFirst("^@", ""))
                .filter(username -> !username.isEmpty())
                .map(username -> SHARE.formatted(
                        URLEncoder.encode(BOT.formatted(username, token), StandardCharsets.UTF_8)));
    }
}
