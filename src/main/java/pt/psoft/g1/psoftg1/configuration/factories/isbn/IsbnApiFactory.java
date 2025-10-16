package pt.psoft.g1.psoftg1.configuration.factories.isbn;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.external.adapters.isbn.IsbnDbAdapter;
import pt.psoft.g1.psoftg1.external.adapters.isbn.GoogleBooksAdapter;
import pt.psoft.g1.psoftg1.external.service.isbn.IIsbnApiAdapter;

/**
 * Factory responsible for creating the correct Book API Adapter
 * based on the configuration value in application.yml.
 */
@Component
public class IsbnApiFactory implements IIsbnApiFactory {

    @Value("${app.isbn-provider.active}")
    private String activeProvider;

    @Value("${app.isbn-provider.providers.isbndb.base-url}")
    private String isbndbBaseUrl;

    @Value("${app.isbn-provider.providers.isbndb.api-key}")
    private String isbndbApiKey;

    @Value("${app.isbn-provider.providers.google_books.base-url}")
    private String googleBooksBaseUrl;

    public IIsbnApiAdapter createAdapter() {
        return switch (activeProvider.toLowerCase()) {
            case "isbndb" -> new IsbnDbAdapter(isbndbBaseUrl, isbndbApiKey);
            case "google_books" -> new GoogleBooksAdapter(googleBooksBaseUrl);
            default -> throw new IllegalStateException(
                    "Invalid app.isbn-provider.active value: " + activeProvider);
        };
    }
}
