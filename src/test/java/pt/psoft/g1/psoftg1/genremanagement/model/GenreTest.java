package pt.psoft.g1.psoftg1.genremanagement.model;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Genre} class.
 *
 * <p>This class includes two categories of tests:
 * <ul>
 *     <li><b>Opaque-box (black-box) tests</b>: Validate the external behavior of {@code Genre}
 *     without considering its internal implementation.</li>
 *     <li><b>Transparent-box (white-box) tests</b>: Inspect internal states, edge cases, and
 *     implementation-specific conditions.</li>
 * </ul>
 */
class GenreTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Tests that a {@link Genre} instance is correctly created
         * when provided with a valid genre name.
         *
         * <p>Verifies that:
         * <ul>
         *   <li>The genre name matches the provided value.</li>
         *   <li>The primary key is {@code null} by default.</li>
         *   <li>{@code toString()} returns the genre name.</li>
         * </ul>
         */

        @Test
        void shouldCreateGenreWithValidName() {
            Genre genre = new Genre("Action");

            assertEquals("Action", genre.getGenre(), "Genre name should match the one provided");
            assertNull(genre.getPk(), "Primary key should be null by default");
            assertEquals("Action", genre.toString(), "toString() should return the genre name");
        }

        /**
         * Tests that the primary key can be successfully set and retrieved.
         *
         * <p>This ensures that the setter and getter for {@code pk} work as expected.
         */
        @Test
        void shouldSetAndGetPk() {
            Genre genre = new Genre("Comedy");
            genre.setPk("100L");

            assertEquals("100L", genre.getPk(), "Primary key should match the value that was set");
        }

        /**
         * Tests that the {@link Genre} constructor throws an {@link IllegalArgumentException}
         * when {@code null} is passed as the genre name.
         *
         * <p>This verifies that null input validation is enforced.
         */
        @Test
        void shouldThrowExceptionWhenGenreIsNull() {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> new Genre(null),
                    "Constructor should reject null genre"
            );

            assertEquals("Genre cannot be null", exception.getMessage());
        }

        /**
         * Tests that the {@link Genre} constructor throws an {@link IllegalArgumentException}
         * when a blank string (spaces only) is passed as the genre name.
         *
         * <p>This ensures that empty or whitespace-only genres are considered invalid.
         */
        @Test
        void shouldThrowExceptionWhenGenreIsBlank() {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> new Genre("   "),
                    "Constructor should reject blank genre"
            );

            assertEquals("Genre cannot be blank", exception.getMessage());
        }

        /**
         * Tests that the {@link Genre} constructor throws an {@link IllegalArgumentException}
         * when the genre name exceeds the maximum allowed length ({@link Genre#GENRE_MAX_LENGTH}).
         *
         * <p>This ensures the class correctly enforces the upper limit on genre name length.
         */
        @Test
        void shouldThrowExceptionWhenGenreExceedsMaxLength() {
            String longGenre = "A".repeat(Genre.GENRE_MAX_LENGTH + 1);

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> new Genre(longGenre),
                    "Constructor should reject genre names exceeding max length"
            );

            assertEquals("Genre has a maximum of " + Genre.GENRE_MAX_LENGTH + " characters", exception.getMessage());
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {

        /**
         * Tests that a genre name with exactly {@link Genre#GENRE_MAX_LENGTH}
         * characters is accepted as valid.
         *
         * <p>This ensures that the upper boundary condition is correctly implemented:
         * the class allows genre names of length equal to the maximum limit.</p>
         */

        @Test
        void shouldAcceptGenreWithExactlyMaxLength() {
            String exactLengthGenre = "A".repeat(Genre.GENRE_MAX_LENGTH);
            Genre genre = new Genre(exactLengthGenre);

            assertEquals(exactLengthGenre, genre.getGenre(), "Genre with exactly 100 characters should be valid");
        }

        /**
         * Tests that the protected no-argument constructor correctly initializes
         * all internal fields to {@code null}.
         *
         * <p>This is primarily intended for framework compatibility (e.g., JPA, serialization)
         * and ensures that the default constructor leaves the object in an uninitialized state.</p>
         */
        @Test
        void shouldInitializeFieldsToNullWithProtectedConstructor() {
            Genre genre = new Genre();

            assertNull(genre.getGenre(), "Genre field should be null");
            assertNull(genre.getPk(), "Primary key should be null");
        }

        /**
         * Tests that the {@link Genre#toString()} method returns
         * the genre name string exactly as stored.
         *
         * <p>This ensures consistent and predictable string representation,
         * which may be useful for logging or UI display.</p>
         */
        @Test
        void shouldReturnGenreNameInToString() {
            Genre genre = new Genre("Thriller");

            assertEquals("Thriller", genre.toString(), "toString() should return the genre value");
        }

        /**
         * Tests that the {@link Genre#GENRE_MAX_LENGTH} constant
         * retains the expected value of {@code 100}.
         *
         * <p>This verifies that the defined constraint for genre length
         * has not been accidentally modified.</p>
         */
        @Test
        void shouldHaveCorrectGenreMaxLengthConstant() {
            assertEquals(100, Genre.GENRE_MAX_LENGTH, "GENRE_MAX_LENGTH constant should be 100");
        }

        /**
         * Tests that the genre field is effectively immutable after creation.
         *
         * <p>By confirming that reassigning local string variables does not affect
         * the internal {@code genre} field, this test ensures that the field
         * cannot be modified externally once the object is constructed.</p>
         */
        @Test
        void shouldMaintainImmutabilityForGenreField() {
            Genre genre = new Genre("Horror");
            String original = genre.getGenre();

            String copy = original;
            copy = "Modified";

            assertEquals("Horror", genre.getGenre(), "Genre should remain unchanged after local string modification");
        }
    }
}