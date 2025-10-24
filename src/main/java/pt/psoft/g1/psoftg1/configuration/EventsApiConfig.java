package pt.psoft.g1.psoftg1.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pt.psoft.g1.psoftg1.configuration.factories.events.IEventsApiFactory;
import pt.psoft.g1.psoftg1.external.service.events.IEventsApiAdapter;

/**
 * Spring configuration class responsible for exposing the correct external Events API adapter.
 * <p>
 * This configuration delegates the creation of the {@link IEventsApiAdapter} implementation
 * to the {@link IEventsApiFactory}, which selects the appropriate adapter based on the
 * configuration defined in the {@code application.yml} file.
 * </p>
 * <p>
 * By using this approach, the application remains decoupled from specific implementations
 * of external event providers (e.g., API Ninjas), allowing seamless switching of providers
 * by changing a single configuration property.
 * </p>
 */
@Configuration
public class EventsApiConfig {

    private final IEventsApiFactory factory;

    /**
     * Constructs the configuration using the provided {@link IEventsApiFactory}.
     *
     * @param factory the factory responsible for creating the correct Events API adapter
     */
    public EventsApiConfig(IEventsApiFactory factory) {
        this.factory = factory;
    }

    /**
     * Exposes the {@link IEventsApiAdapter} bean created by the factory.
     *
     * @return the configured {@link IEventsApiAdapter} instance
     */
    @Bean
    public IEventsApiAdapter eventsApiAdapter() {
        return factory.createAdapter();
    }
}
