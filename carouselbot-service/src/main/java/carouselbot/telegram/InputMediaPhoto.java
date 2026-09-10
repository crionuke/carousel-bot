package carouselbot.telegram;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record InputMediaPhoto(String type, String media, String caption) {

    public static InputMediaPhoto of(final InputFile file, final String caption) {
        return new InputMediaPhoto("photo", "attach://" + file.name(), caption);
    }
}
