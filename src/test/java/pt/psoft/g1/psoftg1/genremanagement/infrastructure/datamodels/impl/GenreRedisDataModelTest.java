package pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GenreRedisDataModelTest {

    @Nested
    class OpaqueBoxTests {

        @Test
        void testConstructorAndGetters() {
            GenreRedisDataModel model = new GenreRedisDataModel("pk2", "Fantasy");
            assertEquals("pk2", model.getPk());
            assertEquals("Fantasy", model.getGenre());
            assertEquals("pk2", model.getId());
        }

        @Test
        void testSetGenreWithValidValue() {
            GenreRedisDataModel model = new GenreRedisDataModel();
            model.setGenre("Horror");
            assertEquals("Horror", model.getGenre());
        }

        @Test
        void testSetGenreThrowsExceptionWhenNull() {
            GenreRedisDataModel model = new GenreRedisDataModel();
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> model.setGenre(null));
            assertEquals("Genre cannot be null", ex.getMessage());
        }

        @Test
        void testSetGenreThrowsExceptionWhenBlank() {
            GenreRedisDataModel model = new GenreRedisDataModel();
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> model.setGenre("   "));
            assertEquals("Genre cannot be blank", ex.getMessage());
        }

        @Test
        void testSetGenreThrowsExceptionWhenTooLong() {
            GenreRedisDataModel model = new GenreRedisDataModel();
            String longGenre = "B".repeat(101);
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> model.setGenre(longGenre));
            assertEquals("Genre has a maximum of 100 characters", ex.getMessage());
        }

        @Test
        void testToStringReturnsGenre() {
            GenreRedisDataModel model = new GenreRedisDataModel("pk3", "Science");
            assertEquals("Science", model.toString());
        }

        @Test
        void testDefaultConstructor() {
            GenreRedisDataModel model = new GenreRedisDataModel();
            assertNull(model.getGenre());
            assertNull(model.getPk());
            assertNull(model.getId());
        }
    }
}
