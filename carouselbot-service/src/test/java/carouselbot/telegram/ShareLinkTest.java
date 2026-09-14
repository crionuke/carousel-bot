package carouselbot.telegram;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShareLinkTest {

    static final String TOKEN = "4f0c2a";
    static final String LINK = "https://t.me/share/url?url=https%3A%2F%2Ft.me%2Fcarouselbot%3Fstart%3D" + TOKEN;

    @Test
    void offersNothingWhileTheUsernameIsUnset() {
        assertTrue(linkTo(Optional.empty()).isEmpty());
    }

    @Test
    void offersNothingWhileTheUsernameIsBlank() {
        assertTrue(linkTo(Optional.of(" ")).isEmpty());
    }

    @Test
    void offersNothingForATaskWithoutAToken() {
        assertTrue(new ShareLink(config(Optional.of("carouselbot"))).get(null).isEmpty());
    }

    @Test
    void wrapsTheStartLinkInTheShareDialog() {
        assertEquals(Optional.of(LINK), linkTo(Optional.of("carouselbot")));
    }

    @Test
    void dropsTheAtOfTheUsername() {
        assertEquals(Optional.of(LINK), linkTo(Optional.of("@carouselbot")));
    }

    private static Optional<String> linkTo(final Optional<String> username) {
        return new ShareLink(config(username)).get(TOKEN);
    }

    private static TelegramConfig config(final Optional<String> username) {
        return new TelegramConfig() {
            @Override
            public int pollTimeout() {
                return 0;
            }

            @Override
            public String botToken() {
                return "";
            }

            @Override
            public Optional<String> botUsername() {
                return username;
            }

            @Override
            public Duration serviceMessageTtl() {
                return Duration.ZERO;
            }

            @Override
            public Duration serviceMessageDeletePause() {
                return Duration.ZERO;
            }
        };
    }
}
