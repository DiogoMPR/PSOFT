package pt.psoft.g1.psoftg1.configuration.factories.events;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.external.adapters.events.NinjasAdapter;
import pt.psoft.g1.psoftg1.external.service.events.IEventsApiAdapter;
import pt.psoft.g1.psoftg1.external.service.events.IEventsApiService;

/**
 * Factory responsible for creating the correct Events API adapter
 * based on the configuration value in application.yml.
 */
@Component
public class EventsApiFactory implements IEventsApiFactory {

    private final ApplicationContext ctx;
    private final String activeProvider;

    public EventsApiFactory(ApplicationContext ctx,
                            @Value("${app.events-provider.active:ninja}") String activeProvider) {
        this.ctx = ctx;
        this.activeProvider = activeProvider.toLowerCase();
    }

    /**
     * Creates an instance of the appropriate {@link IEventsApiService}
     * implementation based on the active provider.
     *
     * @return the configured {@link IEventsApiService} instance
     */
    @Override
    public IEventsApiAdapter createAdapter() {
        if (ctx.containsBean(activeProvider)) {
            return (IEventsApiAdapter) ctx.getBean(activeProvider);
        }
        throw new IllegalStateException("No events adapter found for: " + activeProvider);
    }
}
