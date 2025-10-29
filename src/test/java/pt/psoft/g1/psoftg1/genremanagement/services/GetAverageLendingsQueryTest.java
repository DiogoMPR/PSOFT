package pt.psoft.g1.psoftg1.genremanagement.services;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link GetAverageLendingsQuery} class.
 *
 * <p>These tests follow an opaque-box (black-box) testing approach,
 * verifying the public behavior of the class without inspecting internal implementation details.</p>
 */
class GetAverageLendingsQueryTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Tests that the all-arguments constructor correctly assigns the fields.
         */
        @Test
        void shouldCreateObjectWithValidConstructorArguments() {
            GetAverageLendingsQuery query = new GetAverageLendingsQuery(2024, 6);

            assertEquals(2024, query.getYear(), "Year should match the provided value");
            assertEquals(6, query.getMonth(), "Month should match the provided value");
        }

        /**
         * Tests that the no-argument constructor initializes fields to default values (zero).
         */
        @Test
        void shouldInitializeFieldsToDefaultValuesWithNoArgsConstructor() {
            GetAverageLendingsQuery query = new GetAverageLendingsQuery();

            assertEquals(0, query.getYear(), "Default year should be 0");
            assertEquals(0, query.getMonth(), "Default month should be 0");
        }

        /**
         * Tests that setters correctly update the year and month fields.
         */
        @Test
        void shouldUpdateFieldsUsingSetters() {
            GetAverageLendingsQuery query = new GetAverageLendingsQuery();
            query.setYear(2025);
            query.setMonth(12);

            assertEquals(2025, query.getYear(), "Year should be updated to 2025");
            assertEquals(12, query.getMonth(), "Month should be updated to 12");
        }

        /**
         * Tests that {@code toString()} returns a non-null representation containing both fields.
         */
        @Test
        void shouldReturnNonNullToStringRepresentation() {
            GetAverageLendingsQuery query = new GetAverageLendingsQuery(2023, 5);

            String result = query.toString();

            assertNotNull(result, "toString() should not return null");
            assertTrue(result.contains("year=2023"), "toString() should include the year field");
            assertTrue(result.contains("month=5"), "toString() should include the month field");
        }

        /**
         * Tests that the equals() and hashCode() methods work correctly for equal objects.
         */
        @Test
        void shouldConsiderObjectsEqualWhenFieldsMatch() {
            GetAverageLendingsQuery q1 = new GetAverageLendingsQuery(2022, 4);
            GetAverageLendingsQuery q2 = new GetAverageLendingsQuery(2022, 4);

            assertEquals(q1, q2, "Objects with same values should be equal");
            assertEquals(q1.hashCode(), q2.hashCode(), "Equal objects should have the same hash code");
        }

        /**
         * Tests that the equals() method differentiates objects with different field values.
         */
        @Test
        void shouldNotConsiderObjectsEqualWhenFieldsDiffer() {
            GetAverageLendingsQuery q1 = new GetAverageLendingsQuery(2022, 4);
            GetAverageLendingsQuery q2 = new GetAverageLendingsQuery(2023, 5);

            assertNotEquals(q1, q2, "Objects with different values should not be equal");
        }
    }
}