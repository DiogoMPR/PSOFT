package pt.psoft.g1.psoftg1.configuration.factories.events;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import pt.psoft.g1.psoftg1.configuration.helpers.Events.IEventsMapper;
import pt.psoft.g1.psoftg1.external.adapters.events.NinjasAdapter;
import pt.psoft.g1.psoftg1.external.service.events.IEventsApiAdapter;
import pt.psoft.g1.psoftg1.external.service.events.IEventsApiService;

/**
 * Factory responsible for creating the correct Events API adapter
 * based on the configuration value in application.yml.
 */
@Component
public class EventsApiFactory implements IEventsApiFactory {

    @Value("${app.events-provider.active}")
    private String activeProvider;

    @Value("${app.events-provider.providers.ninja.base-url}")
    private String ninjasBaseUrl;

    @Value("${app.events-provider.providers.ninja.api-key}")
    private String ninjasApiKey;

    private final IEventsMapper eventMapper;

    public EventsApiFactory(IEventsMapper eventMapper) {
        this.eventMapper = eventMapper;
    }

    /**
     * Creates an instance of the appropriate {@link IEventsApiService}
     * implementation based on the active provider.
     *
     * @return the configured {@link IEventsApiService} instance
     */
    @Override
    public IEventsApiAdapter createAdapter() {
        return switch (activeProvider.toLowerCase()) {
            case "ninja" -> new NinjasAdapter(
                    WebClient.builder()
                            .baseUrl(ninjasBaseUrl)
                            .defaultHeader("X-Api-Key", ninjasApiKey)
                            .build(),
                    eventMapper
            );
            default -> throw new IllegalStateException(
                    "Invalid app.events-provider.active value: " + activeProvider);
        };
    }
}
