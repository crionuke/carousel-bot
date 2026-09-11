package carouselbot.telegram;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HtmlTest {

    @Test
    void leavesTextWithoutMarkupAlone() {
        assertEquals("Как читать ADR", Html.escape("Как читать ADR"));
    }

    @Test
    void escapesAmpersandsAnglesAndTheirCombinations() {
        assertEquals("&amp;lt; &lt;b&gt; &amp;amp;", Html.escape("&lt; <b> &amp;"));
    }

    @Test
    void wrapsTextInAnAnchor() {
        assertEquals("<a href=\"https://carousel.test/c/4f0c2a\">Открыть карусель</a>",
                Html.link("Открыть карусель", "https://carousel.test/c/4f0c2a"));
    }

    @Test
    void escapesTheTextOfAnAnchor() {
        assertEquals("<a href=\"https://carousel.test\">a &lt;b&gt;</a>", Html.link("a <b>", "https://carousel.test"));
    }
}
