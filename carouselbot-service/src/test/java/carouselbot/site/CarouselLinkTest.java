package carouselbot.site;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CarouselLinkTest {

    static final String TOKEN = "4f0c2a";

    @Test
    void offersNothingWhileTheBaseUrlIsUnset() {
        assertTrue(linkTo(Optional.empty()).isEmpty());
    }

    @Test
    void offersNothingWhileTheBaseUrlIsBlank() {
        assertTrue(linkTo(Optional.of(" ")).isEmpty());
    }

    @Test
    void offersNothingForATaskWithoutAToken() {
        assertTrue(new CarouselLink(() -> Optional.of("https://carousel.test")).get(null).isEmpty());
    }

    @Test
    void joinsTheBaseUrlWithTheToken() {
        assertEquals(Optional.of("https://carousel.test/c/" + TOKEN), linkTo(Optional.of("https://carousel.test")));
    }

    @Test
    void dropsATrailingSlashOfTheBaseUrl() {
        assertEquals(Optional.of("https://carousel.test/c/" + TOKEN), linkTo(Optional.of("https://carousel.test/")));
    }

    private static Optional<String> linkTo(final Optional<String> baseUrl) {
        return new CarouselLink(() -> baseUrl).get(TOKEN);
    }
}
