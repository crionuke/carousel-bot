package carouselbot.carousel;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class CarouselCaptionTest {

    static final String TITLE = "Как читать ADR";
    static final String LINK = "https://carousel.test/c/4f0c2a";
    static final String SHARE = "https://t.me/share/url?url=https%3A%2F%2Ft.me%2Fcarouselbot%3Fstart%3D4f0c2a";
    static final String PAGE_LINE = CarouselService.PAGE.formatted(
            "<a href=\"%s\">%s</a>".formatted(LINK, CarouselService.OPEN));
    static final String SHARE_LINE = CarouselService.FORWARD.formatted(
            "<a href=\"%s\">%s</a>".formatted(SHARE, CarouselService.SHARE));

    @Test
    void namesTheTaskTheTitleAndTheSlides() {
        assertEquals(CarouselService.DELIVERED.formatted(17, TITLE, 8),
                CarouselService.captionOf(17, TITLE, 8, Optional.empty(), Optional.empty()));
    }

    @Test
    void carriesTheLinkOnASecondLine() {
        assertEquals(CarouselService.DELIVERED.formatted(17, TITLE, 8) + "\n" + PAGE_LINE,
                CarouselService.captionOf(17, TITLE, 8, Optional.of(LINK), Optional.empty()));
    }

    @Test
    void carriesTheShareLinkWithoutThePage() {
        assertEquals(CarouselService.DELIVERED.formatted(17, TITLE, 8) + "\n" + SHARE_LINE,
                CarouselService.captionOf(17, TITLE, 8, Optional.empty(), Optional.of(SHARE)));
    }

    @Test
    void carriesThePageThenTheShareLink() {
        assertEquals(CarouselService.DELIVERED.formatted(17, TITLE, 8) + "\n" + PAGE_LINE + "\n" + SHARE_LINE,
                CarouselService.captionOf(17, TITLE, 8, Optional.of(LINK), Optional.of(SHARE)));
    }

    @Test
    void escapesTheTitle() {
        assertEquals(CarouselService.DELIVERED.formatted(17, "a &lt;b&gt; &amp; c", 8),
                CarouselService.captionOf(17, "a <b> & c", 8, Optional.empty(), Optional.empty()));
    }

    @Test
    void sharedCaptionNamesTheWrittenTitleEscaped() {
        assertEquals(CarouselService.SHARED_TITLED.formatted("a &lt;b&gt; &amp; c", 8) + "\n" + PAGE_LINE + "\n"
                        + SHARE_LINE,
                CarouselService.sharedCaptionOf(17, Optional.of("a <b> & c"), 8, Optional.of(LINK),
                        Optional.of(SHARE)));
    }

    @Test
    void sharedCaptionOfAnUnnamedCarouselNamesTheNumberAlone() {
        final var caption = CarouselService.sharedCaptionOf(17, Optional.empty(), 8, Optional.empty(),
                Optional.empty());
        assertEquals(CarouselService.SHARED_UNNAMED.formatted(17, 8), caption);
        assertFalse(caption.contains(TITLE));
    }
}
