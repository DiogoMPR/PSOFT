package pt.psoft.g1.psoftg1.external.service.isbn;

import pt.psoft.g1.psoftg1.bookmanagement.api.IsbnDTO;

/**
 * Defines the contract for external Book API adapters.
 * Each implementation retrieves book's ISBN from a specific provider.
 */
public interface IIsbnApiAdapter {
    /**
     * Retrieves book's ISBN by title.
     *
     * @param title The title to search for.
     * @return The retrieved ISBN information.
     */
    IsbnDTO getIsbnByTitle(String title);
}
