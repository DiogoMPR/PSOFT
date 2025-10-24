package pt.psoft.g1.psoftg1.configuration.helpers.Events;

import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.external.service.events.HistoricalEventsResponse;

/**
 * Mapper responsible for converting external API response objects
 * into internal DTOs used within the application.
 */
@Component
public class EventsMapper implements IEventsMapper {

    /**
     * Converts a {@link HistoricalEventsResponse} (external API response)
     * into a {@link EventDTO} (internal data object).
     *
     * @param response The response object received from the external API.
     * @return The corresponding internal DTO.
     */
    public EventDTO toDTO(HistoricalEventsResponse response) {
        if (response == null) {
            return null;
        }
        return new EventDTO(
                response.getYear(),
                response.getMonth(),
                response.getDay(),
                response.getEvent()
        );
    }
}
