package carouselbot.site;

import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jboss.resteasy.reactive.Cache;
import org.jboss.resteasy.reactive.RestResponse;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

import java.util.NoSuchElementException;

@Path(CarouselResource.PATH)
@AllArgsConstructor
@Slf4j
public class CarouselResource {

    static final String PATH = "/c";
    static final String PNG = "image/png";
    static final String ZIP = "application/zip";
    static final String ATTACHMENT = "attachment; filename=\"%s\"";
    static final int YEAR = 31_536_000;

    @CheckedTemplate
    public static class Templates {

        public static native TemplateInstance carousel(CarouselView carousel);
    }

    private final CarouselPageService pages;

    @GET
    @Path("/{token}")
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance carousel(@PathParam("token") final String token) {
        return Templates.carousel(pages.getRequired(token));
    }

    @GET
    @Path("/{token}/slides/{name}")
    @Produces(PNG)
    @Cache(maxAge = YEAR)
    public byte[] slide(@PathParam("token") final String token, @PathParam("name") final String name) {
        return pages.getRequiredSlide(token, name);
    }

    @GET
    @Path("/{token}/download/{name}")
    @Produces(PNG)
    @Cache(maxAge = YEAR)
    public RestResponse<byte[]> slideFile(@PathParam("token") final String token,
                                          @PathParam("name") final String name) {
        return attachment(pages.getRequiredSlideDownload(token, name), PNG);
    }

    @GET
    @Path("/{token}/download")
    @Produces(ZIP)
    @Cache(maxAge = YEAR)
    public RestResponse<byte[]> archive(@PathParam("token") final String token) {
        return attachment(pages.getRequiredArchive(token), ZIP);
    }

    @ServerExceptionMapper
    Response notFound(final NoSuchElementException e) {
        log.warn("Request rejected: {}", e.getMessage());
        return Response.status(Response.Status.NOT_FOUND).build();
    }

    private static RestResponse<byte[]> attachment(final Download download, final String type) {
        return RestResponse.ResponseBuilder.ok(download.content(), type)
                .header(HttpHeaders.CONTENT_DISPOSITION, ATTACHMENT.formatted(download.filename()))
                .build();
    }
}
