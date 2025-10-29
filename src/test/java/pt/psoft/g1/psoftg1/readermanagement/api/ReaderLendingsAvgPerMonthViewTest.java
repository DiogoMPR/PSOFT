package pt.psoft.g1.psoftg1.readermanagement.api;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link ReaderLendingsAvgPerMonthView}.
 * <p>
 * These opaque-box tests focus exclusively on the public behavior of the class,
 * ensuring that the constructor, getters, setters, equality, hashCode, and
 * toString methods work as expected, without depending on internal implementation details.
 * </p>
 */
class ReaderLendingsAvgPerMonthViewTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Ensures that all-arguments constructor correctly initializes all fields.
         */
        @Test
        void shouldInitializeAllFieldsUsingConstructor() {
            ReaderAverageView avg1 = new ReaderAverageView();
            ReaderAverageView avg2 = new ReaderAverageView();

            ReaderLendingsAvgPerMonthView view = new ReaderLendingsAvgPerMonthView(
                    2025, 10, List.of(avg1, avg2)
            );

            assertEquals(2025, view.getYear(), "Expected year to be initialized correctly");
            assertEquals(10, view.getMonth(), "Expected month to be initialized correctly");
            assertEquals(List.of(avg1, avg2), view.getDurationAverages(),
                    "Expected durationAverages list to be initialized correctly");
        }

        /**
         * Ensures that the getter and setter for 'year' work correctly.
         */
        @Test
        void shouldSetAndGetYearCorrectly() {
            ReaderLendingsAvgPerMonthView view = new ReaderLendingsAvgPerMonthView(2024, 5, null);
            view.setYear(2030);
            assertEquals(2030, view.getYear(), "Expected year getter to return updated value");
        }

        /**
         * Ensures that the getter and setter for 'month' work correctly.
         */
        @Test
        void shouldSetAndGetMonthCorrectly() {
            ReaderLendingsAvgPerMonthView view = new ReaderLendingsAvgPerMonthView(2024, 5, null);
            view.setMonth(8);
            assertEquals(8, view.getMonth(), "Expected month getter to return updated value");
        }

        /**
         * Ensures that the getter and setter for 'durationAverages' work correctly.
         */
        @Test
        void shouldSetAndGetDurationAveragesCorrectly() {
            ReaderLendingsAvgPerMonthView view = new ReaderLendingsAvgPerMonthView(2024, 5, null);
            ReaderAverageView avg = new ReaderAverageView();
            view.setDurationAverages(List.of(avg));

            assertEquals(1, view.getDurationAverages().size(),
                    "Expected list to contain one element after setting");
            assertEquals(avg, view.getDurationAverages().get(0),
                    "Expected same ReaderAverageView instance in list");
        }

        /**
         * Ensures that equals() and hashCode() behave correctly for equal objects.
         */
        @Test
        void shouldBeEqualWhenFieldsMatch() {
            ReaderAverageView avg = new ReaderAverageView();

            ReaderLendingsAvgPerMonthView view1 = new ReaderLendingsAvgPerMonthView(2025, 10, List.of(avg));
            ReaderLendingsAvgPerMonthView view2 = new ReaderLendingsAvgPerMonthView(2025, 10, List.of(avg));

            assertEquals(view1, view2, "Expected objects with same field values to be equal");
            assertEquals(view1.hashCode(), view2.hashCode(),
                    "Expected equal objects to have same hash code");
        }

        /**
         * Ensures that equals() distinguishes objects with different fields.
         */
        @Test
        void shouldNotBeEqualWhenFieldsDiffer() {
            ReaderAverageView avg = new ReaderAverageView();

            ReaderLendingsAvgPerMonthView view1 = new ReaderLendingsAvgPerMonthView(2025, 10, List.of(avg));
            ReaderLendingsAvgPerMonthView view2 = new ReaderLendingsAvgPerMonthView(2024, 9, List.of());

            assertNotEquals(view1, view2, "Expected objects with different fields to be unequal");
        }

        /**
         * Ensures that toString() includes field names for readability.
         */
        @Test
        void shouldContainFieldNamesInToString() {
            ReaderLendingsAvgPerMonthView view = new ReaderLendingsAvgPerMonthView(2025, 10, List.of());
            String result = view.toString();

            assertTrue(result.contains("year"), "Expected toString() to include 'year'");
            assertTrue(result.contains("month"), "Expected toString() to include 'month'");
            assertTrue(result.contains("durationAverages"),
                    "Expected toString() to include 'durationAverages'");
        }

        /**
         * Ensures the object handles null durationAverages gracefully without throwing errors.
         */
        @Test
        void shouldHandleNullDurationAveragesGracefully() {
            ReaderLendingsAvgPerMonthView view = new ReaderLendingsAvgPerMonthView(2025, 10, null);

            assertDoesNotThrow(() -> view.toString(), "Expected toString() to handle nulls safely");
            assertNull(view.getDurationAverages(), "Expected null list to remain null");
        }
    }
}