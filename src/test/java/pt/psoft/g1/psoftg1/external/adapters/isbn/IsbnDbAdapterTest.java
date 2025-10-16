package pt.psoft.g1.psoftg1.external.adapters.isbn;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import pt.psoft.g1.psoftg1.bookmanagement.api.IsbnDTO;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link IsbnDbAdapter}.
 * <p>
 * This class validates both external behavior (opaque-box) and internal logic (transparent-box)
 * of the {@link IsbnDbAdapter}, which integrates with the ISBNdb API.
 * <p>
 * All tests are isolated using Mockito to mock HTTP interactions.
 * The Arrange–Act–Assert (AAA) pattern is used in each test for clarity.
 */
class IsbnDbAdapterTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Ensures that when the API response has a non-OK status,
         * the adapter returns {@code null}.
         */
        @Test
        void shouldReturnNullWhenResponseStatusIsNotOk() throws Exception {
            // Arrange
            RestTemplate mockRestTemplate = mock(RestTemplate.class);
            IsbnDbAdapter adapter = new IsbnDbAdapter("https://fake.api", "fakeKey") {
                {
                    var field = IsbnDbAdapter.class.getDeclaredField("restTemplate");
                    field.setAccessible(true);
                    field.set(this, mockRestTemplate);
                }
            };

            ResponseEntity<Map> mockResponse = new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            when(mockRestTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(Map.class)))
                    .thenReturn(mockResponse);

            // Act
            IsbnDTO result = adapter.getIsbnByTitle("Some Book");

            // Assert
            assertNull(result, "Expected null when response status is not 200 OK");
        }

        /**
         * Ensures that when the API returns a valid JSON response containing the "isbn" field,
         * the adapter correctly maps it to an {@link IsbnDTO}.
         */
        @Test
        void shouldReturnValidIsbnWhenResponseIsValid() throws Exception {
            // Arrange
            RestTemplate mockRestTemplate = mock(RestTemplate.class);
            IsbnDbAdapter adapter = new IsbnDbAdapter("https://fake.api", "fakeKey") {
                {
                    var field = IsbnDbAdapter.class.getDeclaredField("restTemplate");
                    field.setAccessible(true);
                    field.set(this, mockRestTemplate);
                }
            };

            Map<String, Object> body = Map.of("book", Map.of("isbn", "9783161484100"));
            ResponseEntity<Map> response = new ResponseEntity<>(body, HttpStatus.OK);

            when(mockRestTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(Map.class)))
                    .thenReturn(response);

            // Act
            IsbnDTO result = adapter.getIsbnByTitle("Clean Code");

            // Assert
            assertNotNull(result, "Expected a non-null DTO when response is valid");
            assertEquals("9783161484100", result.getIsbn(), "Expected correct ISBN mapping");
        }

        /**
         * Ensures that when the API response does not contain a "book" field,
         * the adapter returns {@code null}.
         */
        @Test
        void shouldReturnNullWhenBookFieldMissing() throws Exception {
            // Arrange
            RestTemplate mockRestTemplate = mock(RestTemplate.class);
            IsbnDbAdapter adapter = new IsbnDbAdapter("https://fake.api", "fakeKey") {
                {
                    var field = IsbnDbAdapter.class.getDeclaredField("restTemplate");
                    field.setAccessible(true);
                    field.set(this, mockRestTemplate);
                }
            };

            ResponseEntity<Map> response = new ResponseEntity<>(Map.of(), HttpStatus.OK);
            when(mockRestTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(Map.class)))
                    .thenReturn(response);

            // Act
            IsbnDTO result = adapter.getIsbnByTitle("Book Without Data");

            // Assert
            assertNull(result, "Expected null when 'book' field is missing in response");
        }

        /**
         * Ensures that when the "book" object does not contain the "isbn" key,
         * the adapter returns {@code null}.
         */
        @Test
        void shouldReturnNullWhenIsbnFieldMissing() throws Exception {
            // Arrange
            RestTemplate mockRestTemplate = mock(RestTemplate.class);
            IsbnDbAdapter adapter = new IsbnDbAdapter("https://fake.api", "fakeKey") {
                {
                    var field = IsbnDbAdapter.class.getDeclaredField("restTemplate");
                    field.setAccessible(true);
                    field.set(this, mockRestTemplate);
                }
            };

            Map<String, Object> responseMap = Map.of("book", Map.of("title", "No ISBN"));
            ResponseEntity<Map> response = new ResponseEntity<>(responseMap, HttpStatus.OK);
            when(mockRestTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(Map.class)))
                    .thenReturn(response);

            // Act
            IsbnDTO result = adapter.getIsbnByTitle("No ISBN Book");

            // Assert
            assertNull(result, "Expected null when ISBN field is missing in the response");
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {

        /**
         * Verifies that the adapter builds the correct URL
         * when constructing the request for a given title.
         */
        @Test
        void shouldBuildCorrectRequestUrl() throws Exception {
            // Arrange
            RestTemplate mockRestTemplate = mock(RestTemplate.class);
            ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);

            IsbnDbAdapter adapter = new IsbnDbAdapter("https://api2.isbndb.com", "testKey") {
                {
                    var field = IsbnDbAdapter.class.getDeclaredField("restTemplate");
                    field.setAccessible(true);
                    field.set(this, mockRestTemplate);
                }
            };

            ResponseEntity<Map> mockResponse = new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            when(mockRestTemplate.exchange(urlCaptor.capture(), any(HttpMethod.class), any(HttpEntity.class), eq(Map.class)))
                    .thenReturn(mockResponse);

            // Act
            adapter.getIsbnByTitle("Clean Code");

            // Assert
            String capturedUrl = urlCaptor.getValue();
            assertTrue(capturedUrl.startsWith("https://api2.isbndb.com/book/"));
            assertTrue(capturedUrl.contains("Clean%20Code") || capturedUrl.contains("Clean Code"),
                    "Expected URL to contain encoded book title");
        }

        /**
         * Ensures that the Authorization header is correctly set
         * with the provided API key in the request.
         */
        @Test
        void shouldIncludeAuthorizationHeader() throws Exception {
            // Arrange
            RestTemplate mockRestTemplate = mock(RestTemplate.class);
            ArgumentCaptor<HttpEntity> entityCaptor = ArgumentCaptor.forClass(HttpEntity.class);

            IsbnDbAdapter adapter = new IsbnDbAdapter("https://api2.isbndb.com", "myApiKey") {
                {
                    var field = IsbnDbAdapter.class.getDeclaredField("restTemplate");
                    field.setAccessible(true);
                    field.set(this, mockRestTemplate);
                }
            };

            ResponseEntity<Map> mockResponse = new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            when(mockRestTemplate.exchange(anyString(), eq(HttpMethod.GET), entityCaptor.capture(), eq(Map.class)))
                    .thenReturn(mockResponse);

            // Act
            adapter.getIsbnByTitle("Domain Driven Design");

            // Assert
            HttpEntity<?> capturedEntity = entityCaptor.getValue();
            HttpHeaders headers = capturedEntity.getHeaders();

            assertEquals("myApiKey", headers.getFirst("Authorization"),
                    "Expected Authorization header to contain the API key");
            assertTrue(headers.getAccept().contains(MediaType.APPLICATION_JSON),
                    "Expected Accept header to request JSON");
        }

        /**
         * Ensures that the RestTemplate is used exactly once per method invocation.
         */
        @Test
        void shouldInvokeRestTemplateOncePerCall() throws Exception {
            // Arrange
            RestTemplate mockRestTemplate = mock(RestTemplate.class);
            IsbnDbAdapter adapter = new IsbnDbAdapter("https://fake.api", "fakeKey") {
                {
                    var field = IsbnDbAdapter.class.getDeclaredField("restTemplate");
                    field.setAccessible(true);
                    field.set(this, mockRestTemplate);
                }
            };

            ResponseEntity<Map> response = new ResponseEntity<>(HttpStatus.OK);
            when(mockRestTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(Map.class)))
                    .thenReturn(response);

            // Act
            adapter.getIsbnByTitle("Book A");
            adapter.getIsbnByTitle("Book B");

            // Assert
            verify(mockRestTemplate, times(2))
                    .exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(Map.class));
        }
    }
}