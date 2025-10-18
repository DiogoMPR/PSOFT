package pt.psoft.g1.psoftg1.configuration.factories.events;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.context.ApplicationContext;
import pt.psoft.g1.psoftg1.external.adapters.events.NinjasAdapter;
import pt.psoft.g1.psoftg1.external.service.events.IEventsApiAdapter;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link EventsApiFactory}.
 * <p>
 * The tests are divided into:
 * <ul>
 *   <li><b>Opaque-box tests:</b> Validate the external behavior (inputs/outputs).</li>
 *   <li><b>Transparent-box tests:</b> Validate internal logic and state transitions.</li>
 * </ul>
 */
class EventsApiFactoryTest {

    private ApplicationContext ctxMock;
    private IEventsApiAdapter adapterMock;

    @BeforeEach
    void setup() {
        ctxMock = Mockito.mock(ApplicationContext.class);
        adapterMock = Mockito.mock(NinjasAdapter.class);
    }

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Ensures the factory successfully returns the correct adapter
         * when the bean name exists in the ApplicationContext.
         */
        @Test
        void shouldReturnAdapterWhenBeanExists() {
            // Arrange
            when(ctxMock.containsBean("ninja")).thenReturn(true);
            when(ctxMock.getBean("ninja")).thenReturn(adapterMock);

            // Act
            EventsApiFactory factory = new EventsApiFactory(ctxMock, "ninja");
            IEventsApiAdapter result = factory.createAdapter();

            // Assert
            assertNotNull(result, "Adapter should not be null");
            assertEquals(adapterMock, result, "Returned adapter must match the registered bean");
            verify(ctxMock).containsBean("ninja");
            verify(ctxMock).getBean("ninja");
        }

        /**
         * Ensures the factory throws an exception when the bean name
         * does not exist in the ApplicationContext.
         */
        @Test
        void shouldThrowExceptionWhenBeanDoesNotExist() {
            // Arrange
            when(ctxMock.containsBean("unknown")).thenReturn(false);

            // Act
            EventsApiFactory factory = new EventsApiFactory(ctxMock, "unknown");

            // Assert
            IllegalStateException ex = assertThrows(IllegalStateException.class, factory::createAdapter);
            assertTrue(ex.getMessage().contains("No events adapter found for: unknown"),
                    "Exception message must mention missing provider");
            verify(ctxMock).containsBean("unknown");
            verify(ctxMock, never()).getBean(anyString());
        }

        /**
         * Ensures the factory handles case-insensitive provider names.
         */
        @Test
        void shouldNormalizeProviderNameToLowerCase() {
            // Arrange
            when(ctxMock.containsBean("ninja")).thenReturn(true);
            when(ctxMock.getBean("ninja")).thenReturn(adapterMock);

            // Act
            EventsApiFactory factory = new EventsApiFactory(ctxMock, "NiNjA");
            IEventsApiAdapter result = factory.createAdapter();

            // Assert
            assertEquals(adapterMock, result);
            verify(ctxMock).containsBean("ninja");
            verify(ctxMock).getBean("ninja");
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {

        /**
         * Verifies that the 'activeProvider' field is converted to lowercase internally.
         */
        @Test
        void shouldStoreActiveProviderInLowercase() throws Exception {
            // Arrange
            EventsApiFactory factory = new EventsApiFactory(ctxMock, "HiSTorICAL");

            // Act
            Field field = EventsApiFactory.class.getDeclaredField("activeProvider");
            field.setAccessible(true);
            String value = (String) field.get(factory);

            // Assert
            assertEquals("historical", value,
                    "Active provider should always be stored in lowercase");
        }

        /**
         * Ensures that ApplicationContext is properly assigned to the factory.
         */
        @Test
        void shouldAssignApplicationContext() throws Exception {
            // Arrange
            EventsApiFactory factory = new EventsApiFactory(ctxMock, "ninja");

            // Act
            Field ctxField = EventsApiFactory.class.getDeclaredField("ctx");
            ctxField.setAccessible(true);
            ApplicationContext storedCtx = (ApplicationContext) ctxField.get(factory);

            // Assert
            assertSame(ctxMock, storedCtx, "ApplicationContext should be the one provided in the constructor");
        }
    }
}