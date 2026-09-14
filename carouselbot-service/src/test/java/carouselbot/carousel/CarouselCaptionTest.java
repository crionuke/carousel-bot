package carouselbot.carousel;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class CarouselCaptionTest {

    static final String TITLE = "Как читать ADR";
    static final String LINK = "https://carousel.test/c/4f0c2a";
    static final String SHARE = "https://t.me/share/url?url=https%3A%2F%2Ft.me%2Fcarouselbot%3Fstart%3D4f0c2a";
    static final String HEAD = CarouselService.HEAD.formatted(TITLE) + "\n";
    static final String OPEN_LINK = "<a href=\"%s\">%s</a>".formatted(LINK, CarouselService.OPEN);
    static final String SHARE_LINK = "<a href=\"%s\">%s</a>".formatted(SHARE, CarouselService.SHARE);

    @Test
    void headsWithTheTitleAndNamesTheTaskAndTheSlides() {
        assertEquals(HEAD + CarouselService.DELIVERED.formatted(17, 8),
                CarouselService.captionOf(17, TITLE, 8, Optional.empty(), Optional.empty()));
    }

    @Test
    void carriesThePageLinkAfterABlankLine() {
        assertEquals(HEAD + CarouselService.DELIVERED.formatted(17, 8) + "\n\n" + OPEN_LINK,
                CarouselService.captionOf(17, TITLE, 8, Optional.of(LINK), Optional.empty()));
    }

    @Test
    void carriesTheShareLinkAloneWithoutThePage() {
        assertEquals(HEAD + CarouselService.DELIVERED.formatted(17, 8) + "\n\n" + SHARE_LINK,
                CarouselService.captionOf(17, TITLE, 8, Optional.empty(), Optional.of(SHARE)));
    }

    @Test
    void joinsThePageAndTheShareLinkOnOneLine() {
        assertEquals(HEAD + CarouselService.DELIVERED.formatted(17, 8) + "\n\n" + OPEN_LINK
                        + CarouselService.SEPARATOR + SHARE_LINK,
                CarouselService.captionOf(17, TITLE, 8, Optional.of(LINK), Optional.of(SHARE)));
    }

    @Test
    void escapesTheTitle() {
        assertEquals(CarouselService.HEAD.formatted("a &lt;b&gt; &amp; c") + "\n"
                        + CarouselService.DELIVERED.formatted(17, 8),
                CarouselService.captionOf(17, "a <b> & c", 8, Optional.empty(), Optional.empty()));
    }

    @Test
    void sharedCaptionHeadsWithTheWrittenTitleEscaped() {
        assertEquals(CarouselService.HEAD.formatted("a &lt;b&gt; &amp; c") + "\n" + CarouselService.SHARED.formatted(8)
                        + "\n\n" + OPEN_LINK + CarouselService.SEPARATOR + SHARE_LINK,
                CarouselService.sharedCaptionOf(17, Optional.of("a <b> & c"), 8, Optional.of(LINK),
                        Optional.of(SHARE)));
    }

    @Test
    void sharedCaptionOfAnUnnamedCarouselHeadsWithTheNumberAlone() {
        final var caption = CarouselService.sharedCaptionOf(17, Optional.empty(), 8, Optional.empty(),
                Optional.empty());
        assertEquals(CarouselService.HEAD.formatted(CarouselService.UNNAMED.formatted(17)) + "\n"
                + CarouselService.SLIDES.formatted(8), caption);
        assertFalse(caption.contains(TITLE));
    }
}
