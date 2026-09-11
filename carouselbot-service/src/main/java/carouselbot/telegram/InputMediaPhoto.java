package carouselbot.telegram;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record InputMediaPhoto(String type, String media, String caption,
                              @JsonProperty("parse_mode") String parseMode) {

    private static final String PHOTO = "photo";
    private static final String HTML = "HTML";

    public static InputMediaPhoto of(final InputFile file) {
        return new InputMediaPhoto(PHOTO, attach(file), null, null);
    }

    public static InputMediaPhoto of(final InputFile file, final String caption) {
        return new InputMediaPhoto(PHOTO, attach(file), caption, HTML);
    }

    private static String attach(final InputFile file) {
        return "attach://" + file.name();
    }
}
