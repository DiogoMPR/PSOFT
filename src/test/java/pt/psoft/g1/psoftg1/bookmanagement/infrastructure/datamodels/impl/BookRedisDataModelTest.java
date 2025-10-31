package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.Redis.AuthorRedisDataModel;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreRedisDataModel;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BookRedisDataModelTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        @DisplayName("Should create instance correctly with all valid parameters")
        void shouldCreateBookRedisDataModelSuccessfully() {
            IsbnRedisDataModel isbn = new IsbnRedisDataModel("9783161484100");
            TitleRedisDataModel title = new TitleRedisDataModel("Effective Java");
            DescriptionRedisDataModel desc = new DescriptionRedisDataModel("Java best practices");
            GenreRedisDataModel genre = new GenreRedisDataModel("AAA", "Programming");
            List<AuthorRedisDataModel> authors = new ArrayList<>();
            authors.add(new AuthorRedisDataModel("A001", "Joshua Bloch", "Author of Effective Java", "photo.png", 1L));
            Long version = 1L;

            BookRedisDataModel model = new BookRedisDataModel(
                    "PK1", isbn, title, desc, genre, authors, "photo.png", version
            );

            assertEquals("PK1", model.getPk());
            assertEquals(isbn, model.getIsbn());
            assertEquals("Effective Java", model.getTitle());
            assertEquals("Java best practices", model.getDescription());
            assertEquals(genre, model.getGenre());
            assertEquals(authors, model.getAuthors());
            assertEquals("photo.png", model.getPhotoURI());
            assertEquals(1L, model.getVersion());
        }

        @Test
        @DisplayName("Should default authors list to empty when null is passed")
        void shouldInitializeEmptyAuthorsListWhenNull() {
            BookRedisDataModel model = new BookRedisDataModel(
                    "PK2",
                    new IsbnRedisDataModel("9783161484100"),
                    new TitleRedisDataModel("Clean Code"),
                    new DescriptionRedisDataModel("A Handbook of Agile Software Craftsmanship"),
                    new GenreRedisDataModel("Aaa","Software"),
                    null,
                    null,
                    null
            );

            assertNotNull(model.getAuthors());
            assertTrue(model.getAuthors().isEmpty());
        }

        @Test
        @DisplayName("Should default version to 0 when null is provided")
        void shouldSetVersionToZeroWhenNull() {
            BookRedisDataModel model = new BookRedisDataModel(
                    "PK3",
                    new IsbnRedisDataModel("9783161484100"),
                    new TitleRedisDataModel("Refactoring"),
                    new DescriptionRedisDataModel("Improving the Design of Existing Code"),
                    new GenreRedisDataModel("aAA","Refactoring"),
                    new ArrayList<>(),
                    null,
                    null
            );

            assertEquals(0L, model.getVersion());
        }

        @Test
        @DisplayName("Should return title as string even when called multiple times")
        void shouldReturnTitleAsString() {
            TitleRedisDataModel title = new TitleRedisDataModel("Domain-Driven Design");
            BookRedisDataModel model = new BookRedisDataModel(
                    "PK4",
                    new IsbnRedisDataModel("9783161484100"),
                    title,
                    new DescriptionRedisDataModel("Tackling Complexity in the Heart of Software"),
                    new GenreRedisDataModel("aSADSA","Architecture"),
                    new ArrayList<>(),
                    null,
                    2L
            );

            assertEquals("Domain-Driven Design", model.getTitle());
            assertEquals("Domain-Driven Design", model.getTitle());
        }

        @Test
        @DisplayName("Should return null for title and description when they are null")
        void shouldReturnNullWhenTitleOrDescriptionAreNull() {
            BookRedisDataModel model = new BookRedisDataModel(
                    "PK5",
                    new IsbnRedisDataModel("9783161484100"),
                    null,
                    null,
                    new GenreRedisDataModel("aSADASD","General"),
                    new ArrayList<>(),
                    "photo.jpg",
                    3L
            );

            assertNull(model.getTitle());
            assertNull(model.getDescription());
        }

        @Test
        @DisplayName("Should allow modification of fields via setters")
        void shouldAllowFieldModificationViaSetters() {
            BookRedisDataModel model = new BookRedisDataModel();
            model.setPk("PK6");
            model.setIsbn(new IsbnRedisDataModel("9783161484100"));
            model.setTitle(new TitleRedisDataModel("The Pragmatic Programmer"));
            model.setDescription(new DescriptionRedisDataModel("Journey to Mastery"));
            model.setGenre(new GenreRedisDataModel("ADGHGQWEHD","Programming"));
            model.setPhotoURI("photoURI.png");
            model.setVersion(10L);

            assertEquals("PK6", model.getPk());
            assertEquals("9783161484100", model.getIsbn().toString());
            assertEquals("The Pragmatic Programmer", model.getTitle());
            assertEquals("Journey to Mastery", model.getDescription());
            assertEquals("Programming", model.getGenre().toString());
            assertEquals("photoURI.png", model.getPhotoURI());
            assertEquals(10L, model.getVersion());
        }

        @Test
        void shouldAddAuthorsAfterCreation() {
            BookRedisDataModel model = new BookRedisDataModel(
                    "PK7",
                    new IsbnRedisDataModel("9783161484100"),
                    new TitleRedisDataModel("Automate the Boring Stuff"),
                    new DescriptionRedisDataModel("Python for Beginners"),
                    new GenreRedisDataModel( "FDSK","Education"),
                    null,
                    null,
                    null
            );


            model.getAuthors().add(new AuthorRedisDataModel("A001", "Joshua Bloch", "Author of Effective Java", "photo.png", 1L));
            assertEquals(1, model.getAuthors().size());
            assertEquals("Joshua Bloch", model.getAuthors().get(0).getName());
        }
    }
}
