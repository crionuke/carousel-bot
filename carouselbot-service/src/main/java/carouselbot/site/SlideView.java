package carouselbot.site;

public record SlideView(String name, int number, String label, String url, String downloadUrl) {

    public static final String LABEL = "Слайд %d";
    public static final String DOWNLOAD = "Скачать";

    static final String URL = CarouselResource.PATH + "/%s/slides/%s";
    static final String DOWNLOAD_URL = CarouselResource.PATH + "/%s/download/%s";

    static SlideView of(final String token, final String name, final int number) {
        return new SlideView(name, number, LABEL.formatted(number),
                URL.formatted(token, name), DOWNLOAD_URL.formatted(token, name));
    }

    public String download() {
        return DOWNLOAD;
    }
}
