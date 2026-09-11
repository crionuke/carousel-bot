package carouselbot.task;

import carouselbot.carousel.CarouselService;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

import java.util.List;
import java.util.NoSuchElementException;

@Path("/tasks")
@Produces(MediaType.APPLICATION_JSON)
@AllArgsConstructor
@Slf4j
public class TaskResource {

    private final TaskService tasks;
    private final CarouselService carousels;

    @GET
    public List<TaskView> all() {
        return tasks.listAll();
    }

    @GET
    @Path("/next")
    public Response next() {
        return tasks.takeNext()
                .map(task -> Response.ok(task).build())
                .orElseGet(() -> Response.noContent().build());
    }

    @GET
    @Path("/{id}/text")
    @Produces(MediaType.TEXT_PLAIN)
    public String text(@PathParam("id") final long id) {
        return tasks.getText(id);
    }

    @POST
    @Path("/{id}/result")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public Response result(@PathParam("id") final long id, final ResultForm form) {
        final var rejection = carousels.accept(id, form.title, form.usage(), form.read());
        if (rejection.isPresent()) {
            carousels.reportFailure(id);
            return Response.status(Response.Status.BAD_REQUEST).entity(new RejectionResponse(rejection.get())).build();
        }
        carousels.deliver(id);
        return Response.accepted().build();
    }

    @POST
    @Path("/{id}/failure")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response failure(@PathParam("id") final long id, @Valid final FailureRequest request) {
        tasks.fail(id, request.reason(), request.usage());
        carousels.reportFailure(id);
        return Response.accepted().build();
    }

    @ServerExceptionMapper
    Response notFound(final NoSuchElementException e) {
        log.warn("Request rejected: {}", e.getMessage());
        return Response.status(Response.Status.NOT_FOUND).build();
    }

    @ServerExceptionMapper
    Response conflict(final IllegalStateException e) {
        log.warn("Request rejected: {}", e.getMessage());
        return Response.status(Response.Status.CONFLICT).build();
    }
}
