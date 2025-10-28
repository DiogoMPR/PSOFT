package pt.psoft.g1.psoftg1.genremanagement.api;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link GenreLendingsAvgPerMonthView}.
 *
 * <p>These tests focus on the external (opaque-box) behavior of the class,
 * verifying that its constructor, getters, and setters work as expected,
 * without any assumptions about its internal implementation.</p>
 */
class GenreLendingsAvgPerMonthViewTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Tests that the constructor correctly assigns all fields.
         */
        @Test
        void shouldCorrectlyAssignFieldsThroughConstructor() {
            // Arrange
            Integer expectedYear = 2024;
            Integer expectedMonth = 10;
            List<GenreLendingsView> expectedList = List.of(new GenreLendingsView());

            // Act
            GenreLendingsAvgPerMonthView view =
                    new GenreLendingsAvgPerMonthView(expectedYear, expectedMonth, expectedList);

            // Assert
            assertEquals(expectedYear, view.getYear(), "Year should match the constructor argument");
            assertEquals(expectedMonth, view.getMonth(), "Month should match the constructor argument");
            assertEquals(expectedList, view.getDurationAverages(), "Duration averages list should match the constructor argument");
        }

        /**
         * Tests that the class supports proper value changes using setters.
         */
        @Test
        void shouldAllowSettingNewValues() {
            // Arrange
            GenreLendingsAvgPerMonthView view =
                    new GenreLendingsAvgPerMonthView(2023, 5, List.of(new GenreLendingsView()));

            Integer newYear = 2025;
            Integer newMonth = 12;
            List<GenreLendingsView> newList = List.of(new GenreLendingsView(), new GenreLendingsView());

            // Act
            view.setYear(newYear);
            view.setMonth(newMonth);
            view.setDurationAverages(newList);

            // Assert
            assertEquals(newYear, view.getYear(), "Updated year should match the new value");
            assertEquals(newMonth, view.getMonth(), "Updated month should match the new value");
            assertEquals(newList, view.getDurationAverages(), "Updated list should match the new value");
        }

        /**
         * Tests that two objects with the same data are considered equal.
         */
        @Test
        void shouldConsiderObjectsEqualWhenDataIsSame() {
            // Arrange
            List<GenreLendingsView> list = List.of(new GenreLendingsView());
            GenreLendingsAvgPerMonthView view1 = new GenreLendingsAvgPerMonthView(2024, 7, list);
            GenreLendingsAvgPerMonthView view2 = new GenreLendingsAvgPerMonthView(2024, 7, list);

            // Act & Assert
            assertEquals(view1, view2, "Two views with the same data should be equal");
            assertEquals(view1.hashCode(), view2.hashCode(), "Equal objects should have equal hash codes");
        }

        /**
         * Tests that toString() produces a non-null and informative string.
         */
        @Test
        void shouldGenerateNonNullToString() {
            // Arrange
            GenreLendingsAvgPerMonthView view =
                    new GenreLendingsAvgPerMonthView(2024, 8, List.of(new GenreLendingsView()));

            // Act
            String result = view.toString();

            // Assert
            assertNotNull(result, "toString() should not return null");
            assertTrue(result.contains("2024"), "toString() should contain the year value");
            assertTrue(result.contains("8"), "toString() should contain the month value");
        }
    }
}