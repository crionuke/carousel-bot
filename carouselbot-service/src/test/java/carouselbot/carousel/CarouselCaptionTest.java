package carouselbot.carousel;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CarouselCaptionTest {

    static final String LINK = "https://carousel.test/c/4f0c2a";

    @Test
    void namesTheTaskTheTitleAndTheSlides() {
        assertEquals(CarouselService.DELIVERED.formatted(17, "Как читать ADR", 8),
                CarouselService.captionOf(17, "Как читать ADR", 8, Optional.empty()));
    }

    @Test
    void carriesTheLinkOnASecondLine() {
        assertEquals(CarouselService.DELIVERED.formatted(17, "Как читать ADR", 8) + "\n"
                        + CarouselService.PAGE.formatted(
                                "<a href=\"%s\">%s</a>".formatted(LINK, CarouselService.OPEN)),
                CarouselService.captionOf(17, "Как читать ADR", 8, Optional.of(LINK)));
    }

    @Test
    void escapesTheTitle() {
        assertEquals(CarouselService.DELIVERED.formatted(17, "a &lt;b&gt; &amp; c", 8),
                CarouselService.captionOf(17, "a <b> & c", 8, Optional.empty()));
    }
}
