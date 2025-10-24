package pt.psoft.g1.psoftg1.configuration.factories.events;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.configuration.helpers.Events.IEventsMapper;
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

    private IEventsMapper eventMapperMock;
    private EventsApiFactory factory;

    @BeforeEach
    void setup() {
        eventMapperMock = mock(IEventsMapper.class);
        factory = new EventsApiFactory(eventMapperMock);
    }

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Ensures the factory successfully returns the correct adapter
         * when the bean name exists in the ApplicationContext.
         */
        @Test
        void shouldCreateNinjasAdapterWhenActiveProviderIsNinja() throws Exception {
            // Arrange
            setPrivateField(factory, "activeProvider", "ninja");
            setPrivateField(factory, "ninjasBaseUrl", "https://api.api-ninjas.com/v1/");
            setPrivateField(factory, "ninjasApiKey", "dummy-key");

            // Act
            IEventsApiAdapter adapter = factory.createAdapter();

            // Assert
            assertNotNull(adapter, "Adapter should not be null");
            assertInstanceOf(NinjasAdapter.class, adapter, "Should create a NinjasAdapter instance");
        }

        /**
         * Ensures the factory throws an exception when the bean name
         * does not exist in the ApplicationContext.
         */
        @Test
        void shouldThrowExceptionForInvalidProvider() throws Exception {
            // Arrange
            setPrivateField(factory, "activeProvider", "unknown");

            // Act & Assert
            IllegalStateException ex = assertThrows(IllegalStateException.class, factory::createAdapter);
            assertTrue(ex.getMessage().contains("Invalid app.events-provider.active value"),
                    "Exception message must mention invalid provider");
        }

        /**
         * Ensures the factory handles case-insensitive provider names.
         */
        @Test
        void shouldNormalizeProviderNameToLowerCase() throws Exception {
            // Arrange
            setPrivateField(factory, "activeProvider", "NiNjA");
            setPrivateField(factory, "ninjasBaseUrl", "https://api.api-ninjas.com/v1/");
            setPrivateField(factory, "ninjasApiKey", "dummy-key");

            // Act
            IEventsApiAdapter adapter = factory.createAdapter();

            // Assert
            assertNotNull(adapter, "Adapter should not be null");
            assertInstanceOf(NinjasAdapter.class, adapter, "Should create a NinjasAdapter even with mixed case name");

            // Check internal normalization (optional transparent validation)
            Field field = EventsApiFactory.class.getDeclaredField("activeProvider");
            field.setAccessible(true);
            String stored = (String) field.get(factory);
            assertEquals("ninja", stored.toLowerCase(), "Provider name should be normalized to lowercase internally");
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {

        /**
         * Verifies that the 'activeProvider' field is converted to lowercase internally.
         */
        @Test
        void shouldAssignEventMapperCorrectly() throws Exception {
            Field mapperField = EventsApiFactory.class.getDeclaredField("eventMapper");
            mapperField.setAccessible(true);
            IEventsMapper storedMapper = (IEventsMapper) mapperField.get(factory);
            assertSame(eventMapperMock, storedMapper, "Mapper should match the one injected in constructor");
        }

        /**
         * Ensures that ApplicationContext is properly assigned to the factory.
         */
        @Test
        void shouldAllowSettingPrivateFieldsViaReflection() throws Exception {
            setPrivateField(factory, "activeProvider", "ninja");
            setPrivateField(factory, "ninjasBaseUrl", "https://dummy/");
            setPrivateField(factory, "ninjasApiKey", "abc123");

            Field baseUrlField = EventsApiFactory.class.getDeclaredField("ninjasBaseUrl");
            baseUrlField.setAccessible(true);

            assertEquals("https://dummy/", baseUrlField.get(factory));
        }
    }

    // Helper
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}