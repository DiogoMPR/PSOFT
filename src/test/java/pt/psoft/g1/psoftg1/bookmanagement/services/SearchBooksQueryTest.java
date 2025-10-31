package pt.psoft.g1.psoftg1.bookmanagement.services;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SearchBooksQueryTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void shouldInitializeFieldsUsingAllArgsConstructor() {
            SearchBooksQuery query = new SearchBooksQuery("Title A", "Fiction", "Author X");

            assertEquals("Title A", query.getTitle());
            assertEquals("Fiction", query.getGenre());
            assertEquals("Author X", query.getAuthorName());
        }

        @Test
        void shouldSetAndGetValues() {
            SearchBooksQuery query = new SearchBooksQuery();
            query.setTitle("Clean Code");
            query.setGenre("Programming");
            query.setAuthorName("Robert C. Martin");

            assertEquals("Clean Code", query.getTitle());
            assertEquals("Programming", query.getGenre());
            assertEquals("Robert C. Martin", query.getAuthorName());
        }

        @Test
        void shouldVerifyEqualsAndHashCode() {
            SearchBooksQuery query1 = new SearchBooksQuery("Book", "Sci-Fi", "John Doe");
            SearchBooksQuery query2 = new SearchBooksQuery("Book", "Sci-Fi", "John Doe");
            SearchBooksQuery query3 = new SearchBooksQuery("Different", "Drama", "Jane Doe");

            assertEquals(query1, query2);
            assertEquals(query1.hashCode(), query2.hashCode());
            assertNotEquals(query1, query3);
            assertNotEquals(query1.hashCode(), query3.hashCode());
        }

        @Test
        void shouldProduceReadableToStringOutput() {
            SearchBooksQuery query = new SearchBooksQuery("Title B", "Horror", "Author Y");
            String output = query.toString();

            assertTrue(output.contains("Title B"));
            assertTrue(output.contains("Horror"));
            assertTrue(output.contains("Author Y"));
        }

        @Test
        void shouldNotBeEqualToDifferentTypeOrNull() {
            SearchBooksQuery query = new SearchBooksQuery("Book", "Genre", "Author");
            assertNotEquals(query, null);
            assertNotEquals(query, "Some string");
        }

        @Test
        void shouldHandleNullValuesGracefully() {
            SearchBooksQuery query = new SearchBooksQuery();
            query.setTitle(null);
            query.setGenre(null);
            query.setAuthorName(null);

            assertNull(query.getTitle());
            assertNull(query.getGenre());
            assertNull(query.getAuthorName());
        }
    }
}