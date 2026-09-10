package carouselbot.balance;

import io.smallrye.config.ConfigMapping;

import java.util.Optional;

@ConfigMapping(prefix = "balance")
public interface BalanceConfig {

    int initial();

    Optional<String> contact();
}
