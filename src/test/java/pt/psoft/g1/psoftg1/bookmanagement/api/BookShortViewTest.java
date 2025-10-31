package pt.psoft.g1.psoftg1.bookmanagement.api;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BookShortViewTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {
        @Test
        void shouldStoreAndRetrieveTitleCorrectly() {
            // Arrange
            BookShortView bookShortView = new BookShortView();
            String expectedTitle = "Clean Code";

            // Act
            bookShortView.setTitle(expectedTitle);
            String actualTitle = bookShortView.getTitle();

            // Assert
            assertEquals(expectedTitle, actualTitle);
        }

        @Test
        void shouldStoreAndRetrieveIsbnCorrectly() {
            // Arrange
            BookShortView bookShortView = new BookShortView();
            String expectedIsbn = "978-0132350884";

            // Act
            bookShortView.setIsbn(expectedIsbn);
            String actualIsbn = bookShortView.getIsbn();

            // Assert
            assertEquals(expectedIsbn, actualIsbn);
        }

        @Test
        void shouldAllowNullLinks() {
            // Arrange
            BookShortView bookShortView = new BookShortView();

            // Act
            bookShortView.set_links(null);

            // Assert
            assertNull(bookShortView.get_links());
        }

        @Test
        void shouldStoreAndRetrieveLinksCorrectly() {
            // Arrange
            BookShortView bookShortView = new BookShortView();
            String expectedLinks = "http://localhost:8080/books/1";

            // Act
            bookShortView.set_links(expectedLinks);
            String actualLinks = bookShortView.get_links();

            // Assert
            assertEquals(expectedLinks, actualLinks);
        }

        @Test
        void shouldUseEqualsAndHashCodeBasedOnFields() {
            // Arrange
            BookShortView view1 = new BookShortView();
            view1.setTitle("Refactoring");
            view1.setIsbn("978-0201485677");
            view1.set_links("http://localhost:8080/books/2");

            BookShortView view2 = new BookShortView();
            view2.setTitle("Refactoring");
            view2.setIsbn("978-0201485677");
            view2.set_links("http://localhost:8080/books/2");

            // Act & Assert
            assertEquals(view1, view2);
            assertEquals(view1.hashCode(), view2.hashCode());
        }

        @Test
        void shouldGenerateMeaningfulToString() {
            // Arrange
            BookShortView bookShortView = new BookShortView();
            bookShortView.setTitle("The Pragmatic Programmer");
            bookShortView.setIsbn("978-0201616224");
            bookShortView.set_links("http://localhost:8080/books/3");

            // Act
            String toStringResult = bookShortView.toString();

            // Assert
            assertTrue(toStringResult.contains("title"));
            assertTrue(toStringResult.contains("isbn"));
            assertTrue(toStringResult.contains("_links"));
        }

        @Test
        void shouldAllowNullTitleAndIsbnIfNotValidated() {
            // Arrange
            BookShortView bookShortView = new BookShortView();

            // Act
            bookShortView.setTitle(null);
            bookShortView.setIsbn(null);

            // Assert
            assertNull(bookShortView.getTitle());
            assertNull(bookShortView.getIsbn());
        }
    }
}