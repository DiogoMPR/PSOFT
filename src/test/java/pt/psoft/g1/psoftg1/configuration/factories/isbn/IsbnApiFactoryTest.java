package pt.psoft.g1.psoftg1.configuration.factories.isbn;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.external.adapters.isbn.GoogleBooksAdapter;
import pt.psoft.g1.psoftg1.external.service.isbn.IIsbnApiAdapter;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link IsbnApiFactory}.
 * <p>
 * These tests validate that the factory correctly produces instances of
 * {@link IIsbnApiAdapter} based on the active provider defined in configuration.
 * <p>
 * The tests follow the Arrange–Act–Assert pattern, use reflection to inject
 * configuration values, and ensure isolation by not depending on Spring’s context.
 * </p>
 */
class IsbnApiFactoryTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {
        /**
         * Verifies that the factory correctly creates an instance of {@link OpenLibrarySearch}
         * when the active provider is set to "open_library_search".
         */

        // Mudar teste para OpenLibrarySearch API
        /*
        @Test
        void shouldCreateIsbnDbAdapterWhenActiveProviderIsIsbndb() throws Exception {
            // ARRANGE
            IsbnApiFactory factory = new IsbnApiFactory();
            injectPrivateField(factory, "activeProvider", "isbndb");
            injectPrivateField(factory, "isbndbBaseUrl", "https://fake.isbndb.com");
            injectPrivateField(factory, "isbndbApiKey", "fakeApiKey");

            // ACT
            IIsbnApiAdapter adapter = factory.createAdapter();

            // ASSERT
            assertNotNull(adapter);
            assertInstanceOf(IsbnDbAdapter.class, adapter);
        }
        */

        /**
         * Verifies that the factory correctly creates an instance of {@link GoogleBooksAdapter}
         * when the active provider is set to "google_books".
         */
        @Test
        void shouldCreateGoogleBooksAdapterWhenActiveProviderIsGoogleBooks() throws Exception {
            // ARRANGE
            IsbnApiFactory factory = new IsbnApiFactory();
            injectPrivateField(factory, "activeProvider", "google_books");
            injectPrivateField(factory, "googleBooksBaseUrl", "https://fake.googleapis.com/books");

            // ACT
            IIsbnApiAdapter adapter = factory.createAdapter();

            // ASSERT
            assertNotNull(adapter);
            assertInstanceOf(GoogleBooksAdapter.class, adapter);
        }

        /**
         * Verifies that the factory throws an {@link IllegalStateException}
         * when the active provider is invalid.
         */
        @Test
        void shouldThrowExceptionForInvalidProvider() throws Exception {
            // ARRANGE
            IsbnApiFactory factory = new IsbnApiFactory();
            injectPrivateField(factory, "activeProvider", "invalid_provider");

            // ACT & ASSERT
            IllegalStateException exception =
                    assertThrows(IllegalStateException.class, factory::createAdapter);

            assertTrue(exception.getMessage().contains("Invalid app.isbn-provider.active value"));
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {

        /**
         * Verifies that all required private configuration fields exist
         * and can be injected via reflection without errors.
         */

        // Acrescentar infos relativas à OpenLibrarySearch API
        @Test
        void shouldContainExpectedConfigurationFields() throws Exception {
            // ARRANGE
            IsbnApiFactory factory = new IsbnApiFactory();

            // ACT & ASSERT
            assertNotNull(getDeclaredField(factory, "activeProvider"));
            assertNotNull(getDeclaredField(factory, "googleBooksBaseUrl"));
        }

        /**
         * Verifies that setting "open_library_search" provider is case-insensitive.
         */

        // Alterar teste para OpenLibrarySearch API
        /*
        @Test
        void shouldIgnoreCaseWhenMatchingProviderName() throws Exception {
            // ARRANGE
            IsbnApiFactory factory = new IsbnApiFactory();
            injectPrivateField(factory, "activeProvider", "IsBnDb");
            injectPrivateField(factory, "isbndbBaseUrl", "https://fake.isbndb.com");
            injectPrivateField(factory, "isbndbApiKey", "fakeKey");

            // ACT
            IIsbnApiAdapter adapter = factory.createAdapter();

            // ASSERT
            assertInstanceOf(IsbnDbAdapter.class, adapter);
        }
         */

        /**
         * Verifies that the factory never returns null for a valid configuration.
         */
        @Test
        void shouldNeverReturnNullAdapterForValidProvider() throws Exception {
            // ARRANGE
            IsbnApiFactory factory = new IsbnApiFactory();
            injectPrivateField(factory, "activeProvider", "google_books");
            injectPrivateField(factory, "googleBooksBaseUrl", "https://fake.googleapis.com/books");

            // ACT
            IIsbnApiAdapter adapter = factory.createAdapter();

            // ASSERT
            assertNotNull(adapter);
        }
    }

    // Helpers

    /**
     * Injects a value into a private field using reflection.
     *
     * @param target    the target object
     * @param fieldName the name of the private field
     * @param value     the value to inject
     * @throws Exception if the field cannot be accessed or set
     */
    private static void injectPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    /**
     * Retrieves a declared field via reflection.
     *
     * @param target    the object to inspect
     * @param fieldName the name of the field
     * @return the {@link Field} instance
     * @throws Exception if the field is not found
     */
    private static Field getDeclaredField(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field;
    }
}