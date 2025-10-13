package pt.psoft.g1.psoftg1.configuration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.repositories.impl.CompositeAuthorRepository;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.repositories.impl.RedisAuthorRepository;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.repositories.impl.SpringDataAuthorRepository;
import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorRepository;

@Slf4j
@Configuration
@RequiredArgsConstructor
@EnableConfigurationProperties(PersistenceConfigProperties.class)
@PropertySource("classpath:config/persistence.properties")
public class PersistenceConfiguration {

    private final PersistenceConfigProperties config;

    @Bean
    public AuthorRepository authorRepository(
            SpringDataAuthorRepository sqlRepository,
            RedisAuthorRepository redisRepository) {
        
        log.info("Configuring persistence with type: {}", config.getType());
        
        switch (config.getType().toLowerCase()) {
            case "redis":
                log.info("Using Redis-only persistence");
                return redisRepository;
                
            case "redis_sql":
                log.info("Using Redis + SQL persistence (write-through cache)");
                return new CompositeAuthorRepository(sqlRepository, redisRepository);
                
            case "redis_h2":
                log.info("Using Redis + H2 persistence (development/testing)");
                return new CompositeAuthorRepository(sqlRepository, redisRepository);
                
            case "sql":
                log.info("Using SQL persistence");
                return sqlRepository;
                
            case "h2":
            default:
                log.info("Using H2 persistence (current default)");
                return sqlRepository;
        }
    }
}