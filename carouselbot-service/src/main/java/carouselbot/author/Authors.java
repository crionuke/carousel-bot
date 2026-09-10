package carouselbot.author;

import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;

import java.util.List;

@ApplicationScoped
@AllArgsConstructor
public class Authors {

    private final AuthorConfig config;

    public boolean includes(final long telegramId) {
        return config.telegramIds().orElse(List.of()).contains(telegramId);
    }
}
