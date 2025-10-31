package pt.psoft.g1.psoftg1.authormanagement.api;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.bookmanagement.api.BookShortView;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CoAuthorViewTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void constructor_shouldAssignAllFieldsCorrectly() {
            // Arrange
            Map<String, Object> links = Map.of("self", "/api/authors/A100");
            BookShortView book = new BookShortView();
            book.setTitle("Clean Code");
            book.setIsbn("9780132350884");
            List<BookShortView> books = List.of(book);

            // Act
            CoAuthorView view = new CoAuthorView("Robert Martin", links, books);

            // Assert
            assertEquals("Robert Martin", view.getName());
            assertEquals(links, view.get_links());
            assertEquals(books, view.getBooks());
            assertEquals("Clean Code", view.getBooks().get(0).getTitle());
        }

        @Test
        void setters_shouldUpdateFieldsProperly() {
            // Arrange
            CoAuthorView view = new CoAuthorView(null, null, null);
            Map<String, Object> links = Map.of("href", "/api/authors/A200");
            BookShortView book = new BookShortView();
            book.setTitle("Refactoring");
            book.setIsbn("9780201485677");

            // Act
            view.setName("Martin Fowler");
            view.set_links(links);
            view.setBooks(List.of(book));

            // Assert
            assertEquals("Martin Fowler", view.getName());
            assertEquals("/api/authors/A200", view.get_links().get("href"));
            assertEquals(1, view.getBooks().size());
            assertEquals("Refactoring", view.getBooks().get(0).getTitle());
        }

        @Test
        void getters_shouldReturnExpectedValues() {
            // Arrange
            Map<String, Object> links = Map.of("photo", "/api/authors/A300/photo");
            BookShortView book = new BookShortView();
            book.setTitle("TDD by Example");
            book.setIsbn("9780321146533");
            CoAuthorView view = new CoAuthorView("Kent Beck", links, List.of(book));

            // Act & Assert
            assertEquals("Kent Beck", view.getName());
            assertEquals("/api/authors/A300/photo", view.get_links().get("photo"));
            assertEquals("TDD by Example", view.getBooks().get(0).getTitle());
        }

        @Test
        void toString_shouldContainImportantInformation() {
            // Arrange
            CoAuthorView view = new CoAuthorView("Martin Fowler", Map.of(), List.of());

            // Act
            String result = view.toString();

            // Assert
            assertTrue(result.contains("Martin Fowler"));
        }

        @Test
        void shouldHandleEmptyBooksListGracefully() {
            // Arrange
            CoAuthorView view = new CoAuthorView("Robert Martin", Map.of("self", "/api/authors/A1"), List.of());

            // Act & Assert
            assertNotNull(view.getBooks());
            assertTrue(view.getBooks().isEmpty());
        }

        @Test
        void shouldHandleNullLinks() {
            // Arrange
            CoAuthorView view = new CoAuthorView("Unknown Author", null, List.of());

            // Act & Assert
            assertNull(view.get_links());
            assertEquals("Unknown Author", view.getName());
        }
    }
}