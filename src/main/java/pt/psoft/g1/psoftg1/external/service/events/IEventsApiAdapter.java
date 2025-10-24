package pt.psoft.g1.psoftg1.external.service.events;

/**
 * Defines the contract for external event APIs that provide historical or notable
 * events based on a specific year and month.
 * <p>
 * Implementations of this interface (e.g., {@code NinjaApiAdapter}) encapsulate
 * the logic required to communicate with external providers, handling request
 * formatting, response parsing, and error management.
 * </p>
 * <p>
 * This abstraction allows the system to switch between different event data
 * providers at runtime (e.g., Ninja API, Wikipedia Events API) without requiring
 * changes in the service layer.
 * </p>
 */
public interface IEventsApiAdapter {

    /**
     * Retrieves a random historical or notable event from a given year and month.
     *
     * @param year  the year for which to retrieve events (e.g., 1990)
     * @param month the month for which to retrieve events (1–12)
     * @return a short textual description of a random event that occurred in the specified period
     * @throws RuntimeException if the API call fails or returns an invalid response
     */
    String getRandomEventFromYearMonth(int year, int month);
}
