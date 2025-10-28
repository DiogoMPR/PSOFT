package pt.psoft.g1.psoftg1.genremanagement.services;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;

import static org.junit.jupiter.api.Assertions.*;

class GenreLendingsDTOTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Ensures that the constructor with (String, Double) formats the value correctly
         * with one decimal place.
         */
        @Test
        void testConstructor_StringAndDouble_ShouldFormatValueToOneDecimal() {
            GenreLendingsDTO dto = new GenreLendingsDTO("Action", 12.345);
            assertEquals("Action", dto.getGenre());
            assertEquals(12.3, dto.getValue());
        }

        /**
         * Ensures that when a null Double is passed, the value defaults to 0.
         */
        @Test
        void testConstructor_StringAndDouble_NullValue_ShouldDefaultToZero() {
            GenreLendingsDTO dto = new GenreLendingsDTO("Drama", (Double) null);
            assertEquals("Drama", dto.getGenre());
            assertEquals(0, dto.getValue());
        }

        /**
         * Ensures that the constructor with (String, Long) assigns the value directly without formatting.
         */
        @Test
        void testConstructor_StringAndLong_ShouldAssignValueDirectly() {
            GenreLendingsDTO dto = new GenreLendingsDTO("Horror", 10L);
            assertEquals("Horror", dto.getGenre());
            assertEquals(10L, dto.getValue());
        }

        /**
         * Ensures that the constructor with (Genre, Double) uses the genre’s string representation
         * and formats the value to one decimal.
         */
        @Test
        void testConstructor_GenreAndDouble_ShouldFormatValueAndUseGenreToString() {
            Genre genre = new Genre("Comedy");
            GenreLendingsDTO dto = new GenreLendingsDTO(genre, 9.876);
            assertEquals("Comedy", dto.getGenre());
            assertEquals(9.9, dto.getValue());
        }

        /**
         * Ensures that the constructor with (Genre, Long) uses the genre’s string representation
         * and assigns the value directly.
         */
        @Test
        void testConstructor_GenreAndLong_ShouldAssignValueDirectly() {
            Genre genre = new Genre("Sci-Fi");
            GenreLendingsDTO dto = new GenreLendingsDTO(genre, 5L);
            assertEquals("Sci-Fi", dto.getGenre());
            assertEquals(5L, dto.getValue());
        }

        /**
         * Ensures that equals() and hashCode() are consistent for objects with the same values.
         */
        @Test
        void testEqualsAndHashCode_ShouldBeConsistent() {
            GenreLendingsDTO dto1 = new GenreLendingsDTO("Fantasy", 8.0);
            GenreLendingsDTO dto2 = new GenreLendingsDTO("Fantasy", 8.0);
            assertEquals(dto1, dto2);
            assertEquals(dto1.hashCode(), dto2.hashCode());
        }

        /**
         * Ensures that toString() contains both genre and value fields.
         */
        @Test
        void testToString_ShouldContainGenreAndValue() {
            GenreLendingsDTO dto = new GenreLendingsDTO("Thriller", 7.2);
            String result = dto.toString();
            assertTrue(result.contains("Thriller"));
            assertTrue(result.contains("7.2"));
        }
    }
}