package carouselbot.telegram;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CardTest {

    @Test
    void headsWithTheHeadInBoldOverTheDetail() {
        assertEquals("<b>Баланс</b>\n3 карусели", Card.of("Баланс", "3 карусели"));
    }

    @Test
    void escapesTheHeadAndLeavesTheDetailAsItIs() {
        assertEquals("<b>a &lt;b&gt; &amp; c</b>\n<a href=\"x\">y</a>", Card.of("a <b> & c", "<a href=\"x\">y</a>"));
    }

    @Test
    void putsTheFootAfterABlankLine() {
        assertEquals("<b>Задача создана</b>\n№1\n\nОстаток: 2", Card.of("Задача создана", "№1", "Остаток: 2"));
    }

    @Test
    void leavesAnEmptyFootOut() {
        assertEquals("<b>Задачи</b>\n№1", Card.of("Задачи", "№1", ""));
    }

    @Test
    void joinsTheLinksThereAreWithTheSeparator() {
        assertEquals("a · c", Card.links(Optional.of("a"), Optional.empty(), Optional.of("c")));
        assertEquals("", Card.links(Optional.empty()));
    }
}
