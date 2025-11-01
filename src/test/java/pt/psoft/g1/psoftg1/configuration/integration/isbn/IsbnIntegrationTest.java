package pt.psoft.g1.psoftg1.configuration.integration.isbn;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.bookmanagement.api.IsbnDTO;
import pt.psoft.g1.psoftg1.configuration.factories.isbn.IsbnApiFactory;
import pt.psoft.g1.psoftg1.external.adapters.isbn.GoogleBooksAdapter;
import pt.psoft.g1.psoftg1.external.service.isbn.IIsbnApiAdapter;
import pt.psoft.g1.psoftg1.external.service.isbn.IsbnService;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Integration test suite for {@link IsbnService}, {@link IsbnApiFactory}, and {@link GoogleBooksAdapter}.
 *
 * <p>This class validates both the external behavior (opaque-box tests)
 * and the internal configuration/logic (transparent-box tests) of the
 * ISBN lookup subsystem.</p>
 *
 * <p><b>Test Type:</b> Functional Integration (Opaque & Transparent Box)</p>
 * <p><b>SUT (System Under Test):</b> {@link IsbnService}</p>
 */
public class IsbnIntegrationTest {

    // SUT: IsbnService + IsbnApiFactory

    private IsbnApiFactory factory;
    private IsbnService service;

    @BeforeEach
    void setup() {
        factory = new IsbnApiFactory();

        try {
            Field activeProvider = IsbnApiFactory.class.getDeclaredField("activeProvider");
            activeProvider.setAccessible(true);
            activeProvider.set(factory, "google_books");

            Field googleUrl = IsbnApiFactory.class.getDeclaredField("googleBooksBaseUrl");
            googleUrl.setAccessible(true);
            googleUrl.set(factory, "https://mock.googleapis.com/books/v1/volumes");
        } catch (Exception e) {
            fail("Failed to inject configuration fields in factory setup: " + e.getMessage());
        }

        // Instantiate service with factory-created adapter
        IIsbnApiAdapter adapter = factory.createAdapter();
        service = new IsbnService(adapter);
    }

    // OPAQUE-BOX TESTS: Validate the external observable behavior of the factory
    @Nested
    class OpaqueBoxIntegrationTests {

        /**
         * Ensures that the service returns a valid {@link IsbnDTO} when the adapter
         * finds a matching ISBN for the provided title.
         */
        @Test
        void getIsbnByTitle_ShouldReturnValidIsbn_WhenAdapterFindsBook() {
            // Arrange
            IIsbnApiAdapter mockAdapter = mock(IIsbnApiAdapter.class);
            IsbnDTO mockDto = new IsbnDTO();
            mockDto.setIsbn("9780132350884");

            when(mockAdapter.getIsbnByTitle("Clean Code"))
                    .thenReturn(mockDto);

            service = new IsbnService(mockAdapter);

            // Act
            IsbnDTO result = service.getIsbnByTitle("Clean Code");

            // Assert
            assertNotNull(result, "Returned DTO should not be null");
            assertEquals("9780132350884", result.getIsbn(),
                    "Returned ISBN should match the mocked value");
            verify(mockAdapter, times(1)).getIsbnByTitle("Clean Code");
        }

        /**
         * Ensures that the service returns null when the adapter cannot find a book.
         */
        @Test
        void getIsbnByTitle_ShouldReturnNull_WhenBookNotFound() {
            // Arrange
            IIsbnApiAdapter mockAdapter = mock(IIsbnApiAdapter.class);
            when(mockAdapter.getIsbnByTitle("Unknown Title")).thenReturn(null);
            service = new IsbnService(mockAdapter);

            // Act
            IsbnDTO result = service.getIsbnByTitle("Unknown Title");

            // Assert
            assertNull(result, "Should return null when no ISBN is found");
            verify(mockAdapter, times(1)).getIsbnByTitle("Unknown Title");
        }

        /**
         * Ensures the service propagates adapter exceptions properly.
         */
        @Test
        void getIsbnByTitle_ShouldPropagateException_WhenAdapterFails() {
            // Arrange
            IIsbnApiAdapter mockAdapter = mock(IIsbnApiAdapter.class);
            when(mockAdapter.getIsbnByTitle("ErrorBook"))
                    .thenThrow(new RuntimeException("API failure"));
            service = new IsbnService(mockAdapter);

            // Act & Assert
            Exception ex = assertThrows(RuntimeException.class,
                    () -> service.getIsbnByTitle("ErrorBook"));
            assertEquals("API failure", ex.getMessage());
        }
    }

    // TRANSPARENT-BOX TESTS: Internal validation of factory configuration and logic
    @Nested
    class TransparentBoxIntegrationTests {

        /**
         * Ensures the factory correctly creates a {@link GoogleBooksAdapter}
         * when configured as the active provider.
         */
        @Test
        void factory_ShouldCreateGoogleBooksAdapter_WhenActiveProviderIsGoogleBooks() {
            IIsbnApiAdapter adapter = factory.createAdapter();

            assertNotNull(adapter, "Factory should produce a valid adapter instance");
            assertInstanceOf(GoogleBooksAdapter.class, adapter,
                    "Adapter should be of type GoogleBooksAdapter");
        }

        /**
         * Ensures the factory throws an exception when the active provider is invalid.
         */
        @Test
        void factory_ShouldThrow_WhenActiveProviderIsInvalid() throws Exception {
            Field activeProvider = IsbnApiFactory.class.getDeclaredField("activeProvider");
            activeProvider.setAccessible(true);
            activeProvider.set(factory, "invalid_provider");

            Exception ex = assertThrows(IllegalStateException.class, () -> factory.createAdapter());
            assertTrue(ex.getMessage().contains("Invalid app.isbn-provider.active value"));
        }

        /**
         * Ensures the service is properly constructed with a non-null adapter dependency.
         */
        @Test
        void service_ShouldContainInjectedAdapter() throws Exception {
            Field adapterField = IsbnService.class.getDeclaredField("isbnApiAdapter");
            adapterField.setAccessible(true);
            Object adapter = adapterField.get(service);

            assertNotNull(adapter, "Service should have a non-null adapter instance");
            assertInstanceOf(GoogleBooksAdapter.class, adapter,
                    "Injected adapter should be a GoogleBooksAdapter");
        }

        /**
         * Ensures that modifying the internal configuration dynamically
         * changes the produced adapter type accordingly.
         */
        @Test
        void factory_ShouldProduceDifferentAdapters_WhenConfigurationChanges() throws Exception {
            Field activeProvider = IsbnApiFactory.class.getDeclaredField("activeProvider");
            activeProvider.setAccessible(true);

            IIsbnApiAdapter adapter1 = factory.createAdapter();
            assertInstanceOf(GoogleBooksAdapter.class, adapter1);

            activeProvider.set(factory, "invalid_provider");
            assertThrows(IllegalStateException.class, () -> factory.createAdapter(),
                    "Invalid provider should throw exception");
        }
    }
}
