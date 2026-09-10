package carouselbot.admin;

import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;

import java.util.List;

@ApplicationScoped
@AllArgsConstructor
public class Admins {

    private final AdminConfig config;

    public boolean includes(final long telegramId) {
        return config.telegramIds().orElse(List.of()).contains(telegramId);
    }
}
