package pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GenreSQLDataModelTest {

    @Nested
    class OpaqueBoxTests {

        @Test
        void testConstructorAndGetters() {
            String genre = "Fiction";
            GenreSQLDataModel model = new GenreSQLDataModel(genre);
            assertEquals(genre, model.getGenre());
            assertNull(model.getPk());

            GenreSQLDataModel model2 = new GenreSQLDataModel("pk1", "Non-Fiction");
            assertEquals("pk1", model2.getPk());
            assertEquals("Non-Fiction", model2.getGenre());
        }

        @Test
        void testSetGenreWithValidValue() {
            GenreSQLDataModel model = new GenreSQLDataModel("History");
            model.setGenre("Biography");
            assertEquals("Biography", model.getGenre());
        }

        @Test
        void testSetGenreThrowsExceptionWhenNull() {
            GenreSQLDataModel model = new GenreSQLDataModel("Drama");
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> model.setGenre(null));
            assertEquals("Genre cannot be null", ex.getMessage());
        }

        @Test
        void testSetGenreThrowsExceptionWhenBlank() {
            GenreSQLDataModel model = new GenreSQLDataModel("Poetry");
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> model.setGenre("   "));
            assertEquals("Genre cannot be blank", ex.getMessage());
        }

        @Test
        void testSetGenreThrowsExceptionWhenTooLong() {
            GenreSQLDataModel model = new GenreSQLDataModel("Short");
            String longGenre = "A".repeat(101);
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> model.setGenre(longGenre));
            assertEquals("Genre has a maximum of 100 characters", ex.getMessage());
        }

        @Test
        void testToStringReturnsGenre() {
            GenreSQLDataModel model = new GenreSQLDataModel("Adventure");
            assertEquals("Adventure", model.toString());
        }

        @Test
        void testProtectedDefaultConstructor() {
            GenreSQLDataModel model = new GenreSQLDataModel();
            assertNull(model.getGenre());
            assertNull(model.getPk());
        }
    }
}