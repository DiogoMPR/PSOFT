package pt.psoft.g1.psoftg1.configuration.factories.isbn;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.external.adapters.isbn.GoogleBooksAdapter;
import pt.psoft.g1.psoftg1.external.adapters.isbn.OpenLibraryAdapter;
import pt.psoft.g1.psoftg1.external.service.isbn.IIsbnApiAdapter;

/**
 * Factory responsible for creating the correct Book API Adapter
 * based on the configuration value in application.yml.
 */
@Component
public class IsbnApiFactory implements IIsbnApiFactory {

    @Value("${app.isbn-provider.active}")
    private String activeProvider;

    // Open Libray Search

    @Value("${app.isbn-provider.providers.google_books.base-url}")
    private String googleBooksBaseUrl;

    @Value("${app.isbn-provider.providers.open_library.base-url}")
    private String openLibraryBaseUrl;

    public IIsbnApiAdapter createAdapter() {
        return switch (activeProvider.toLowerCase()) {
            // Open Library Search API Adapter
            //case "Open_library_search" -> new OpenLibrarySearchAdaoter();

            case "google_books" -> new GoogleBooksAdapter(googleBooksBaseUrl);
            case "open_library" -> new OpenLibraryAdapter(openLibraryBaseUrl);
            default -> throw new IllegalStateException(
                    "Invalid app.isbn-provider.active value: " + activeProvider);
        };
    }
}
