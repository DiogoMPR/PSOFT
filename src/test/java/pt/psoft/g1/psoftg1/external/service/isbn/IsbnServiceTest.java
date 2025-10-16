package pt.psoft.g1.psoftg1.external.service.isbn;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.bookmanagement.api.IsbnDTO;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link IsbnService}.
 * <p>
 * This class verifies both external behavior and internal interactions of the {@link IsbnService},
 * ensuring correct delegation to the configured {@link IIsbnApiAdapter}.
 * <p>
 * Tests are categorized into:
 * <ul>
 *   <li><b>Opaque-box tests</b> — verify public-facing behavior without inspecting internal logic.</li>
 *   <li><b>Transparent-box tests</b> — confirm internal interactions with dependencies.</li>
 * </ul>
 * <p>
 * All tests follow the <b>Arrange–Act–Assert (AAA)</b> pattern.
 */
class IsbnServiceTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Ensures that when the adapter returns a valid {@link IsbnDTO},
         * the service returns it unchanged.
         */
        @Test
        void shouldReturnIsbnDtoWhenAdapterReturnsValidResponse() {
            // Arrange
            IIsbnApiAdapter mockAdapter = mock(IIsbnApiAdapter.class);
            IsbnDTO mockDto = new IsbnDTO();
            mockDto.setIsbn("9783161484100");
            when(mockAdapter.getIsbnByTitle("Clean Code")).thenReturn(mockDto);

            IsbnService service = new IsbnService(mockAdapter);

            // Act
            IsbnDTO result = service.getIsbnByTitle("Clean Code");

            // Assert
            assertNotNull(result, "Expected non-null result when adapter returns a valid DTO");
            assertEquals("9783161484100", result.getIsbn(), "Expected the returned ISBN to match the adapter response");
        }

        /**
         * Ensures that when the adapter returns {@code null},
         * the service also returns {@code null}.
         */
        @Test
        void shouldReturnNullWhenAdapterReturnsNull() {
            // Arrange
            IIsbnApiAdapter mockAdapter = mock(IIsbnApiAdapter.class);
            when(mockAdapter.getIsbnByTitle("Unknown Book")).thenReturn(null);

            IsbnService service = new IsbnService(mockAdapter);

            // Act
            IsbnDTO result = service.getIsbnByTitle("Unknown Book");

            // Assert
            assertNull(result, "Expected null when adapter returns null");
        }

        /**
         * Ensures that the service can handle empty or blank titles gracefully
         * and delegates them as-is to the adapter.
         */
        @Test
        void shouldDelegateEmptyTitleToAdapter() {
            // Arrange
            IIsbnApiAdapter mockAdapter = mock(IIsbnApiAdapter.class);
            IsbnService service = new IsbnService(mockAdapter);

            // Act
            service.getIsbnByTitle("");

            // Assert
            verify(mockAdapter).getIsbnByTitle("");
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {

        /**
         * Verifies that the service delegates the call to {@link IIsbnApiAdapter#getIsbnByTitle(String)} exactly once.
         */
        @Test
        void shouldInvokeAdapterOncePerCall() {
            // Arrange
            IIsbnApiAdapter mockAdapter = mock(IIsbnApiAdapter.class);
            IsbnService service = new IsbnService(mockAdapter);

            // Act
            service.getIsbnByTitle("Refactoring");

            // Assert
            verify(mockAdapter, times(1))
                    .getIsbnByTitle("Refactoring");
        }

        /**
         * Ensures that the same instance of {@link IIsbnApiAdapter}
         * provided in the constructor is used internally by the service.
         */
        @Test
        void shouldUseSameAdapterInstanceInjectedInConstructor() throws Exception {
            // Arrange
            IIsbnApiAdapter mockAdapter = mock(IIsbnApiAdapter.class);
            IsbnService service = new IsbnService(mockAdapter);

            // Act
            var field = IsbnService.class.getDeclaredField("isbnApiAdapter");
            field.setAccessible(true);
            Object injectedAdapter = field.get(service);

            // Assert
            assertSame(mockAdapter, injectedAdapter,
                    "Expected the injected adapter instance to be the same as the one used internally");
        }

        /**
         * Ensures that the adapter method is called with the correct book title argument.
         */
        @Test
        void shouldPassCorrectTitleToAdapter() {
            // Arrange
            IIsbnApiAdapter mockAdapter = mock(IIsbnApiAdapter.class);
            IsbnService service = new IsbnService(mockAdapter);

            // Act
            service.getIsbnByTitle("Domain-Driven Design");

            // Assert
            verify(mockAdapter).getIsbnByTitle("Domain-Driven Design");
        }
    }
}