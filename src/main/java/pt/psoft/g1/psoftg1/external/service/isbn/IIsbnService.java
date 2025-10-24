package pt.psoft.g1.psoftg1.external.service.isbn;

import pt.psoft.g1.psoftg1.bookmanagement.api.IsbnDTO;

/**
 * Defines the contract for all external ISBN API adapters.
 * <p>
 * Each implementation (e.g., Google Books, ISBNdb) is responsible for connecting to its
 * respective external service, performing the HTTP request, and mapping the response
 * into a standard {@link IsbnDTO} object used across the application.
 * </p>
 *
 * <h3>Responsibilities:</h3>
 * <ul>
 *     <li>Retrieve ISBN information based on a given book title.</li>
 *     <li>Translate third-party API responses into a unified {@link IsbnDTO} format.</li>
 *     <li>Encapsulate API-specific logic, keeping the service layer independent.</li>
 * </ul>
 */
public interface IIsbnService {

    /**
     * Retrieves ISBN information for a given book title.
     *
     * @param title the book title to search for (non-null and non-empty)
     * @return an {@link IsbnDTO} containing the book's ISBN and related information,
     *         or {@code null} if the book could not be found
     * @throws RuntimeException if the API call fails or returns an unexpected response
     */
    IsbnDTO getIsbnByTitle(String title);
}
