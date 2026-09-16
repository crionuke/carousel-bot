package carouselbot.task;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

@QuarkusTest
class ScrubTest {

    @Inject
    Scrub scrub;

    @Test
    void leavesADiagnosisAsItIs() {
        assertEquals("no slides drawn", scrub.of("no slides drawn"));
        assertEquals("Error: ENOENT, open 'out/01-title.png'", scrub.of("Error: ENOENT, open 'out/01-title.png'"));
        assertNull(scrub.of(null));
    }

    @Test
    void makesOneLineAndCutsWhatIsLonger() {
        assertEquals("one two three", scrub.of("  one\n two\tthree  "));
        assertEquals("a".repeat(Scrub.LENGTH) + Scrub.CUT, scrub.of("a".repeat(Scrub.LENGTH + 1)));
    }

    @Test
    void redactsTheNamesTheDrawingWorksUnder() {
        assertEquals("read … of the task", scrub.of("read TEMPLATE.md of the task"));
        assertEquals("command not found: …", scrub.of("command not found: generate-carousel"));
        assertEquals("cannot write /…/tasks/42", scrub.of("cannot write /home/worker/tasks/42"));
        assertEquals("copy … into …", scrub.of("copy data-slot into index.html"));
    }

    @Test
    void redactsWhatATemplatesRulesCarry() {
        assertEquals("panic: …", scrub.of("panic: The set the tests draw with: one kind of Slide"));
        assertEquals("The set the tests", scrub.of("The set the tests"));
    }
}
