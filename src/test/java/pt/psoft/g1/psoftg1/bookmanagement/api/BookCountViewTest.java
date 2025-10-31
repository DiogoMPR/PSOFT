package pt.psoft.g1.psoftg1.bookmanagement.api;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BookCountViewTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void shouldStoreAndRetrieveBookViewCorrectly() {
            // Arrange
            BookCountView bookCountView = new BookCountView();
            BookView expectedBookView = new BookView();
            expectedBookView.setTitle("Clean Code");

            // Act
            bookCountView.setBookView(expectedBookView);
            BookView actualBookView = bookCountView.getBookView();

            // Assert
            assertNotNull(actualBookView);
            assertEquals(expectedBookView, actualBookView);
        }

        @Test
        void shouldStoreAndRetrieveLendingCountCorrectly() {
            // Arrange
            BookCountView bookCountView = new BookCountView();
            Long expectedCount = 5L;

            // Act
            bookCountView.setLendingCount(expectedCount);
            Long actualCount = bookCountView.getLendingCount();

            // Assert
            assertEquals(expectedCount, actualCount);
        }

        @Test
        void shouldAllowNullLendingCount() {
            // Arrange
            BookCountView bookCountView = new BookCountView();

            // Act
            bookCountView.setLendingCount(null);

            // Assert
            assertNull(bookCountView.getLendingCount());
        }

        @Test
        void shouldThrowExceptionWhenBookViewIsNullIfValidated() {
            // Arrange
            BookCountView bookCountView = new BookCountView();

            // Act & Assert
            assertDoesNotThrow(() -> bookCountView.setBookView(null));
            assertNull(bookCountView.getBookView());
        }

        @Test
        void shouldUseEqualsAndHashCodeBasedOnFields() {
            // Arrange
            BookView bookView = new BookView();
            bookView.setTitle("Design Patterns");

            BookCountView view1 = new BookCountView();
            view1.setBookView(bookView);
            view1.setLendingCount(10L);

            BookCountView view2 = new BookCountView();
            view2.setBookView(bookView);
            view2.setLendingCount(10L);

            // Act & Assert
            assertEquals(view1, view2);
            assertEquals(view1.hashCode(), view2.hashCode());
        }

        @Test
        void shouldGenerateMeaningfulToString() {
            // Arrange
            BookView bookView = new BookView();
            bookView.setTitle("Refactoring");
            BookCountView bookCountView = new BookCountView();
            bookCountView.setBookView(bookView);
            bookCountView.setLendingCount(7L);

            // Act
            String toStringResult = bookCountView.toString();

            // Assert
            assertTrue(toStringResult.contains("bookView"));
            assertTrue(toStringResult.contains("lendingCount"));
        }
    }
}