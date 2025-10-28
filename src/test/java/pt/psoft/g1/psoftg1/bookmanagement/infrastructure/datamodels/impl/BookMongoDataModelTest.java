package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreMongoDataModel;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BookMongoDataModelTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void testConstructor_SetsAllFieldsCorrectly() {
            IsbnMongoDataModel isbn = new IsbnMongoDataModel("9781234567890");
            TitleMongoDataModel title = new TitleMongoDataModel("Clean Code");
            DescriptionMongoDataModel description = new DescriptionMongoDataModel("A book about writing cleaner code.");
            GenreMongoDataModel genre = new GenreMongoDataModel("Programming");
            List<String> authors = List.of("FGHJKFSDF");

            BookMongoDataModel book = new BookMongoDataModel(
                    "b1", isbn, title, description, genre, authors, "test-image.jpg", 2L
            );

            assertEquals("b1", book.getId());
            assertEquals(isbn, book.getIsbn());
            assertEquals(title, book.getTitle());
            assertEquals(description, book.getDescription());
            assertEquals(genre, book.getGenre());
            assertEquals(authors, book.getAuthorNumbers());
            assertEquals("test-image.jpg", book.getPhotoURI());
            assertEquals(2L, book.getVersion());
        }

        @Test
        void testConstructor_NullAuthorList_CreatesEmptyList() {
            BookMongoDataModel book = new BookMongoDataModel(
                    "b2",
                    new IsbnMongoDataModel("9781111111111"),
                    new TitleMongoDataModel("The Pragmatic Programmer"),
                    new DescriptionMongoDataModel("Classic software engineering guide."),
                    new GenreMongoDataModel("Software"),
                    null,
                    "test-image.jpg",
                    1L
            );

            assertNotNull(book.getAuthorNumbers());
            assertTrue(book.getAuthorNumbers().isEmpty());
        }

        @Test
        void testSettersAndGetters_WorkCorrectly() {
            BookMongoDataModel book = new BookMongoDataModel();

            IsbnMongoDataModel isbn = new IsbnMongoDataModel("9789999999999");
            TitleMongoDataModel title = new TitleMongoDataModel("Refactoring");
            DescriptionMongoDataModel description = new DescriptionMongoDataModel("Improving the design of existing code.");
            GenreMongoDataModel genre = new GenreMongoDataModel("Engineering");

            book.setId("1234567891011");
            book.setIsbn(isbn);
            book.setTitle(title);
            book.setDescription(description);
            book.setGenre(genre);
            book.setAuthorNumbers(List.of("FGHJKFSDF"));
            book.setPhotoURI("test-image.jpg");
            book.setVersion(5L);

            assertEquals("1234567891011", book.getId());
            assertEquals(isbn, book.getIsbn());
            assertEquals(title, book.getTitle());
            assertEquals(description, book.getDescription());
            assertEquals(genre, book.getGenre());
            assertEquals(List.of("FGHJKFSDF"), book.getAuthorNumbers());
            assertEquals("test-image.jpg", book.getPhotoURI());
            assertEquals(5L, book.getVersion());
        }

        @Test
        void testProtectedDefaultConstructor_InitializesEmptyObject() {
            BookMongoDataModel book = new BookMongoDataModel();

            assertNull(book.getId());
            assertNull(book.getIsbn());
            assertNull(book.getTitle());
            assertNull(book.getDescription());
            assertNull(book.getGenre());
            assertNotNull(book.getAuthorNumbers());
            assertTrue(book.getAuthorNumbers().isEmpty());
            assertNull(book.getPhotoURI());
            assertEquals(0L, book.getVersion());
        }
    }
}