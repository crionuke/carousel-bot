package carouselbot.task;

import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

import java.util.List;

public class ResultForm {

    @RestForm("slides")
    public List<FileUpload> slides;
}
