package carouselbot.task;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TitleTest {

    static final String TEXT = "the text of the task";

    @Test
    void writtenAnswersTheWorkersOwnLine() {
        assertEquals("a worker title", Title.written("  a  worker\ttitle ").orElseThrow());
    }

    @Test
    void writtenAnswersNothingWhereTheWorkerWroteNone() {
        assertTrue(Title.written(null).isEmpty());
        assertTrue(Title.written("   ").isEmpty());
    }

    @Test
    void writtenCutsALongLine() {
        final var written = Title.written("x".repeat(Title.LENGTH + 10)).orElseThrow();

        assertEquals(Title.LENGTH + Title.CUT.length(), written.length());
        assertTrue(written.endsWith(Title.CUT));
    }

    @Test
    void ofFallsBackToTheHeadOfTheText() {
        assertEquals(TEXT, Title.of(null, TEXT));
        assertEquals(TEXT, Title.of("  ", TEXT));
        assertEquals("a worker title", Title.of("a worker title", TEXT));
    }
}
