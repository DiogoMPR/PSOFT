package pt.psoft.g1.psoftg1.genremanagement.api;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link GenreBookCountView} class.
 *
 * <p>This test class focuses on verifying the external (black-box) behavior
 * of {@code GenreBookCountView}, ensuring that its public methods (getters,
 * setters, and default behavior) function correctly.
 */
class GenreBookCountViewTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Tests that all fields can be set and retrieved successfully.
         *
         * <p>This ensures that Lombok-generated getters and setters
         * work as expected for both {@code genreView} and {@code bookCount}.</p>
         */

        @Test
        void shouldSetAndGetFieldsCorrectly() {
            GenreBookCountView view = new GenreBookCountView();
            GenreView genreView = new GenreView();
            genreView.setGenre("Drama");

            view.setGenreView(genreView);
            view.setBookCount(15L);

            assertEquals(genreView, view.getGenreView(), "GenreView should be stored and returned correctly");
            assertEquals(15L, view.getBookCount(), "Book count should match the assigned value");
        }

        /**
         * Tests that the {@code genreView} field cannot be null according to its annotation.
         *
         * <p>Although validation is typically handled externally by a validation framework,
         * this test ensures that a {@code null} assignment is possible but conceptually invalid
         * as defined by {@link jakarta.validation.constraints.NotNull}.</p>
         */

        @Test
        void shouldAllowNullGenreViewAssignmentButIsConceptuallyInvalid() {
            GenreBookCountView view = new GenreBookCountView();
            view.setGenreView(null);

            assertNull(view.getGenreView(), "GenreView can be null at runtime but violates @NotNull validation rule");
        }

        /**
         * Tests that {@code bookCount} can be set to {@code null}.
         *
         * <p>This field is optional and not annotated with {@link jakarta.validation.constraints.NotNull},
         * so it can safely hold a null value.</p>
         */

        @Test
        void shouldAllowNullBookCount() {
            GenreBookCountView view = new GenreBookCountView();
            view.setBookCount(null);

            assertNull(view.getBookCount(), "BookCount should allow null values");
        }


        /**
         * Tests that {@link lombok.Data}-generated {@code equals()} and {@code hashCode()} methods
         * work correctly for equivalent objects.
         *
         * <p>This ensures that two instances with the same data are considered equal
         * and have the same hash code, following standard Lombok behavior.</p>
         */

        @Test
        void shouldConsiderTwoEqualObjectsAsEqual() {
            GenreView genreView = new GenreView();
            genreView.setGenre("Science Fiction");

            GenreBookCountView view1 = new GenreBookCountView();
            view1.setGenreView(genreView);
            view1.setBookCount(8L);

            GenreBookCountView view2 = new GenreBookCountView();
            view2.setGenreView(genreView);
            view2.setBookCount(8L);

            assertEquals(view1, view2, "Objects with the same field values should be equal");
            assertEquals(view1.hashCode(), view2.hashCode(), "Equal objects should have identical hash codes");
        }


        /**
         * Tests that the {@code toString()} method includes the class name and field values.
         *
         * <p>This ensures that the Lombok-generated {@code toString()} method
         * provides a readable string representation useful for debugging and logging.</p>
         */

        @Test
        void shouldReturnReadableToStringRepresentation() {
            GenreView genreView = new GenreView();
            genreView.setGenre("Mystery");

            GenreBookCountView view = new GenreBookCountView();
            view.setGenreView(genreView);
            view.setBookCount(25L);

            String result = view.toString();

            assertTrue(result.contains("GenreBookCountView"), "toString() should contain class name");
            assertTrue(result.contains("bookCount=25"), "toString() should include bookCount value");
        }
    }
}