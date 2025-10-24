package pt.psoft.g1.psoftg1.external.adapters.isbn;

import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import pt.psoft.g1.psoftg1.bookmanagement.api.IsbnDTO;
import pt.psoft.g1.psoftg1.bookmanagement.api.IsbnMapper;
import pt.psoft.g1.psoftg1.external.service.isbn.IIsbnApiAdapter;

import java.util.List;
import java.util.Map;

/**
 * {@code GoogleBooksAdapter} is an implementation of {@link IIsbnApiAdapter}
 * that retrieves book information from the <a href="https://developers.google.com/books/docs/v1/using">Google Books API</a>.
 * <p>
 * This adapter sends HTTP GET requests to the Google Books API using a provided
 * book title and extracts the corresponding ISBN (10 or 13) from the response.
 * </p>
 *
 */
public class GoogleBooksAdapter implements IIsbnApiAdapter {

    private final String baseUrl;
    private final RestTemplate restTemplate;

    /**
     * Constructs a new {@code GoogleBooksAdapter} with the provided base URL.
     *
     * @param baseUrl the base URL of the Google Books API (e.g., {@code https://www.googleapis.com/books/v1/volumes})
     */
    public GoogleBooksAdapter(String baseUrl) {
        this.baseUrl = baseUrl;
        this.restTemplate = new RestTemplate();
    }

    /**
     * Retrieves the ISBN information for a given book title from the Google Books API.
     * <p>
     * This method builds a query using the {@code intitle:} parameter and parses the
     * API response to extract the first available ISBN (preferring ISBN-13 if found).
     * </p>
     *
     * @param title the title of the book to search for
     * @return an {@link IsbnDTO} containing the extracted ISBN, or {@code null} if not found
     */
    @Override
    public IsbnDTO getIsbnByTitle(String title) {
        String url = UriComponentsBuilder.fromHttpUrl(baseUrl)
                .queryParam("q", "intitle:" + title)
                .toUriString();

        Map<String, Object> response = restTemplate.getForObject(url, Map.class);

        if (response == null || !response.containsKey("items")) {
            return null;
        }

        List<Map<String, Object>> items = (List<Map<String, Object>>) response.get("items");
        if (items.isEmpty()) {
            return null;
        }

        Map<String, Object> volumeInfo = (Map<String, Object>) items.get(0).get("volumeInfo");
        if (volumeInfo == null || !volumeInfo.containsKey("industryIdentifiers")) {
            return null;
        }

        List<Map<String, String>> identifiers = (List<Map<String, String>>) volumeInfo.get("industryIdentifiers");
        if (identifiers.isEmpty()) {
            return null;
        }

        String isbnValue = identifiers.stream()
                .filter(id -> "ISBN_13".equals(id.get("type")))
                .map(id -> id.get("identifier"))
                .findFirst()
                .orElse(identifiers.get(0).get("identifier"));

        return IsbnMapper.toDto(isbnValue);
    }
}