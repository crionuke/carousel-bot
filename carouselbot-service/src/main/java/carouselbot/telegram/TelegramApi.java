package carouselbot.telegram;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import org.jboss.resteasy.reactive.RestQuery;
import org.jboss.resteasy.reactive.client.api.ClientMultipartForm;

@Path("/")
@RegisterRestClient(configKey = "telegram")
public interface TelegramApi {

    @GET
    @Path("/getUpdates")
    GetUpdatesResponse getUpdates(@RestQuery long offset, @RestQuery int timeout);

    @POST
    @Path("/sendMessage")
    SendMessageResponse sendMessage(SendMessageRequest request);

    @POST
    @Path("/sendMediaGroup")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    OkResponse sendMediaGroup(ClientMultipartForm form);

    @POST
    @Path("/editMessageText")
    SendMessageResponse editMessageText(EditMessageTextRequest request);

    @POST
    @Path("/answerCallbackQuery")
    OkResponse answerCallbackQuery(AnswerCallbackQueryRequest request);

    @POST
    @Path("/deleteMessage")
    OkResponse deleteMessage(DeleteMessageRequest request);
}
