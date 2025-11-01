package pt.psoft.g1.psoftg1.configuration.integration.isbn;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.configuration.factories.isbn.IsbnApiFactory;
import pt.psoft.g1.psoftg1.external.adapters.isbn.GoogleBooksAdapter;
import pt.psoft.g1.psoftg1.external.service.isbn.IIsbnApiAdapter;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test suite for {@link IsbnApiFactory}, integrating adapter instantiation logic.
 *
 * <p>This class validates the correct integration between configuration properties and
 * factory logic, ensuring that the correct {@link IIsbnApiAdapter} is instantiated
 * depending on the configured provider.</p>
 *
 * <p><b>Test Type:</b> Functional Transparent-Box & Opaque-Box Integration Tests</p>
 * <p><b>SUT (System Under Test):</b> {@link IsbnApiFactory}</p>
 */
public class IsbnApiFactoryIntegrationTest {

    // SUT: IsbnApiFactory + Adapters (GoogleBooks and OpenLibrarySearch)

    private IsbnApiFactory isbnApiFactory;

    @BeforeEach
    void setup() {
        isbnApiFactory = new IsbnApiFactory();
    }

    // OPAQUE-BOX TESTS: Validate the external observable behavior of the factory
    @Nested
    class OpaqueBoxIntegrationTests {

        /**
         * Ensures that the factory correctly creates a {@link GoogleBooksAdapter}
         * when the active provider is set to "google_books".
         */
        @Test
        void createAdapter_ShouldReturnGoogleBooksAdapter_WhenGoogleBooksIsActive() throws Exception {
            // Arrange
            Field providerField = IsbnApiFactory.class.getDeclaredField("activeProvider");
            providerField.setAccessible(true);
            providerField.set(isbnApiFactory, "google_books");

            Field baseUrlField = IsbnApiFactory.class.getDeclaredField("googleBooksBaseUrl");
            baseUrlField.setAccessible(true);
            baseUrlField.set(isbnApiFactory, "https://www.googleapis.com/books/v1/volumes");

            // Act
            IIsbnApiAdapter adapter = isbnApiFactory.createAdapter();

            // Assert
            assertNotNull(adapter, "Adapter should not be null");
            assertInstanceOf(GoogleBooksAdapter.class, adapter,
                    "Factory should return a GoogleBooksAdapter instance");
        }

        // Implementar

        /*
        @Test
        void createAdapter_ShouldReturnOpenLibrarySearchApiAdapter_WhenOpenLibrarySearchIsActive() throws Exception {
         */

        /**
         * Ensures that the factory throws an {@link IllegalStateException}
         * when the configured provider is invalid or unsupported.
         */
        @Test
        void createAdapter_ShouldThrow_WhenInvalidProviderIsConfigured() throws Exception {
            // Arrange
            Field providerField = IsbnApiFactory.class.getDeclaredField("activeProvider");
            providerField.setAccessible(true);
            providerField.set(isbnApiFactory, "invalid_provider");

            // Act & Assert
            IllegalStateException ex = assertThrows(IllegalStateException.class,
                    () -> isbnApiFactory.createAdapter(),
                    "Factory should throw when provider configuration is invalid");

            assertTrue(ex.getMessage().contains("Invalid app.isbn-provider.active value"),
                    "Error message should indicate invalid configuration");
        }
    }

    // TRANSPARENT-BOX TESTS: Internal validation of factory configuration and logic
    @Nested
    class TransparentBoxIntegrationTests {

        /**
         * Verifies that the internal field {@code activeProvider} in {@link IsbnApiFactory}
         * can be dynamically injected and affects factory behavior.
         */
        @Test
        void internalActiveProviderField_ShouldAffectAdapterCreation() throws Exception {
            // Arrange
            Field providerField = IsbnApiFactory.class.getDeclaredField("activeProvider");
            providerField.setAccessible(true);
            providerField.set(isbnApiFactory, "google_books");

            Field baseUrlField = IsbnApiFactory.class.getDeclaredField("googleBooksBaseUrl");
            baseUrlField.setAccessible(true);
            baseUrlField.set(isbnApiFactory, "https://www.googleapis.com/books/v1/volumes");

            // Act
            IIsbnApiAdapter adapter = isbnApiFactory.createAdapter();

            // Access private field from adapter for verification
            Field baseUrlAdapterField = GoogleBooksAdapter.class.getDeclaredField("baseUrl");
            baseUrlAdapterField.setAccessible(true);
            String actualBaseUrl = (String) baseUrlAdapterField.get(adapter);

            // Assert
            assertEquals("https://www.googleapis.com/books/v1/volumes", actualBaseUrl,
                    "Adapter should be initialized with the correct base URL");
        }

        /**
         * Ensures that internal configuration fields are present in {@link IsbnApiFactory}.
         */
        @Test
        void internalFields_ShouldBePresentInFactory() throws Exception {
            // Act
            Field activeProviderField = IsbnApiFactory.class.getDeclaredField("activeProvider");
            Field googleBaseUrlField = IsbnApiFactory.class.getDeclaredField("googleBooksBaseUrl");

            // Assert
            assertNotNull(activeProviderField, "Field 'activeProvider' must exist");
            assertNotNull(googleBaseUrlField, "Field 'googleBooksBaseUrl' must exist");

            assertEquals(String.class, activeProviderField.getType(),
                    "'activeProvider' must be of type String");
            assertEquals(String.class, googleBaseUrlField.getType(),
                    "'googleBooksBaseUrl' must be of type String");
        }

        /**
         * Ensures that the default behavior of the factory (without any configured provider)
         * results in an {@link NullPointerException}.
         */
        @Test
        void createAdapter_ShouldThrow_WhenNoProviderConfigured() {
            // Act & Assert
            Exception ex = assertThrows(Exception.class,
                    () -> isbnApiFactory.createAdapter(),
                    "Factory should throw when no provider is set");

            assertTrue(ex instanceof NullPointerException || ex instanceof IllegalStateException,
                    "Expected either NullPointerException or IllegalStateException when provider is missing");
        }
    }
}