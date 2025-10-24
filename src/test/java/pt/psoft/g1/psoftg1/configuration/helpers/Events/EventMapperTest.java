package pt.psoft.g1.psoftg1.configuration.helpers.Events;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.external.service.events.HistoricalEventsResponse;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link EventsMapper}.
 * <p>
 * These tests validate the correct conversion logic between
 * {@link HistoricalEventsResponse} (external API response)
 * and {@link EventDTO} (internal representation).
 * </p>
 * <p>
 * The test class follows the Arrange–Act–Assert (AAA) pattern
 * and separates opaque-box (black-box) and transparent-box (white-box) testing.
 * </p>
 */
class EventMapperTest {

    private final EventsMapper mapper = new EventsMapper();

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Verifies that passing a valid {@link HistoricalEventsResponse}
         * returns a correctly populated {@link EventDTO}.
         */
        @Test
        void givenValidResponse_whenMapped_thenFieldsAreMappedCorrectly() {
            // Arrange
            HistoricalEventsResponse response =
                    new HistoricalEventsResponse("2024", "05", "22", "System deployed successfully");
            response.setYear("2024");
            response.setMonth("05");
            response.setDay("22");
            response.setEvent("System deployed successfully");

            // Act
            EventDTO dto = mapper.toDTO(response);

            // Assert
            assertAll(
                    () -> assertNotNull(dto, "The mapped DTO should not be null"),
                    () -> assertEquals("2024", dto.getYear()),
                    () -> assertEquals("05", dto.getMonth()),
                    () -> assertEquals("22", dto.getDay()),
                    () -> assertEquals("System deployed successfully", dto.getDescription())
            );
        }

        /**
         * Ensures that if a null response is provided, the mapper returns null instead of throwing an exception.
         */
        @Test
        void givenNullResponse_whenMapped_thenReturnNull() {
            // Arrange
            HistoricalEventsResponse response = null;

            // Act
            EventDTO dto = mapper.toDTO(response);

            // Assert
            assertNull(dto, "Expected null DTO when input response is null");
        }

        /**
         * Ensures that if the response contains null fields, the mapped DTO reflects the same null values.
         */
        @Test
        void givenResponseWithNullFields_whenMapped_thenDTOHasNullFields() {
            // Arrange
            HistoricalEventsResponse response =
                    new HistoricalEventsResponse(null, null, null, null);
            response.setYear(null);
            response.setMonth(null);
            response.setDay(null);
            response.setEvent(null);

            // Act
            EventDTO dto = mapper.toDTO(response);

            // Assert
            assertAll(
                    () -> assertNotNull(dto, "DTO should not be null even if input fields are null"),
                    () -> assertNull(dto.getYear(), "Year should be null"),
                    () -> assertNull(dto.getMonth(), "Month should be null"),
                    () -> assertNull(dto.getDay(), "Day should be null"),
                    () -> assertNull(dto.getDescription(), "Description should be null")
            );
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {

        /**
         * Confirms that a new instance of {@link EventDTO} is created for each mapping call,
         * ensuring no shared references or internal state retention.
         */
        @Test
        void whenMappingMultipleResponses_thenEachCallCreatesIndependentDTO() {
            // Arrange
            HistoricalEventsResponse response1 =
                    new HistoricalEventsResponse("2022", "03", "01", "First event");
            response1.setYear("2022");
            response1.setMonth("03");
            response1.setDay("01");
            response1.setEvent("First event");

            HistoricalEventsResponse response2 =
                    new HistoricalEventsResponse("2023", "07", "15", "Second event");
            response2.setYear("2023");
            response2.setMonth("07");
            response2.setDay("15");
            response2.setEvent("Second event");

            // Act
            EventDTO dto1 = mapper.toDTO(response1);
            EventDTO dto2 = mapper.toDTO(response2);

            // Assert
            assertAll(
                    () -> assertNotSame(dto1, dto2, "Each mapping should create a new independent DTO instance"),
                    () -> assertEquals("2022", dto1.getYear()),
                    () -> assertEquals("2023", dto2.getYear())
            );
        }

        /**
         * Ensures that the mapper method does not mutate the input object,
         * preserving immutability principles.
         */
        @Test
        void whenMapping_thenOriginalResponseShouldRemainUnchanged() {
            // Arrange
            HistoricalEventsResponse response =
                    new HistoricalEventsResponse("2021", "12", "31", "End of year event");
            response.setYear("2021");
            response.setMonth("12");
            response.setDay("31");
            response.setEvent("End of year event");
            String originalYear = response.getYear();
            String originalMonth = response.getMonth();
            String originalDay = response.getDay();
            String originalEvent = response.getEvent();

            // Act
            mapper.toDTO(response);

            // Assert
            assertAll(
                    () -> assertEquals(originalYear, response.getYear(), "Year should remain unchanged"),
                    () -> assertEquals(originalMonth, response.getMonth(), "Month should remain unchanged"),
                    () -> assertEquals(originalDay, response.getDay(), "Day should remain unchanged"),
                    () -> assertEquals(originalEvent, response.getEvent(), "Event should remain unchanged")
            );
        }
    }

}