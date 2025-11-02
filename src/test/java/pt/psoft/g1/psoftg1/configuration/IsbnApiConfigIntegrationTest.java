package pt.psoft.g1.psoftg1.configuration;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.configuration.factories.isbn.IsbnApiFactory;
import pt.psoft.g1.psoftg1.external.service.isbn.IIsbnApiAdapter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link IsbnApiConfig}.
 * <p>
 * This class verifies that the configuration correctly exposes the expected
 * {@link IIsbnApiAdapter} bean by delegating to the {@link IsbnApiFactory}.
 * <p>
 * The tests are structured according to the Arrange–Act–Assert (AAA) pattern
 * and ensure isolation by mocking external dependencies (no Spring context is used).
 * </p>
 */
class IsbnApiConfigIntegrationTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Verifies that the configuration successfully provides an {@link IIsbnApiAdapter}
         * instance returned by the underlying factory.
         */
        @Test
        void shouldReturnAdapterInstanceProvidedByFactory() {
            // ARRANGE
            IsbnApiFactory mockFactory = mock(IsbnApiFactory.class);
            IIsbnApiAdapter mockAdapter = mock(IIsbnApiAdapter.class);
            when(mockFactory.createAdapter()).thenReturn(mockAdapter);

            IsbnApiConfig config = new IsbnApiConfig(mockFactory);

            // ACT
            IIsbnApiAdapter result = config.bookApiAdapter();

            // ASSERT
            assertNotNull(result);
            assertSame(mockAdapter, result);
            verify(mockFactory, times(1)).createAdapter();
        }

        /**
         * Verifies that if the factory throws an exception during adapter creation,
         * the same exception is propagated and not swallowed.
         */
        @Test
        void shouldPropagateExceptionThrownByFactory() {
            // ARRANGE
            IsbnApiFactory mockFactory = mock(IsbnApiFactory.class);
            when(mockFactory.createAdapter()).thenThrow(new IllegalStateException("Factory failure"));
            IsbnApiConfig config = new IsbnApiConfig(mockFactory);

            // ACT & ASSERT
            IllegalStateException ex = assertThrows(IllegalStateException.class, config::bookApiAdapter);
            assertEquals("Factory failure", ex.getMessage());
            verify(mockFactory, times(1)).createAdapter();
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {

        /**
         * Verifies that the {@link IsbnApiFactory} dependency is properly stored
         * inside the configuration after construction.
         */
        @Test
        void shouldStoreFactoryInConstructor() throws Exception {
            // ARRANGE
            IsbnApiFactory mockFactory = mock(IsbnApiFactory.class);

            // ACT
            IsbnApiConfig config = new IsbnApiConfig(mockFactory);

            // ASSERT
            var field = IsbnApiConfig.class.getDeclaredField("adapterFactory");
            field.setAccessible(true);
            Object internalFactory = field.get(config);
            assertSame(mockFactory, internalFactory);
        }

        /**
         * Verifies that the configuration does not alter or wrap
         * the adapter returned by the factory.
         */
        @Test
        void shouldNotAlterAdapterReturnedByFactory() {
            // ARRANGE
            IsbnApiFactory mockFactory = mock(IsbnApiFactory.class);
            IIsbnApiAdapter mockAdapter = mock(IIsbnApiAdapter.class);
            when(mockFactory.createAdapter()).thenReturn(mockAdapter);
            IsbnApiConfig config = new IsbnApiConfig(mockFactory);

            // ACT
            IIsbnApiAdapter result = config.bookApiAdapter();

            // ASSERT
            assertSame(mockAdapter, result);
            verify(mockFactory, times(1)).createAdapter();
        }

        /**
         * Verifies that the configuration can handle multiple calls consistently,
         * always returning the adapter produced by the factory.
         */
        @Test
        void shouldConsistentlyReturnFactoryProducedAdapterAcrossMultipleCalls() {
            // ARRANGE
            IsbnApiFactory mockFactory = mock(IsbnApiFactory.class);
            IIsbnApiAdapter mockAdapter = mock(IIsbnApiAdapter.class);
            when(mockFactory.createAdapter()).thenReturn(mockAdapter);
            IsbnApiConfig config = new IsbnApiConfig(mockFactory);

            // ACT
            IIsbnApiAdapter result1 = config.bookApiAdapter();
            IIsbnApiAdapter result2 = config.bookApiAdapter();

            // ASSERT
            assertSame(mockAdapter, result1);
            assertSame(mockAdapter, result2);
            verify(mockFactory, times(2)).createAdapter();
        }
    }
}