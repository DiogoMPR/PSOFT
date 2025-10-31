package pt.psoft.g1.psoftg1.authormanagement.api;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.bookmanagement.api.BookShortView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AuthorCoAuthorBooksViewTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void shouldStoreAndRetrieveAuthorCorrectly() {
            // Arrange
            AuthorView expectedAuthor = new AuthorView();
            expectedAuthor.setName("Robert C. Martin");
            AuthorCoAuthorBooksView view = new AuthorCoAuthorBooksView(expectedAuthor, new ArrayList<>());

            // Act
            AuthorView actualAuthor = view.getAuthor();

            // Assert
            assertEquals(expectedAuthor, actualAuthor);
            assertEquals("Robert C. Martin", actualAuthor.getName());
        }

        @Test
        void shouldStoreAndRetrieveCoauthorsCorrectly() {
            // Arrange
            AuthorView mainAuthor = new AuthorView();

            Map<String, Object> links = new HashMap<>();
            links.put("self", "http://localhost:8080/api/authors/1");

            BookShortView book1 = new BookShortView();
            book1.setTitle("Clean Code");
            book1.setIsbn("978-0132350884");

            CoAuthorView co1 = new CoAuthorView("Martin Fowler", links, List.of(book1));
            CoAuthorView co2 = new CoAuthorView("Kent Beck", links, List.of(book1));

            List<CoAuthorView> expectedCoauthors = List.of(co1, co2);

            AuthorCoAuthorBooksView view = new AuthorCoAuthorBooksView(mainAuthor, expectedCoauthors);

            // Act
            List<CoAuthorView> actualCoauthors = view.getCoauthors();

            // Assert
            assertEquals(expectedCoauthors, actualCoauthors);
            assertEquals(2, actualCoauthors.size());
            assertEquals("Martin Fowler", actualCoauthors.get(0).getName());
            assertEquals("http://localhost:8080/api/authors/1", actualCoauthors.get(0).get_links().get("self"));
            assertEquals("Clean Code", actualCoauthors.get(0).getBooks().get(0).getTitle());
        }

        @Test
        void shouldAllowEmptyCoauthorList() {
            // Arrange
            AuthorView author = new AuthorView();
            List<CoAuthorView> emptyList = new ArrayList<>();

            // Act
            AuthorCoAuthorBooksView view = new AuthorCoAuthorBooksView(author, emptyList);

            // Assert
            assertNotNull(view.getCoauthors());
            assertTrue(view.getCoauthors().isEmpty());
        }

        @Test
        void shouldAllowNullAuthor() {
            // Arrange
            Map<String, Object> links = Map.of("self", "http://localhost:8080/api/authors/2");
            CoAuthorView co = new CoAuthorView("Joshua Bloch", links, List.of());

            // Act
            AuthorCoAuthorBooksView view = new AuthorCoAuthorBooksView(null, List.of(co));

            // Assert
            assertNull(view.getAuthor());
            assertEquals(1, view.getCoauthors().size());
            assertEquals("Joshua Bloch", view.getCoauthors().get(0).getName());
        }

        @Test
        void shouldUseEqualsAndHashCodeBasedOnFields() {
            // Arrange
            AuthorView author = new AuthorView();
            CoAuthorView co = new CoAuthorView("Eric Evans", Map.of(), List.of());
            List<CoAuthorView> coauthors = List.of(co);

            AuthorCoAuthorBooksView view1 = new AuthorCoAuthorBooksView(author, coauthors);
            AuthorCoAuthorBooksView view2 = new AuthorCoAuthorBooksView(author, coauthors);

            // Act & Assert
            assertEquals(view1, view2);
            assertEquals(view1.hashCode(), view2.hashCode());
        }

        @Test
        void shouldGenerateMeaningfulToString() {
            // Arrange
            AuthorView author = new AuthorView();
            author.setName("Martin Fowler");

            CoAuthorView co = new CoAuthorView("Kent Beck", Map.of("self", "http://localhost:8080/api/authors/3"), List.of());
            AuthorCoAuthorBooksView view = new AuthorCoAuthorBooksView(author, List.of(co));

            // Act
            String toStringResult = view.toString();

            // Assert
            assertTrue(toStringResult.contains("author"));
            assertTrue(toStringResult.contains("coauthors"));
            assertTrue(toStringResult.contains("Kent Beck"));
        }

        @Test
        void shouldReflectUpdatesToAuthorAfterConstruction() {
            // Arrange
            AuthorView author = new AuthorView();
            AuthorCoAuthorBooksView view = new AuthorCoAuthorBooksView(author, new ArrayList<>());

            // Act
            author.setName("Updated Author Name");

            // Assert
            assertEquals("Updated Author Name", view.getAuthor().getName());
        }

        @Test
        void shouldAllowModificationOfCoauthorListAfterConstruction() {
            // Arrange
            AuthorView author = new AuthorView();
            List<CoAuthorView> coauthors = new ArrayList<>();
            AuthorCoAuthorBooksView view = new AuthorCoAuthorBooksView(author, coauthors);

            // Act
            coauthors.add(new CoAuthorView("Added CoAuthor", Map.of(), List.of()));

            // Assert
            assertEquals(1, view.getCoauthors().size());
            assertEquals("Added CoAuthor", view.getCoauthors().get(0).getName());
        }

        @Test
        void shouldSupportNullFieldsInCoAuthors() {
            // Arrange
            CoAuthorView co = new CoAuthorView(null, null, null);
            AuthorCoAuthorBooksView view = new AuthorCoAuthorBooksView(new AuthorView(), List.of(co));

            // Act
            CoAuthorView result = view.getCoauthors().get(0);

            // Assert
            assertNull(result.getName());
            assertNull(result.get_links());
            assertNull(result.getBooks());
        }

        @Test
        void shouldReturnDifferentHashCodesForDifferentValues() {
            // Arrange
            AuthorView author = new AuthorView();
            CoAuthorView co1 = new CoAuthorView("Co1", Map.of(), List.of());
            CoAuthorView co2 = new CoAuthorView("Co2", Map.of(), List.of());

            AuthorCoAuthorBooksView view1 = new AuthorCoAuthorBooksView(author, List.of(co1));
            AuthorCoAuthorBooksView view2 = new AuthorCoAuthorBooksView(author, List.of(co2));

            // Act
            int hash1 = view1.hashCode();
            int hash2 = view2.hashCode();

            // Assert
            assertNotEquals(hash1, hash2);
        }
    }
}