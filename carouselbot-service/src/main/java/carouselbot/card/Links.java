package carouselbot.card;

import carouselbot.telegram.Html;

import java.util.Optional;

public record Links(Optional<String> page, Optional<String> share) {

    public String text(final Language language) {
        return Card.links(page.map(url -> Html.link(Label.OPEN.text(language), url)),
                share.map(url -> Html.link(Label.SHARE.text(language), url)));
    }
}
