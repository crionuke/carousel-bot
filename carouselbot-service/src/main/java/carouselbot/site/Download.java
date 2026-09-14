package carouselbot.site;

record Download(String filename, byte[] content) {

    // ASCII throughout: a Slide name is `\d{2}-[a-z0-9-]+\.png` and an id is a number, so the
    // Content-Disposition header needs no encoding.
    static final String SLIDE = "carousel-%d-%s";
    static final String ARCHIVE = "carousel-%d.zip";

    static Download ofSlide(final long taskId, final String name, final byte[] content) {
        return new Download(SLIDE.formatted(taskId, name), content);
    }

    static Download ofArchive(final long taskId, final byte[] content) {
        return new Download(ARCHIVE.formatted(taskId), content);
    }
}
