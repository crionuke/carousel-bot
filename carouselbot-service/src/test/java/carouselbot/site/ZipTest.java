package carouselbot.site;

import carouselbot.slide.Slide;
import carouselbot.slide.SlideSpec;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipInputStream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ZipTest {

    static final long TASK_ID = 42;
    static final String COVER = "01-title.png";
    static final String SECOND = "02-text.png";
    static final byte[] COVER_CONTENT = {1, 2, 3};
    static final byte[] SECOND_CONTENT = {4, 5};

    @Test
    void archivesEverySlideUnderItsOwnName() throws IOException {
        final var entries = read(Zip.of(slides()));

        assertEquals(List.of(COVER, SECOND), entries.stream().map(Entry::name).toList());
        assertArrayEquals(COVER_CONTENT, entries.get(0).content());
        assertArrayEquals(SECOND_CONTENT, entries.get(1).content());
    }

    @Test
    void archivesTheSameSlidesToTheSameBytes() {
        assertArrayEquals(Zip.of(slides()), Zip.of(slides()));
    }

    private static List<Slide> slides() {
        return List.of(new Slide(TASK_ID, new SlideSpec(COVER, COVER_CONTENT)),
                new Slide(TASK_ID, new SlideSpec(SECOND, SECOND_CONTENT)));
    }

    private static List<Entry> read(final byte[] archive) throws IOException {
        final var entries = new ArrayList<Entry>();
        try (var zip = new ZipInputStream(new ByteArrayInputStream(archive))) {
            for (var entry = zip.getNextEntry(); entry != null; entry = zip.getNextEntry()) {
                entries.add(new Entry(entry.getName(), zip.readAllBytes()));
            }
            assertNull(zip.getNextEntry());
        }
        return entries;
    }

    private record Entry(String name, byte[] content) {
    }
}
