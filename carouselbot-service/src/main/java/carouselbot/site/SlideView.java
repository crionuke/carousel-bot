package carouselbot.site;

public record SlideView(String name, int number, String label, String filename, String url, String downloadUrl) {

    public static final String LABEL = "Слайд %d";
    public static final String DOWNLOAD = "Скачать";
    public static final String SAVE = "В галерею";

    static final String URL = CarouselResource.PATH + "/%s/slides/%s";
    static final String DOWNLOAD_URL = CarouselResource.PATH + "/%s/download/%s";

    // The name the file carries into the share sheet is the name it carries into a download:
    // one scheme, written once, so the two ways out of the Page never drift apart.
    static SlideView of(final long taskId, final String token, final String name, final int number) {
        return new SlideView(name, number, LABEL.formatted(number), Download.slideFilename(taskId, name),
                URL.formatted(token, name), DOWNLOAD_URL.formatted(token, name));
    }

    public String download() {
        return DOWNLOAD;
    }

    public String save() {
        return SAVE;
    }
}
