package carouselbot.card;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CardTest {

    record Sample(String head, String detail, String foot) implements Card {

        @Override
        public String head(final Language language) {
            return head;
        }

        @Override
        public String detail(final Language language) {
            return detail;
        }

        @Override
        public String foot(final Language language) {
            return foot;
        }
    }

    @Test
    void headsWithTheHeadInBoldOverTheDetail() {
        assertEquals("<b>Баланс</b>\n3 карусели", new Sample("Баланс", "3 карусели", "").render(Language.RU));
    }

    @Test
    void escapesTheHeadAndLeavesTheDetailAsItIs() {
        assertEquals("<b>a &lt;b&gt; &amp; c</b>\n<a href=\"x\">y</a>",
                new Sample("a <b> & c", "<a href=\"x\">y</a>", "").render(Language.RU));
    }

    @Test
    void putsTheFootAfterABlankLine() {
        assertEquals("<b>Задача создана</b>\n№1\n\nОстаток: 2",
                new Sample("Задача создана", "№1", "Остаток: 2").render(Language.RU));
    }

    @Test
    void joinsTheLinksThereAreWithTheSeparator() {
        assertEquals("a · c", Card.links(Optional.of("a"), Optional.empty(), Optional.of("c")));
        assertEquals("", Card.links(Optional.empty()));
    }
}
