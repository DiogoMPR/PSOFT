package pt.psoft.g1.psoftg1.genremanagement.services;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link GenreLendingsPerMonthDTO} class.
 *
 * <p>These tests follow an opaque-box (black-box) testing approach,
 * focusing on verifying the external behavior of the class rather than its internal implementation.</p>
 */
class GenreLendingsPerMonthDTOTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Tests that the constructor correctly assigns values to all fields.
         */
        @Test
        void shouldCreateValidGenreLendingsPerMonthDTO() {
            GenreLendingsDTO lending1 = new GenreLendingsDTO("Action", 10L);
            GenreLendingsDTO lending2 = new GenreLendingsDTO("Comedy", 5L);
            List<GenreLendingsDTO> lendings = List.of(lending1, lending2);

            GenreLendingsPerMonthDTO dto = new GenreLendingsPerMonthDTO(2024, 5, lendings);

            assertEquals(2024, dto.getYear(), "Year should match the provided value");
            assertEquals(5, dto.getMonth(), "Month should match the provided value");
            assertEquals(lendings, dto.getValues(), "Lendings list should match the provided list");
        }

        /**
         * Tests that the DTO correctly stores and retrieves an empty list.
         */
        @Test
        void shouldHandleEmptyLendingsList() {
            GenreLendingsPerMonthDTO dto = new GenreLendingsPerMonthDTO(2024, 7, List.of());

            assertEquals(2024, dto.getYear(), "Year should be correctly set");
            assertEquals(7, dto.getMonth(), "Month should be correctly set");
            assertTrue(dto.getValues().isEmpty(), "Lendings list should be empty");
        }

        /**
         * Tests the behavior of the setters and getters for all fields.
         */
        @Test
        void shouldAllowModificationOfFields() {
            GenreLendingsDTO lending = new GenreLendingsDTO("Drama", 8L);
            GenreLendingsPerMonthDTO dto = new GenreLendingsPerMonthDTO(2023, 10, List.of(lending));

            dto.setYear(2025);
            dto.setMonth(11);
            dto.setValues(List.of(new GenreLendingsDTO("Horror", 12L)));

            assertEquals(2025, dto.getYear(), "Year should be updated");
            assertEquals(11, dto.getMonth(), "Month should be updated");
            assertEquals("Horror", dto.getValues().get(0).getGenre(), "Values list should be updated");
        }

        /**
         * Tests that the {@code toString()} method produces a non-null string representation.
         */
        @Test
        void shouldReturnNonNullToString() {
            GenreLendingsDTO lending = new GenreLendingsDTO("Sci-Fi", 15L);
            GenreLendingsPerMonthDTO dto = new GenreLendingsPerMonthDTO(2022, 3, List.of(lending));

            String result = dto.toString();

            assertNotNull(result, "toString() should not return null");
            assertTrue(result.contains("year=2022"), "toString() should contain the year");
            assertTrue(result.contains("month=3"), "toString() should contain the month");
        }
    }
}