package pt.psoft.g1.psoftg1.configuration.integration.events;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.configuration.helpers.Events.EventDTO;
import pt.psoft.g1.psoftg1.configuration.helpers.Events.EventsMapper;
import pt.psoft.g1.psoftg1.external.service.events.HistoricalEventsResponse;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for {@link EventsMapper} and {@link EventDTO}.
 *
 * <p>These tests validate the correct conversion from external API
 * response objects ({@link HistoricalEventsResponse}) to internal
 * data transfer objects ({@link EventDTO}).</p>
 *
 * <p>They are organized into two groups:
 * <ul>
 *   <li><b>OpaqueBoxIntegrationTests</b> – focus on external behavior.</li>
 *   <li><b>TransparentBoxIntegrationTests</b> – verify internal consistency and mappings.</li>
 * </ul>
 * </p>
 */
public class EventMapperIntegrationTest {

    // SUT: EventMapper + EventDTO

    private EventsMapper eventMapper;

    @BeforeEach
    void setUp() {
        eventMapper = new EventsMapper();
    }

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxIntegrationTests {

        /**
         * Ensures the mapper successfully converts a valid response to DTO.
         */
        @Test
        void shouldConvertValidResponseToDTO() {
            // Arrange
            HistoricalEventsResponse response =
                    new HistoricalEventsResponse("1990", "05", "12", "Nelson Mandela released from prison");
            response.setYear("1990");
            response.setMonth("5");
            response.setDay("12");
            response.setEvent("Nelson Mandela released from prison");

            // Act
            EventDTO dto = eventMapper.toDTO(response);

            // Assert
            assertNotNull(dto);
            assertEquals("1990", dto.getYear());
            assertEquals("5", dto.getMonth());
            assertEquals("12", dto.getDay());
            assertEquals("Nelson Mandela released from prison", dto.getDescription());
        }

        /**
         * Ensures that passing null response returns null DTO.
         */
        @Test
        void shouldReturnNullWhenResponseIsNull() {
            // Arrange & Act
            EventDTO dto = eventMapper.toDTO(null);

            // Assert
            assertNull(dto);
        }

        /**
         * Ensures that empty response fields produce a DTO with null or empty values.
         */
        @Test
        void shouldHandleEmptyFieldsGracefully() {
            // Arrange
            HistoricalEventsResponse response =
                    new HistoricalEventsResponse("", null, "", "");
            response.setYear("");
            response.setMonth(null);
            response.setDay("");
            response.setEvent("");

            // Act
            EventDTO dto = eventMapper.toDTO(response);

            // Assert
            assertNotNull(dto);
            assertEquals("", dto.getYear());
            assertNull(dto.getMonth());
            assertEquals("", dto.getDay());
            assertEquals("", dto.getDescription());
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxIntegrationTests {

        /**
         * Ensures the internal field mapping corresponds exactly between
         * {@link HistoricalEventsResponse} and {@link EventDTO}.
         */
        @Test
        void shouldMapAllFieldsExactly() {
            // Arrange
            HistoricalEventsResponse response =
                    new HistoricalEventsResponse("2001", "09", "11", "September 11 attacks");
            response.setYear("2001");
            response.setMonth("9");
            response.setDay("11");
            response.setEvent("September 11 attacks");

            // Act
            EventDTO dto = eventMapper.toDTO(response);

            // Assert
            // Transparent verification: direct field-level consistency
            assertAll("field mapping",
                    () -> assertEquals(response.getYear(), dto.getYear(), "Year should match"),
                    () -> assertEquals(response.getMonth(), dto.getMonth(), "Month should match"),
                    () -> assertEquals(response.getDay(), dto.getDay(), "Day should match"),
                    () -> assertEquals(response.getEvent(), dto.getDescription(), "Event should match description")
            );
        }

        /**
         * Ensures the mapper creates a new DTO instance instead of returning
         * a reference to the original response object.
         */
        @Test
        void shouldCreateNewDTOInstance() {
            // Arrange
            HistoricalEventsResponse response =
                    new HistoricalEventsResponse("1989", "11", "9", "Fall of the Berlin Wall");
            response.setYear("1989");
            response.setMonth("11");
            response.setDay("9");
            response.setEvent("Fall of the Berlin Wall");

            // Act
            EventDTO dto = eventMapper.toDTO(response);

            // Assert
            assertNotSame(response, dto, "DTO must not be the same instance as the source");
        }

        /**
         * Ensures that modifying the response after mapping does not affect the DTO.
         */
        @Test
        void shouldKeepDTOImmutableAfterMapping() {
            // Arrange
            HistoricalEventsResponse response =
                    new HistoricalEventsResponse("1969", "07", "20", "Apollo 11 Moon Landing");
            response.setYear("1969");
            response.setMonth("7");
            response.setDay("20");
            response.setEvent("Apollo 11 Moon Landing");

            // Act
            EventDTO dto = eventMapper.toDTO(response);

            // Mutate original
            response.setEvent("Modified event");

            // Assert
            assertEquals("Apollo 11 Moon Landing", dto.getDescription(),
                    "DTO should not change after original response mutation");
        }
    }
}
