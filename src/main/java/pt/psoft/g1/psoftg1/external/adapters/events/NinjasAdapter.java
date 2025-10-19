package pt.psoft.g1.psoftg1.external.adapters.events;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import pt.psoft.g1.psoftg1.configuration.helpers.Events.EventDTO;
import pt.psoft.g1.psoftg1.configuration.helpers.Events.IEventsMapper;
import pt.psoft.g1.psoftg1.external.service.events.HistoricalEventsResponse;
import pt.psoft.g1.psoftg1.external.service.events.IEventsApiAdapter;
import java.util.List;

/**
 * Implementation of the {@link IEventsApiAdapter} interface that integrates with the
 * <b>API Ninjas</b> service to retrieve historical events based on a given year and month.
 * <p>
 * This adapter encapsulates the API-specific communication logic, using Spring's
 * {@link WebClient} to perform REST calls and retrieve event data in a reactive way.
 * </p>
 *
 * <h2>Responsibilities:</h2>
 * <ul>
 *   <li>Send HTTP GET requests to the API Ninjas "historicalevents" endpoint.</li>
 *   <li>Map the JSON response to a list of {@link HistoricalEventsResponse} objects.</li>
 *   <li>Select and return a random event from the retrieved list.</li>
 * </ul>
 */
@Component("ninja")
@RequiredArgsConstructor
public class NinjasAdapter implements IEventsApiAdapter {

    private final WebClient webClient;
    private final IEventsMapper eventMapper;

    /**
     * Retrieves a random historical event from the API Ninjas service
     * based on the specified year and month.
     *
     * @param year  the year for which to retrieve events (e.g., 1990)
     * @param month the month for which to retrieve events (1–12)
     * @return a textual description of a randomly selected event
     * @throws RuntimeException if the request fails or the response list is empty
     */
    @Override
    public String getRandomEventFromYearMonth(int year, int month) {
        List<HistoricalEventsResponse> responseList = webClient.get()
                .uri("historicalevents?year=" + year + "&month=" + month)
                .retrieve()
                .bodyToFlux(HistoricalEventsResponse.class)
                .collectList()
                .block();

        if (responseList == null || responseList.isEmpty()) {
            return "No events found for the specified date.";
        }

        int randomIndex = (int) (Math.random() * responseList.size());
        EventDTO eventDTO = eventMapper.toDTO(responseList.get(randomIndex));
        return eventDTO.getDescription();
    }
}
