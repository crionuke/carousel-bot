package carouselbot.card;

import carouselbot.telegram.Html;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class CaptionTest {

    static final String TITLE = "Как читать ADR";
    static final String LINK = "https://carousel.test/c/4f0c2a";
    static final String SHARE = "https://t.me/share/url?url=https%3A%2F%2Ft.me%2Fcarouselbot%3Fstart%3D4f0c2a";
    static final String HEAD = Html.bold(TITLE) + "\n";
    static final String DELIVERED = "Задача №17, карусель из 8 слайдов";
    static final String OPEN_LINK = "<a href=\"%s\">Открыть карусель</a>".formatted(LINK);
    static final String SHARE_LINK = "<a href=\"%s\">Поделиться</a>".formatted(SHARE);
    static final Links NO_LINKS = new Links(Optional.empty(), Optional.empty());
    static final Links BOTH_LINKS = new Links(Optional.of(LINK), Optional.of(SHARE));

    @Test
    void headsWithTheTitleAndNamesTheTaskAndTheSlides() {
        assertEquals(HEAD + DELIVERED, new Delivered(17, TITLE, 8, NO_LINKS).render(Language.RU));
    }

    @Test
    void carriesThePageLinkAfterABlankLine() {
        assertEquals(HEAD + DELIVERED + "\n\n" + OPEN_LINK,
                new Delivered(17, TITLE, 8, new Links(Optional.of(LINK), Optional.empty())).render(Language.RU));
    }

    @Test
    void carriesTheShareLinkAloneWithoutThePage() {
        assertEquals(HEAD + DELIVERED + "\n\n" + SHARE_LINK,
                new Delivered(17, TITLE, 8, new Links(Optional.empty(), Optional.of(SHARE))).render(Language.RU));
    }

    @Test
    void joinsThePageAndTheShareLinkOnOneLine() {
        assertEquals(HEAD + DELIVERED + "\n\n" + OPEN_LINK + Card.SEPARATOR + SHARE_LINK,
                new Delivered(17, TITLE, 8, BOTH_LINKS).render(Language.RU));
    }

    @Test
    void escapesTheTitle() {
        assertEquals(Html.bold("a <b> & c") + "\n" + DELIVERED,
                new Delivered(17, "a <b> & c", 8, NO_LINKS).render(Language.RU));
    }

    @Test
    void sharedCaptionHeadsWithTheWrittenTitleEscaped() {
        assertEquals(Html.bold("a <b> & c") + "\nКарусель из 8 слайдов\n\n" + OPEN_LINK + Card.SEPARATOR + SHARE_LINK,
                new Shared(17, Optional.of("a <b> & c"), 8, BOTH_LINKS).render(Language.RU));
    }

    @Test
    void sharedCaptionOfAnUnnamedCarouselHeadsWithTheNumberAlone() {
        final var caption = new Shared(17, Optional.empty(), 8, NO_LINKS).render(Language.RU);
        assertEquals(Html.bold("Карусель №17") + "\n8 слайдов", caption);
        assertFalse(caption.contains(TITLE));
    }

    @Test
    void failureNamesTheTaskUnderTheTitle() {
        assertEquals(HEAD + "Задача №17 не выполнена", new Failed(17, TITLE).render(Language.RU));
    }
}
