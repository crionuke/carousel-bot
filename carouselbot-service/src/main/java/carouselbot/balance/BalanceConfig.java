package carouselbot.balance;

import io.smallrye.config.ConfigMapping;

@ConfigMapping(prefix = "balance")
public interface BalanceConfig {

    int initial();
}
