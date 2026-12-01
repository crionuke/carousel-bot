package carouselbot.worker;

import io.smallrye.config.ConfigMapping;

@ConfigMapping(prefix = "worker")
public interface WorkerConfig {

    String token();
}
