package carouselbot.site;

import carouselbot.slide.Slide;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.zip.Deflater;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

final class Zip {

    private Zip() {
    }

    static byte[] of(final List<Slide> slides) {
        final var archive = new ByteArrayOutputStream();
        try (var zip = new ZipOutputStream(archive)) {
            // A Slide is already a deflated PNG; deflating it again costs time and saves nothing.
            zip.setLevel(Deflater.NO_COMPRESSION);
            for (final var slide : slides) {
                append(zip, slide);
            }
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
        return archive.toByteArray();
    }

    private static void append(final ZipOutputStream zip, final Slide slide) throws IOException {
        final var entry = new ZipEntry(slide.getName());
        if (slide.getCreatedAt() != null) {
            // The Slide's own time, so the same Carousel always archives to the same bytes.
            entry.setTime(slide.getCreatedAt().toEpochMilli());
        }
        zip.putNextEntry(entry);
        zip.write(slide.getContent());
        zip.closeEntry();
    }
}
