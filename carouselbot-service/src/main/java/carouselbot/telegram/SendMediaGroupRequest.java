package carouselbot.telegram;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.vertx.core.buffer.Buffer;
import org.jboss.resteasy.reactive.client.api.ClientMultipartForm;

import java.io.UncheckedIOException;
import java.util.List;

public record SendMediaGroupRequest(long chatId, ReplyParameters replyParameters, List<InputMediaPhoto> media,
                                    List<InputFile> files) {

    public ClientMultipartForm toForm(final ObjectMapper objectMapper) {
        try {
            final var form = ClientMultipartForm.create().attribute("chat_id", String.valueOf(chatId), null);
            if (replyParameters != null) {
                form.attribute("reply_parameters", objectMapper.writeValueAsString(replyParameters), null);
            }
            form.attribute("media", objectMapper.writeValueAsString(media), null);
            files.forEach(file -> form.binaryFileUpload(file.name(), file.name(), Buffer.buffer(file.content()),
                    "image/png"));
            return form;
        } catch (final JsonProcessingException e) {
            throw new UncheckedIOException(e);
        }
    }
}
