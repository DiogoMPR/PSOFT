package pt.psoft.g1.psoftg1.external.service.isbn;

import org.springframework.stereotype.Service;
import pt.psoft.g1.psoftg1.bookmanagement.api.IsbnDTO;

/**
 * Service responsible for retrieving ISBN information using a configured external provider.
 * <p>
 * The {@code IsbnService} serves as the intermediary between the application domain logic
 * and the external book data APIs (e.g., Google Books, ISBNdb).
 * </p>
 *
 * <h3>Responsibilities:</h3>
 * <ul>
 *   <li>Delegate ISBN lookups to the configured {@link IIsbnApiAdapter} implementation.</li>
 *   <li>Provide a unified service interface for obtaining ISBN information by book title.</li>
 *   <li>Ensure that the service layer remains independent of API-specific logic.</li>
 * </ul>
 *
 */
@Service
public class IsbnService implements IIsbnService{
    private final IIsbnApiAdapter isbnApiAdapter;

    /**
     * Constructs the service using the provided API adapter.
     *
     * @param isbnApiAdapter the adapter responsible for communicating
     *                       with the external ISBN API (must not be {@code null})
     */
    public IsbnService(IIsbnApiAdapter isbnApiAdapter) {
        this.isbnApiAdapter = isbnApiAdapter;
    }

    /**
     * Retrieves a book’s ISBN information by its title.
     *
     * @param title the title of the book to look up (must not be {@code null} or empty)
     * @return an {@link IsbnDTO} containing the ISBN information for the given title,
     *         or {@code null} if the book is not found
     */
    public IsbnDTO getIsbnByTitle(String title) {
        return isbnApiAdapter.getIsbnByTitle(title);
    }
}
