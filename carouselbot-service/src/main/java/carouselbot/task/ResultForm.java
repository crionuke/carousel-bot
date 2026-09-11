package carouselbot.task;

import carouselbot.slide.SlideSpec;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.List;

public class ResultForm {

    @RestForm("title")
    public String title;

    @RestForm("slides")
    public List<FileUpload> slides;

    List<SlideSpec> read() {
        return slides == null ? List.of() : slides.stream().map(ResultForm::read).toList();
    }

    private static SlideSpec read(final FileUpload upload) {
        try {
            return new SlideSpec(upload.fileName(), Files.readAllBytes(upload.filePath()));
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
