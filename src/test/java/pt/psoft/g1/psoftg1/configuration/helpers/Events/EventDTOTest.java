package pt.psoft.g1.psoftg1.configuration.helpers.Events;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link EventDTO} class.
 * <p>
 * These tests validate the correct behavior of constructors,
 * getters, and setters, following the Arrange–Act–Assert (AAA) pattern.
 * </p>
 */
class EventDTOTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Verifies that the no-argument constructor initializes all fields as null.
         */
        @Test
        void givenNoArgsConstructor_whenCreated_thenAllFieldsShouldBeNull() {
            // Arrange & Act
            EventDTO event = new EventDTO();

            // Assert
            assertAll(
                    () -> assertNull(event.getYear(), "Year should be null by default"),
                    () -> assertNull(event.getMonth(), "Month should be null by default"),
                    () -> assertNull(event.getDay(), "Day should be null by default"),
                    () -> assertNull(event.getDescription(), "Description should be null by default")
            );
        }

        /**
         * Verifies that the all-arguments constructor correctly assigns values to fields.
         */
        @Test
        void givenAllArgsConstructor_whenCreated_thenFieldsShouldBeInitializedCorrectly() {
            // Arrange
            String expectedYear = "2024";
            String expectedMonth = "10";
            String expectedDay = "15";
            String expectedDescription = "System deployment";

            // Act
            EventDTO event = new EventDTO(expectedYear, expectedMonth, expectedDay, expectedDescription);

            // Assert
            assertAll(
                    () -> assertEquals(expectedYear, event.getYear()),
                    () -> assertEquals(expectedMonth, event.getMonth()),
                    () -> assertEquals(expectedDay, event.getDay()),
                    () -> assertEquals(expectedDescription, event.getDescription())
            );
        }

        /**
         * Verifies that getters and setters behave as expected.
         */
        @Test
        void givenSetterMethods_whenValuesSet_thenGetterShouldReturnUpdatedValues() {
            // Arrange
            EventDTO event = new EventDTO();

            // Act
            event.setYear("2025");
            event.setMonth("05");
            event.setDay("22");
            event.setDescription("System maintenance");

            // Assert
            assertAll(
                    () -> assertEquals("2025", event.getYear()),
                    () -> assertEquals("05", event.getMonth()),
                    () -> assertEquals("22", event.getDay()),
                    () -> assertEquals("System maintenance", event.getDescription())
            );
        }

        /**
         * Ensures multiple instances of EventDTO are independent.
         */
        @Test
        void givenTwoDifferentInstances_whenValuesAreDifferent_thenDoNotAffectEachOther() {
            // Arrange
            EventDTO event1 = new EventDTO("2024", "03", "01", "First event");
            EventDTO event2 = new EventDTO("2025", "04", "02", "Second event");

            // Act & Assert
            assertAll(
                    () -> assertNotEquals(event1.getYear(), event2.getYear()),
                    () -> assertNotEquals(event1.getMonth(), event2.getMonth()),
                    () -> assertNotEquals(event1.getDescription(), event2.getDescription())
            );
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {

        /**
         * Confirms that internal state changes correctly reflect updates through setters.
         */
        @Test
        void whenInternalStateIsModified_thenReflectedInPublicInterface() {
            // Arrange
            EventDTO event = new EventDTO("2023", "01", "10", "Initial event");

            // Act
            event.setDescription("Updated description");

            // Assert (Direct inspection of state via public methods)
            assertEquals("Updated description", event.getDescription());
        }

        /**
         * Validates that reassigning values overwrites previous state.
         */
        @Test
        void whenValuesAreReassigned_thenPreviousStateIsOverwritten() {
            // Arrange
            EventDTO event = new EventDTO("2022", "02", "12", "Old description");

            // Act
            event.setYear("2030");
            event.setMonth("12");
            event.setDay("25");
            event.setDescription("New description");

            // Assert
            assertAll(
                    () -> assertEquals("2030", event.getYear()),
                    () -> assertEquals("12", event.getMonth()),
                    () -> assertEquals("25", event.getDay()),
                    () -> assertEquals("New description", event.getDescription())
            );
        }
    }

}