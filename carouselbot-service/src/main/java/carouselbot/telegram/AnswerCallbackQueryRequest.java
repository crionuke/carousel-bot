package carouselbot.telegram;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AnswerCallbackQueryRequest(@JsonProperty("callback_query_id") String callbackQueryId, String text) {
}
