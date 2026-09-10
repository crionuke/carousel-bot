package carouselbot.task;

import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Path("/tasks")
@Produces(MediaType.APPLICATION_JSON)
@Slf4j
public class TaskResource {

    @GET
    public List<TaskView> all() {
        return List.of();
    }

    @GET
    @Path("/next")
    public Response next() {
        return Response.noContent().build();
    }

    @POST
    @Path("/{id}/result")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public Response result(@PathParam("id") final long id, final ResultForm form) {
        log.info("Task {} result received: {} slides", id, form.slides == null ? 0 : form.slides.size());
        return Response.accepted().build();
    }

    @POST
    @Path("/{id}/failure")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response failure(@PathParam("id") final long id, @Valid final FailureRequest request) {
        log.warn("Task {} failed: {}", id, request.reason());
        return Response.accepted().build();
    }
}
