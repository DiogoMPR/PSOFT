package pt.psoft.g1.psoftg1.bookmanagement.api;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BookAverageLendingDurationViewTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void testConstructorAndGettersSetters() {
            // Arrange
            BookView bookView = new BookView();
            bookView.setIsbn("978-3-16-148410-0");
            bookView.setTitle("Effective Java");
            bookView.setAuthors(List.of("Test Author"));

            double averageDuration = 14.5;

            // Act
            BookAverageLendingDurationView view = new BookAverageLendingDurationView();
            view.setBook(bookView);
            view.setAverageLendingDuration(averageDuration);

            // Assert
            assertEquals(bookView, view.getBook());
            assertEquals(averageDuration, view.getAverageLendingDuration());
        }

        @Test
        void testNoArgsConstructorCreatesNullFields() {
            // Arrange & Act
            BookAverageLendingDurationView view = new BookAverageLendingDurationView();

            // Assert
            assertNull(view.getBook());
            assertNull(view.getAverageLendingDuration());
        }

        @Test
        void testSetBookToNull() {
            // Arrange
            BookAverageLendingDurationView view = new BookAverageLendingDurationView();
            view.setBook(null);

            // Act & Assert
            assertNull(view.getBook());
        }

        @Test
        void testToStringIncludesBookAndAverageLendingDuration() {
            // Arrange
            BookView bookView = new BookView();
            bookView.setIsbn("111-222");
            bookView.setTitle("Clean Code");
            bookView.setAuthors(List.of("Test Author"));

            BookAverageLendingDurationView view = new BookAverageLendingDurationView();
            view.setBook(bookView);
            view.setAverageLendingDuration(10.0);

            // Act
            String result = view.toString();

            // Assert
            assertTrue(result.contains("Clean Code"));
            assertTrue(result.contains("10.0"));
        }

        @Test
        void testEqualsAndHashCode() {
            // Arrange
            BookView bookView = new BookView();
            bookView.setIsbn("123");
            bookView.setTitle("Test Book");
            bookView.setAuthors(List.of("Test Author"));

            BookAverageLendingDurationView view1 = new BookAverageLendingDurationView();
            view1.setBook(bookView);
            view1.setAverageLendingDuration(7.0);

            BookAverageLendingDurationView view2 = new BookAverageLendingDurationView();
            view2.setBook(bookView);
            view2.setAverageLendingDuration(7.0);

            // Act & Assert
            assertEquals(view1, view2);
            assertEquals(view1.hashCode(), view2.hashCode());
        }
    }
}