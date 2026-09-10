package carouselbot.telegram;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import org.jboss.resteasy.reactive.RestQuery;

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
    @Path("/answerCallbackQuery")
    OkResponse answerCallbackQuery(AnswerCallbackQueryRequest request);

    @POST
    @Path("/editMessageReplyMarkup")
    OkResponse editMessageReplyMarkup(EditMessageReplyMarkupRequest request);
}
