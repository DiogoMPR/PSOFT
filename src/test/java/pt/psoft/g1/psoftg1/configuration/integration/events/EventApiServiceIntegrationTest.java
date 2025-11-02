package pt.psoft.g1.psoftg1.configuration.integration.events;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.configuration.factories.events.EventsApiFactory;
import pt.psoft.g1.psoftg1.configuration.helpers.Events.IEventsMapper;
import pt.psoft.g1.psoftg1.external.service.events.EventsApiService;
import pt.psoft.g1.psoftg1.external.service.events.IEventsApiAdapter;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Integration tests between {@link EventsApiService} and {@link EventsApiFactory}.
 * <p>
 * These tests validate the interaction between the service and factory layers,
 * ensuring the correct adapter is obtained and used to fetch data.
 * </p>
 *
 * <h2>Test Scope:</h2>
 * <ul>
 *   <li>Verify that the {@link EventsApiService} correctly delegates calls
 *       to an adapter obtained via {@link EventsApiFactory}.</li>
 *   <li>Ensure exceptions are properly thrown when no adapter bean is available.</li>
 * </ul>
 */
public class EventApiServiceIntegrationTest {

    // SUT: EventsApiService + EventsApiFactory + EventMapper + EventsApiAdapter
    private EventsApiService service;
    private EventsApiFactory factory;
    private IEventsMapper eventMapper;
    private IEventsApiAdapter adapterMock;

    @BeforeEach
    void setUp() throws Exception {
        eventMapper = mock(IEventsMapper.class);
        adapterMock = mock(IEventsApiAdapter.class);

        factory = new EventsApiFactory(eventMapper);
        setPrivateField(factory, "activeProvider", "ninja");
        setPrivateField(factory, "ninjasBaseUrl", "https://api.api-ninjas.com/v1/");
        setPrivateField(factory, "ninjasApiKey", "test-api-key");

        service = new EventsApiService(factory);
    }

     // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
     @Nested
     class OpaqueBoxIntegrationTests {

     /**
      * Verifies that the service successfully retrieves an event
      * through the adapter obtained from the factory.
     */
     @Test
     void shouldReturnEventDescriptionWhenAdapterIsValid() {
         // Arrange
         EventsApiFactory spyFactory = spy(factory);
         doReturn(adapterMock).when(spyFactory).createAdapter();
         service = new EventsApiService(spyFactory);

         when(adapterMock.getRandomEventFromYearMonth(1990, 7))
                 .thenReturn("Nelson Mandela released from prison.");

         // Act
         String result = service.getRandomEventFromYearMonth(1990, 7);

         // Assert
         assertEquals("Nelson Mandela released from prison.", result);
         verify(adapterMock, times(1)).getRandomEventFromYearMonth(1990, 7);
     }

         /**
          * Ensures that the service throws a clear exception when the factory
          * is misconfigured with an invalid provider.
          */
         @Test
         void shouldThrowExceptionWhenFactoryIsInvalid() throws Exception {
             // Arrange
             setPrivateField(factory, "activeProvider", "invalid");

             // Act & Assert
             IllegalStateException ex = assertThrows(
                     IllegalStateException.class,
                     () -> service.getRandomEventFromYearMonth(2024, 10)
             );

             assertEquals("Invalid app.events-provider.active value: invalid", ex.getMessage());
         }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxIntegrationTests {

        /**
         * Validates that the factory correctly retrieves the bean
         * from the Spring context based on the active provider name.
         */
        /**
         * Verifies that the factory creates a {@link pt.psoft.g1.psoftg1.external.adapters.events.NinjasAdapter}
         * when the active provider is "ninja".
         */
        @Test
        void factoryShouldCreateNinjasAdapterWhenConfiguredAsNinja() {
            // Act
            IEventsApiAdapter adapter = factory.createAdapter();

            // Assert
            assertNotNull(adapter);
            assertEquals("pt.psoft.g1.psoftg1.external.adapters.events.NinjasAdapter",
                    adapter.getClass().getName(),
                    "Expected a NinjasAdapter instance to be created");
        }

        /**
         * Verifies that the factory throws an exception when the provider is invalid.
         */
        @Test
        void factoryShouldThrowWhenProviderIsInvalid() throws Exception {
            // Arrange
            setPrivateField(factory, "activeProvider", "unknown");

            // Act & Assert
            IllegalStateException ex = assertThrows(
                    IllegalStateException.class,
                    factory::createAdapter
            );

            assertEquals("Invalid app.events-provider.active value: unknown", ex.getMessage());
        }
    }

    // Helper
    private void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}