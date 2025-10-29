package pt.psoft.g1.psoftg1.genremanagement.api;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link GenreLendingsCountPerMonthView}.
 *
 * <p>These tests verify the external (opaque-box) behavior of the
 * {@code GenreLendingsCountPerMonthView} class, ensuring that
 * its constructor, getters, setters, equality, and toString()
 * methods behave as expected.</p>
 */
class GenreLendingsCountPerMonthViewTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Tests that the constructor correctly initializes all fields.
         */
        @Test
        void shouldCorrectlyAssignFieldsThroughConstructor() {
            // Arrange
            Integer expectedYear = 2024;
            Integer expectedMonth = 9;
            List<GenreLendingsView> expectedList = List.of(new GenreLendingsView());

            // Act
            GenreLendingsCountPerMonthView view =
                    new GenreLendingsCountPerMonthView(expectedYear, expectedMonth, expectedList);

            // Assert
            assertEquals(expectedYear, view.getYear(), "Year should match the constructor argument");
            assertEquals(expectedMonth, view.getMonth(), "Month should match the constructor argument");
            assertEquals(expectedList, view.getLendingsCount(), "Lendings count list should match the constructor argument");
        }

        /**
         * Tests that setters correctly update field values.
         */
        @Test
        void shouldAllowUpdatingFieldValuesUsingSetters() {
            // Arrange
            GenreLendingsCountPerMonthView view =
                    new GenreLendingsCountPerMonthView(2023, 3, List.of(new GenreLendingsView()));

            Integer newYear = 2025;
            Integer newMonth = 11;
            List<GenreLendingsView> newList = List.of(new GenreLendingsView(), new GenreLendingsView());

            // Act
            view.setYear(newYear);
            view.setMonth(newMonth);
            view.setLendingsCount(newList);

            // Assert
            assertEquals(newYear, view.getYear(), "Updated year should match the new value");
            assertEquals(newMonth, view.getMonth(), "Updated month should match the new value");
            assertEquals(newList, view.getLendingsCount(), "Updated list should match the new value");
        }

        /**
         * Tests equality and hash code for objects with identical data.
         */
        @Test
        void shouldConsiderObjectsEqualWhenDataIsSame() {
            // Arrange
            List<GenreLendingsView> list = List.of(new GenreLendingsView());
            GenreLendingsCountPerMonthView view1 = new GenreLendingsCountPerMonthView(2024, 5, list);
            GenreLendingsCountPerMonthView view2 = new GenreLendingsCountPerMonthView(2024, 5, list);

            // Act & Assert
            assertEquals(view1, view2, "Two objects with the same data should be equal");
            assertEquals(view1.hashCode(), view2.hashCode(), "Equal objects should have identical hash codes");
        }

        /**
         * Tests that toString() produces a non-null and descriptive string.
         */
        @Test
        void shouldGenerateValidToStringOutput() {
            // Arrange
            GenreLendingsCountPerMonthView view =
                    new GenreLendingsCountPerMonthView(2024, 10, List.of(new GenreLendingsView()));

            // Act
            String result = view.toString();

            // Assert
            assertNotNull(result, "toString() should not return null");
            assertTrue(result.contains("2024"), "toString() should include the year value");
            assertTrue(result.contains("10"), "toString() should include the month value");
        }
    }
}