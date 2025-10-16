package pt.psoft.g1.psoftg1.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pt.psoft.g1.psoftg1.configuration.factories.isbn.IsbnApiFactory;
import pt.psoft.g1.psoftg1.external.service.isbn.IIsbnApiAdapter;


/**
 * Spring configuration class responsible for exposing the correct external Book API adapter.
 * <p>
 * This configuration uses a {@link IsbnApiFactory} to instantiate the appropriate implementation
 * of the {@link IIsbnApiAdapter} interface, which is used to interact with external book services
 * (e.g., for ISBN validation, metadata retrieval, etc.).
 * </p>
 */
@Configuration
public class IsbnApiConfig {

    private final IsbnApiFactory adapterFactory;

    /**
     * Constructs the configuration with the provided {@link IsbnApiFactory}.
     *
     * @param adapterFactory the factory responsible for creating the correct Book API adapter
     */
    public IsbnApiConfig(IsbnApiFactory adapterFactory) {
        this.adapterFactory = adapterFactory;
    }

    /**
     * Exposes the {@link IIsbnApiAdapter} bean created by the factory.
     *
     * @return the configured {@link IIsbnApiAdapter} instance
     */
    @Bean
    public IIsbnApiAdapter bookApiAdapter() {
        return adapterFactory.createAdapter();
    }
}