package pt.psoft.g1.psoftg1.external.service.events;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import pt.psoft.g1.psoftg1.configuration.factories.events.IEventsApiFactory;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link EventsApiService}.
 *
 * <p>Tests ensure that the service correctly delegates to the proper adapter
 * provided by the {@link IEventsApiFactory}, and properly handles normal
 * and exceptional flows.</p>
 *
 * <p>All tests follow the Arrange–Act–Assert (AAA) pattern.</p>
 */
class EventsApiServiceTest {

    @Mock
    private IEventsApiFactory eventsApiFactory;

    @Mock
    private IEventsApiAdapter eventsApiAdapter;

    private EventsApiService eventsApiService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        eventsApiService = new EventsApiService(eventsApiFactory);
    }


    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Ensures that when the factory returns a valid adapter,
         * the service returns the expected event description.
         */
        @Test
        void shouldReturnEventDescriptionWhenAdapterReturnsValidResponse() {
            // Arrange
            when(eventsApiFactory.createAdapter()).thenReturn(eventsApiAdapter);
            when(eventsApiAdapter.getRandomEventFromYearMonth(1999, 12))
                    .thenReturn("Y2K preparations begin");

            // Act
            String result = eventsApiService.getRandomEventFromYearMonth(1999, 12);

            // Assert
            assertEquals("Y2K preparations begin", result);
            verify(eventsApiFactory).createAdapter();
            verify(eventsApiAdapter).getRandomEventFromYearMonth(1999, 12);
        }

        /**
         * Ensures that when the adapter throws an exception,
         * the service propagates it properly.
         */
        @Test
        void shouldPropagateExceptionWhenAdapterFails() {
            // Arrange
            when(eventsApiFactory.createAdapter()).thenReturn(eventsApiAdapter);
            when(eventsApiAdapter.getRandomEventFromYearMonth(2020, 3))
                    .thenThrow(new IllegalStateException("API unreachable"));

            // Act & Assert
            IllegalStateException ex = assertThrows(
                    IllegalStateException.class,
                    () -> eventsApiService.getRandomEventFromYearMonth(2020, 3)
            );

            assertEquals("API unreachable", ex.getMessage());
            verify(eventsApiFactory).createAdapter();
            verify(eventsApiAdapter).getRandomEventFromYearMonth(2020, 3);
        }

        /**
         * Ensures that when the factory returns null,
         * the service throws an appropriate exception.
         */
        @Test
        void shouldThrowWhenNoAdapterIsAvailable() {
            // Arrange
            when(eventsApiFactory.createAdapter()).thenReturn(null);

            // Act & Assert
            assertThrows(NullPointerException.class,
                    () -> eventsApiService.getRandomEventFromYearMonth(2000, 1));

            verify(eventsApiFactory).createAdapter();
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {

        /**
         * Ensures that the service calls the factory only once per method invocation.
         */
        @Test
        void shouldInvokeFactoryOncePerCall() {
            // Arrange
            when(eventsApiFactory.createAdapter()).thenReturn(eventsApiAdapter);
            when(eventsApiAdapter.getRandomEventFromYearMonth(1980, 7))
                    .thenReturn("Olympics open in Moscow");

            // Act
            eventsApiService.getRandomEventFromYearMonth(1980, 7);

            // Assert
            verify(eventsApiFactory, times(1)).createAdapter();
        }

        /**
         * Ensures that the service correctly forwards parameters to the adapter.
         */
        @Test
        void shouldForwardParametersCorrectly() {
            // Arrange
            when(eventsApiFactory.createAdapter()).thenReturn(eventsApiAdapter);
            when(eventsApiAdapter.getRandomEventFromYearMonth(anyInt(), anyInt()))
                    .thenReturn("Event description");

            // Act
            eventsApiService.getRandomEventFromYearMonth(1969, 7);

            // Assert
            verify(eventsApiAdapter).getRandomEventFromYearMonth(1969, 7);
        }
    }

}