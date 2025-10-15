package pt.psoft.g1.psoftg1.configuration.drivers;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Slf4j
@Configuration
@Profile("jpa")
public class JpaDriver {
    
    @jakarta.annotation.PostConstruct
    public void init() {
        log.info("=== ACTIVATING JPA/H2 PERSISTENCE ===");
    }
}
