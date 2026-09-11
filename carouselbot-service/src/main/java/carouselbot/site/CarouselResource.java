package carouselbot.site;

import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jboss.resteasy.reactive.Cache;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

import java.util.NoSuchElementException;

@Path(CarouselResource.PATH)
@AllArgsConstructor
@Slf4j
public class CarouselResource {

    static final String PATH = "/c";
    static final String PNG = "image/png";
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

    @ServerExceptionMapper
    Response notFound(final NoSuchElementException e) {
        log.warn("Request rejected: {}", e.getMessage());
        return Response.status(Response.Status.NOT_FOUND).build();
    }
}
