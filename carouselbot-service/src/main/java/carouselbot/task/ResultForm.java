package carouselbot.task;

import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

import java.util.List;

public class ResultForm {

    /** The Slides as PNG files, one part each, named by their order. */
    @RestForm("slides")
    public List<FileUpload> slides;
}
