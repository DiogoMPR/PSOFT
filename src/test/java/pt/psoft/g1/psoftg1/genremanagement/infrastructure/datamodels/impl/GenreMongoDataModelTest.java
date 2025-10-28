package pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link GenreMongoDataModel}.
 *
 * <p>These are opaque-box tests that verify the public behavior of the class
 * without inspecting internal implementation details.</p>
 */
class GenreMongoDataModelTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Verifies that a GenreMongoDataModel instance is correctly initialized
         * with a genre name provided via the constructor.
         */

        @Test
        void shouldInitializeGenreWithConstructor() {
            GenreMongoDataModel model = new GenreMongoDataModel("Fantasy");

            assertEquals("Fantasy", model.getGenre(), "Genre should match the constructor parameter");
            assertNull(model.getPk(), "ID should be null by default");
        }

        /**
         * Verifies that the genre field can be updated using the setter method.
         */
        @Test
        void shouldAllowSettingGenre() {
            GenreMongoDataModel model = new GenreMongoDataModel("Action");
            model.setGenre("Thriller");

            assertEquals("Thriller", model.getGenre(), "Genre should update after using setter");
        }

        /**
         * Verifies that the primary key (ID) can be set and retrieved.
         */
        @Test
        void shouldSetAndRetrievePkCorrectly() {
            GenreMongoDataModel model = new GenreMongoDataModel("Drama");
            model.setPk("abc123");

            assertEquals("abc123", model.getPk(), "Primary key should match the value set");
        }

        /**
         * Verifies that the default constructor initializes fields to null.
         */
        @Test
        void shouldInitializeFieldsToNullWithDefaultConstructor() {
            GenreMongoDataModel model = new GenreMongoDataModel();

            assertNull(model.getGenre(), "Genre should be null by default");
            assertNull(model.getPk(), "Primary key should be null by default");
        }

        /**
         * Verifies that a GenreMongoDataModel allows a genre with maximum valid length (100 characters).
         */
        @Test
        void shouldAcceptGenreWithMaximumAllowedLength() {
            String longGenre = "A".repeat(100);
            GenreMongoDataModel model = new GenreMongoDataModel(longGenre);

            assertEquals(longGenre, model.getGenre(), "Genre should accept maximum length of 100 characters");
        }

        /**
         * Verifies that modifying local variables referencing genre does not affect the internal state of the object.
         */
        @Test
        void shouldMaintainImmutabilityForGenreReference() {
            GenreMongoDataModel model = new GenreMongoDataModel("Horror");
            String genreRef = model.getGenre();
            genreRef = "Modified";

            assertEquals("Horror", model.getGenre(), "Changing local variable should not affect internal state");
        }
    }
}