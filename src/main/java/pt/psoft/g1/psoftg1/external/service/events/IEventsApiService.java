package pt.psoft.g1.psoftg1.external.service.events;

/**
 * Service interface for interacting with external historical events APIs.
 * <p>
 * This interface defines the contract for retrieving event data from an
 * external API based on a given year and month. Implementations of this
 * service typically delegate to an adapter that handles the API communication.
 * </p>
 */
public interface IEventsApiService {

    /**
     * Retrieves a random historical event that occurred in the specified year and month.
     *
     * @param year  the year for which to retrieve events
     * @param month the month for which to retrieve events
     * @return a string describing a random historical event from the given period
     */
    String getRandomEventFromYearMonth(int year, int month);
}
