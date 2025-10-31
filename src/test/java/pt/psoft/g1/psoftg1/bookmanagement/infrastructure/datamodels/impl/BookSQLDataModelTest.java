package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.Relational.AuthorSQLDataModel;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreSQLDataModel;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BookSQLDataModelTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void shouldCreateBookSuccessfully() {
            GenreSQLDataModel genre = new GenreSQLDataModel("Programming");
            List<AuthorSQLDataModel> authors = new ArrayList<>();
            authors.add(new AuthorSQLDataModel("A1", "Joshua Bloch", "Author of Effective Java", "photo.png", 1L));

            BookSQLDataModel book = new BookSQLDataModel(
                    "9780134685991",
                    "Effective Java",
                    "A guide to best practices in Java programming.",
                    genre,
                    authors,
                    "photoURI.jpg"
            );

            assertEquals("9780134685991", book.getIsbn());
            assertEquals("Effective Java", book.getTitle().toString());
            assertEquals("A guide to best practices in Java programming.", book.getDescription());
            assertEquals(genre, book.getGenre());
            assertEquals(authors, book.getAuthors());
        }

        @Test
        void shouldThrowWhenGenreIsNull() {
            List<AuthorSQLDataModel> authors = new ArrayList<>();
            authors.add(new AuthorSQLDataModel("A2", "Robert Martin", "Clean Code Author", null, 1L));

            assertThrows(IllegalArgumentException.class, () ->
                    new BookSQLDataModel(
                            "9780132350884",
                            "Clean Code",
                            "A Handbook of Agile Software Craftsmanship",
                            null,
                            authors,
                            "photoURI.jpg"
                    )
            );
        }

        @Test
        void shouldThrowWhenAuthorsListIsNull() {
            GenreSQLDataModel genre = new GenreSQLDataModel("Software");

            assertThrows(IllegalArgumentException.class, () ->
                    new BookSQLDataModel(
                            "978-0132350884",
                            "Clean Code",
                            "A Handbook of Agile Software Craftsmanship",
                            genre,
                            null,
                            null
                    )
            );
        }

        @Test
        void shouldThrowWhenAuthorsListIsEmpty() {
            GenreSQLDataModel genre = new GenreSQLDataModel("Engineering");

            assertThrows(IllegalArgumentException.class, () ->
                    new BookSQLDataModel(
                            "9780132350884",
                            "Clean Architecture",
                            "A Guide to Software Structure and Design",
                            genre,
                            new ArrayList<>(),
                            null
                    )
            );
        }

        @Test
        void shouldSetAndRetrievePk() {
            GenreSQLDataModel genre = new GenreSQLDataModel("Testing");
            List<AuthorSQLDataModel> authors = new ArrayList<>();
            authors.add(new AuthorSQLDataModel("A3", "Kent Beck", "TDD Expert", null, 1L));

            BookSQLDataModel book = new BookSQLDataModel(
                    "9780321146533",
                    "Test Driven Development",
                    "By Example",
                    genre,
                    authors,
                    null
            );

            book.setPk("PK1001");
            assertEquals("PK1001", book.getPk());
        }
    }
}