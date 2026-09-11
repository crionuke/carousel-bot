package carouselbot.template;

import io.smallrye.config.ConfigMapping;

@ConfigMapping(prefix = "template")
public interface TemplateConfig {

    String root();
}
