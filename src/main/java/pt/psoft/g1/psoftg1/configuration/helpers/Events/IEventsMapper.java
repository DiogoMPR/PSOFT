package pt.psoft.g1.psoftg1.configuration.helpers.Events;

import pt.psoft.g1.psoftg1.external.service.events.HistoricalEventsResponse;

/**
 * Interface for mapping external API response objects into internal
 * Data Transfer Objects (DTOs) used within the application.
 * <p>
 * This abstraction allows for a clear separation between the structure
 * of the external API responses and the internal data models.
 * Implementations of this interface are responsible for transforming
 * data from {@link HistoricalEventsResponse} into {@link EventDTO}.
 * </p>
 */
public interface IEventsMapper {

    /**
     * Converts a {@link HistoricalEventsResponse} (external API response)
     * into an {@link EventDTO} (internal data object).
     *
     * @param response the external API response containing event data
     * @return the mapped {@link EventDTO} object, or {@code null} if the input is null
     */
    public EventDTO toDTO(HistoricalEventsResponse response);
}
