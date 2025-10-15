package pt.psoft.g1.psoftg1.configuration.drivers;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Slf4j
@Configuration
@Profile("jpa_redis")
public class JpaRedisDriver {
    
    @jakarta.annotation.PostConstruct
    public void init() {
        log.info("=== ACTIVATING SQL + REDIS PERSISTENCE ===");
    }
}
