package pt.psoft.g1.psoftg1.external.adapters.isbn;

import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import pt.psoft.g1.psoftg1.bookmanagement.api.IsbnDTO;
import pt.psoft.g1.psoftg1.bookmanagement.api.IsbnMapper;
import pt.psoft.g1.psoftg1.external.service.isbn.IIsbnApiAdapter;

import java.util.Map;

/**
 * {@code IsbnDbAdapter} is an implementation of {@link IIsbnApiAdapter} that integrates
 * with the <a href="https://isbndb.com/apidocs">ISBNdb API</a> to retrieve book information.
 * <p>
 * This adapter performs an HTTP GET request to the ISBNdb API using a given book title
 * and extracts the corresponding ISBN from the JSON response.
 * </p>
 *
 * <p><b>Configuration:</b></p>
 * <ul>
 *   <li>Base URL (e.g., {@code https://api2.isbndb.com})</li>
 *   <li>API Key provided by ISBNdb</li>
 * </ul>
 */
public class IsbnDbAdapter implements IIsbnApiAdapter {

    private final String baseUrl;
    private final String apiKey;
    private final RestTemplate restTemplate;

    /**
     * Constructs a new {@code IsbnDbAdapter} with the provided base URL and API key.
     *
     * @param baseUrl the base URL of the ISBNdb API (e.g., {@code https://api2.isbndb.com})
     * @param apiKey  the API key required for authentication with ISBNdb
     */
    public IsbnDbAdapter(String baseUrl, String apiKey) {
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.restTemplate = new RestTemplate();
    }

    /**
     * Retrieves the ISBN information for a given book title from the ISBNdb API.
     * <p>
     * The method builds the API endpoint URL dynamically, attaches the authorization header,
     * performs an HTTP GET request, and maps the resulting JSON response to an {@link IsbnDTO}.
     * </p>
     *
     * @param title the title of the book to search for in the ISBNdb API
     * @return an {@link IsbnDTO} containing the retrieved ISBN,
     *         or {@code null} if the API response is empty or invalid
     *
     * @throws org.springframework.web.client.RestClientException
     *         if an error occurs during the HTTP request
     */
    @Override
    public IsbnDTO getIsbnByTitle(String title) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + "/book/" + title)
                .toUriString();

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", apiKey);
        headers.setAccept(java.util.List.of(MediaType.APPLICATION_JSON));

        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<Map> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                request,
                Map.class
        );

        if (response.getStatusCode() != HttpStatus.OK || response.getBody() == null) {
            return null;
        }

        Map<String, Object> book = (Map<String, Object>) response.getBody().get("book");
        if (book == null || !book.containsKey("isbn")) {
            return null;
        }

        String isbnValue = book.get("isbn").toString();

        return IsbnMapper.toDto(isbnValue);
    }
}