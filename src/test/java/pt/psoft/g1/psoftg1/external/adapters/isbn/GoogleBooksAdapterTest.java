package pt.psoft.g1.psoftg1.external.adapters.isbn;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.web.client.RestTemplate;
import pt.psoft.g1.psoftg1.bookmanagement.api.IsbnDTO;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link GoogleBooksAdapter}.
 * <p>
 * These tests verify that the adapter properly constructs API requests,
 * processes responses from Google Books API, and maps them to {@link IsbnDTO}.
 * <p>
 * Tests are structured in two categories:
 * - Opaque-box: focus on expected behavior without inspecting internals.
 * - Transparent-box: verify internal interactions and consistency.
 * <p>
 * Each test follows the Arrange–Act–Assert (AAA) pattern.
 */
class GoogleBooksAdapterTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Ensures that when no items are returned from the API,
         * the adapter returns {@code null}.
         */
        @Test
        void shouldReturnNullWhenNoItemsReturned() throws Exception {
            // Arrange
            RestTemplate mockRestTemplate = mock(RestTemplate.class);
            GoogleBooksAdapter adapter = new GoogleBooksAdapter("https://example.com") {
                {
                    var field = GoogleBooksAdapter.class.getDeclaredField("restTemplate");
                    field.setAccessible(true);
                    field.set(this, mockRestTemplate);
                }
            };

            when(mockRestTemplate.getForObject(anyString(), eq(Map.class))).thenReturn(Map.of());

            // Act
            IsbnDTO result = adapter.getIsbnByTitle("Unknown Book");

            // Assert
            assertNull(result, "Expected null when no items were returned by API");
        }

        /**
         * Ensures that the adapter returns {@code null} when the response
         * lacks the "items" field entirely.
         */
        @Test
        void shouldReturnNullWhenResponseHasNoItems() {
            // ARRANGE
            RestTemplate mockRestTemplate = mock(RestTemplate.class);
            GoogleBooksAdapter adapter = new GoogleBooksAdapter("https://fake.api/books") {
                {
                    try {
                        var field = GoogleBooksAdapter.class.getDeclaredField("restTemplate");
                        field.setAccessible(true);
                        field.set(this, mockRestTemplate);
                    } catch (Exception ignored) {}
                }
            };
            when(mockRestTemplate.getForObject(anyString(), eq(Map.class)))
                    .thenReturn(Map.of("kind", "books#volumes"));

            // ACT
            IsbnDTO result = adapter.getIsbnByTitle("Title");

            // ASSERT
            assertNull(result);
        }

        /**
         * Verifies that the adapter returns {@code null} when the "items" list in the response is empty.
         */
        @Test
        void shouldReturnNullWhenItemsListIsEmpty() {
            // ARRANGE
            RestTemplate mockRestTemplate = mock(RestTemplate.class);
            GoogleBooksAdapter adapter = new GoogleBooksAdapter("https://fake.api/books") {
                {
                    try {
                        var field = GoogleBooksAdapter.class.getDeclaredField("restTemplate");
                        field.setAccessible(true);
                        field.set(this, mockRestTemplate);
                    } catch (Exception ignored) {}
                }
            };

            when(mockRestTemplate.getForObject(anyString(), eq(Map.class)))
                    .thenReturn(Map.of("items", List.of()));

            // ACT
            IsbnDTO result = adapter.getIsbnByTitle("Book");

            // ASSERT
            assertNull(result);
        }

        /**
         * Verifies that the adapter correctly extracts the ISBN-13 identifier
         * when it is available in the API response.
         */
        @Test
        void shouldCorrectlyExtractIsbn13FromResponse() {
            // ARRANGE
            RestTemplate mockRestTemplate = mock(RestTemplate.class);
            GoogleBooksAdapter adapter = new GoogleBooksAdapter("https://fake.api/books") {
                {
                    try {
                        var field = GoogleBooksAdapter.class.getDeclaredField("restTemplate");
                        field.setAccessible(true);
                        field.set(this, mockRestTemplate);
                    } catch (Exception ignored) {}
                }
            };

            Map<String, Object> response = Map.of(
                    "items", List.of(Map.of(
                            "volumeInfo", Map.of(
                                    "industryIdentifiers", List.of(
                                            Map.of("type", "ISBN_10", "identifier", "0123456789"),
                                            Map.of("type", "ISBN_13", "identifier", "9783161484100")
                                    )
                            )
                    ))
            );

            when(mockRestTemplate.getForObject(anyString(), eq(Map.class))).thenReturn(response);

            // ACT
            IsbnDTO result = adapter.getIsbnByTitle("Effective Java");

            // ASSERT
            assertNotNull(result);
            assertEquals("9783161484100", result.getIsbn());
        }

        /**
         * Ensures that the adapter falls back to the first available identifier
         * (usually ISBN-10) when no ISBN-13 entry exists.
         */
        @Test
        void shouldFallbackToFirstIdentifierWhenIsbn13Missing() {
            // ARRANGE
            RestTemplate mockRestTemplate = mock(RestTemplate.class);
            GoogleBooksAdapter adapter = new GoogleBooksAdapter("https://fake.api/books") {
                {
                    try {
                        var field = GoogleBooksAdapter.class.getDeclaredField("restTemplate");
                        field.setAccessible(true);
                        field.set(this, mockRestTemplate);
                    } catch (Exception ignored) {}
                }
            };

            Map<String, Object> response = Map.of(
                    "items", List.of(Map.of(
                            "volumeInfo", Map.of(
                                    "industryIdentifiers", List.of(
                                            Map.of("type", "ISBN_10", "identifier", "0123456789")
                                    )
                            )
                    ))
            );

            when(mockRestTemplate.getForObject(anyString(), eq(Map.class))).thenReturn(response);

            // ACT
            IsbnDTO result = adapter.getIsbnByTitle("Book");

            // ASSERT
            assertNotNull(result);
            assertEquals("0123456789", result.getIsbn());
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {

        /**
         * Ensures that the adapter correctly constructs the Google Books API query URL
         * when provided with a specific title.
         */
        @Test
        void shouldBuildCorrectQueryUrlForGivenTitle() {
            // ARRANGE
            RestTemplate mockRestTemplate = mock(RestTemplate.class);
            ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);

            GoogleBooksAdapter adapter = new GoogleBooksAdapter("https://fake.api/books") {
                {
                    try {
                        var field = GoogleBooksAdapter.class.getDeclaredField("restTemplate");
                        field.setAccessible(true);
                        field.set(this, mockRestTemplate);
                    } catch (Exception ignored) {}
                }
            };

            when(mockRestTemplate.getForObject(urlCaptor.capture(), eq(Map.class))).thenReturn(null);

            // ACT
            adapter.getIsbnByTitle("Clean Code");

            // ASSERT
            String builtUrl = urlCaptor.getValue();
            assertTrue(builtUrl.contains("q=intitle:Clean%20Code"));
            assertTrue(builtUrl.startsWith("https://fake.api/books"));
        }

        /**
         * Verifies that the adapter invokes {@link RestTemplate(String, Class)}
         * exactly once per API request.
         */
        @Test
        void shouldUseRestTemplateOncePerInvocation() {
            // ARRANGE
            RestTemplate mockRestTemplate = mock(RestTemplate.class);
            GoogleBooksAdapter adapter = new GoogleBooksAdapter("https://fake.api/books") {
                {
                    try {
                        var field = GoogleBooksAdapter.class.getDeclaredField("restTemplate");
                        field.setAccessible(true);
                        field.set(this, mockRestTemplate);
                    } catch (Exception ignored) {}
                }
            };

            when(mockRestTemplate.getForObject(anyString(), eq(Map.class))).thenReturn(null);

            // ACT
            adapter.getIsbnByTitle("Book A");
            adapter.getIsbnByTitle("Book B");

            // ASSERT
            verify(mockRestTemplate, times(2)).getForObject(anyString(), eq(Map.class));
        }

        /**
         * Ensures that when a valid "industryIdentifiers" list is returned,
         * the adapter does not return {@code null}.
         */
        @Test
        void shouldNotReturnNullForNonEmptyIdentifiersList() {
            // ARRANGE
            RestTemplate mockRestTemplate = mock(RestTemplate.class);
            GoogleBooksAdapter adapter = new GoogleBooksAdapter("https://fake.api/books") {
                {
                    try {
                        var field = GoogleBooksAdapter.class.getDeclaredField("restTemplate");
                        field.setAccessible(true);
                        field.set(this, mockRestTemplate);
                    } catch (Exception ignored) {}
                }
            };

            Map<String, Object> response = Map.of(
                    "items", List.of(Map.of(
                            "volumeInfo", Map.of(
                                    "industryIdentifiers", List.of(Map.of("type", "ISBN_13", "identifier", "9781234567897"))
                            )
                    ))
            );

            when(mockRestTemplate.getForObject(anyString(), eq(Map.class))).thenReturn(response);

            // ACT
            IsbnDTO result = adapter.getIsbnByTitle("Book C");

            // ASSERT
            assertNotNull(result);
            assertEquals("9781234567897", result.getIsbn());
        }
    }
}