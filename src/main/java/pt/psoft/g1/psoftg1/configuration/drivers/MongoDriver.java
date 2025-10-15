package pt.psoft.g1.psoftg1.configuration.drivers;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Slf4j
@Configuration
@Profile("mongodb_redis")
public class MongoDriver {
    
    @jakarta.annotation.PostConstruct
    public void init() {
        log.info("=== ACTIVATING MONGODB + REDIS PERSISTENCE ===");
    }
}

