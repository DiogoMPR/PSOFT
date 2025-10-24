package pt.psoft.g1.psoftg1.external.service.events;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pt.psoft.g1.psoftg1.configuration.factories.events.IEventsApiFactory;

/**
 * Service responsible for fetching historical events from an external API.
 * <p>
 * This class delegates the actual API call to an {@link IEventsApiAdapter}
 * instance, obtained dynamically from an {@link IEventsApiFactory},
 * depending on the active configuration.
 * </p>
 *
 * <p>
 * It hides implementation details from the rest of the system, allowing the
 * external API provider to be switched without changing business logic.
 * </p>
 */
@Service
@RequiredArgsConstructor
public class EventsApiService implements IEventsApiService{

    private final IEventsApiFactory eventsApiFactory;

    /**
     * Retrieves a random historical event for the given year and month
     * using the currently active external API adapter.
     *
     * @param year  the target year
     * @param month the target month (1–12)
     * @return a random event description
     * @throws IllegalStateException if no adapter is available or API call fails
     */
    public String getRandomEventFromYearMonth(int year, int month) {
        IEventsApiAdapter adapter = eventsApiFactory.createAdapter();
        return adapter.getRandomEventFromYearMonth(year, month);
    }
}
