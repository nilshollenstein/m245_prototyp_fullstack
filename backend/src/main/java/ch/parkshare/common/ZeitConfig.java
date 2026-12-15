package ch.parkshare.common;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ZeitConfig {

    public static final ZoneId ZONE = ZoneId.of("Europe/Zurich");

    @Bean
    Clock clock() {
        return Clock.system(ZONE);
    }
}
