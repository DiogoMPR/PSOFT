package pt.psoft.g1.psoftg1.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pt.psoft.g1.psoftg1.configuration.factories.IdGeneration.IdGenerationServiceFactory;
import pt.psoft.g1.psoftg1.configuration.factories.IdGeneration.IdGenerationStrategyFactory;
import pt.psoft.g1.psoftg1.shared.services.idGeneration.IIdGenerationService;
import pt.psoft.g1.psoftg1.shared.services.idGeneration.IIdGenerationStrategy;

/**
 * Spring configuration class responsible for wiring and exposing beans
 * related to the application's ID generation mechanism.
 * <p>
 * This configuration delegates the instantiation of both the
 * {@link IIdGenerationStrategy} and {@link IIdGenerationService}
 * to their corresponding factory classes:
 * {@link IdGenerationStrategyFactory} and {@link IdGenerationServiceFactory}.
 * </p>
 *
 * <p>
 * By leveraging the <b>Factory Design Pattern</b> and Spring's dependency injection,
 * this configuration ensures a clean separation of concerns between
 * configuration logic and object creation, improving testability and flexibility.
 * </p>
 *
 * <h3>Responsibilities:</h3>
 * <ul>
 *     <li>Provide a default {@link IIdGenerationStrategy} bean based on the
 *         environment configuration (e.g., Base65, TimestampHex).</li>
 *     <li>Provide an {@link IIdGenerationService} bean as the central entry point
 *         for ID creation across the application.</li>
 * </ul>
 *
 * <h3>Configuration Example (application.yml)</h3>
 * <pre>
 * app:
 *   id-generation:
 *     format: base65
 * </pre>
 */
@Configuration
public class IdGenerationConfig {

    private final IdGenerationStrategyFactory strategyFactory;
    private final IdGenerationServiceFactory serviceFactory;

    /**
     * Constructs the configuration with injected factory dependencies.
     *
     * @param strategyFactory the factory responsible for creating ID generation strategies
     * @param serviceFactory  the factory responsible for creating the main ID generation service
     */
    public IdGenerationConfig(IdGenerationStrategyFactory strategyFactory,
                              IdGenerationServiceFactory serviceFactory) {
        this.strategyFactory = strategyFactory;
        this.serviceFactory = serviceFactory;
    }

    /**
     * Registers the default {@link IIdGenerationStrategy} bean.
     * <p>
     * The strategy to be used (e.g., Base65 or TimestampHex) is determined
     * by the application configuration.
     * </p>
     *
     * @return the configured {@link IIdGenerationStrategy} instance
     */
    @Bean
    public IIdGenerationStrategy defaultIdGenerationStrategy() {
        return strategyFactory.createStrategy();
    }

    /**
     * Registers the {@link IIdGenerationService} bean.
     * <p>
     * This service acts as the main entry point for generating unique IDs
     * throughout the application.
     * </p>
     *
     * @return a new {@link IIdGenerationService} instance
     */
    @Bean
    public IIdGenerationService idGenerationService() {
        return serviceFactory.createService();
    }
}
