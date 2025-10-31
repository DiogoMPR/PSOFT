package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.mappers.impl;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.Relational.AuthorSQLDataModel;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.mappers.impl.AuthorSQLMapper;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.repositories.impl.relational.SpringDataAuthorRepository;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookSQLDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.TitleSQLDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.bookmanagement.model.Title;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreSQLDataModel;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.mappers.impl.GenreSQLMapper;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.repositories.impl.relational.SpringDataGenreRepository;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;
import pt.psoft.g1.psoftg1.shared.model.Photo;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BookSQLMapperTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Mock
        private SpringDataGenreRepository genreRepo;
        @Mock
        private GenreSQLMapper genreMapper;
        @Mock
        private SpringDataAuthorRepository authorRepo;
        @Mock
        private AuthorSQLMapper authorMapper;

        private AutoCloseable mocks;
        private BookSQLMapper mapper;

        @BeforeEach
        void setUp() {
            mocks = MockitoAnnotations.openMocks(this);
            mapper = new BookSQLMapper(genreRepo, genreMapper, authorRepo, authorMapper);
        }

        @AfterEach
        void tearDown() throws Exception {
            mocks.close();
        }

        @Test
        void shouldReturnNullWhenBookIsNull() {
            assertNull(mapper.toDataModel(null));
        }

        @Test
        void shouldReturnNullWhenDataModelIsNull() {
            assertNull(mapper.toDomain(null));
        }

        @Test
        void shouldMapBookWithGenreAndAuthorsCorrectly() {
            // Arrange
            Book book = mock(Book.class);
            Title title = mock(Title.class);

            when(book.getPk()).thenReturn("B001");
            when(book.getIsbn()).thenReturn("9780134685991"); // valid ISBN-13
            when(title.toString()).thenReturn("Effective Java");
            when(book.getTitle()).thenReturn(title);
            when(book.getDescription()).thenReturn("A Java classic");

            Genre genre = new Genre("Programming");
            when(book.getGenre()).thenReturn(genre);

            GenreSQLDataModel genreSQL = new GenreSQLDataModel("Programming");
            when(genreRepo.findByString("Programming")).thenReturn(Optional.of(genreSQL));

            Author author = mock(Author.class);
            when(author.getAuthorNumber()).thenReturn("A001");

            AuthorSQLDataModel authorSQL = mock(AuthorSQLDataModel.class);
            when(authorRepo.findByAuthorNumber("A001")).thenReturn(Optional.of(authorSQL));
            when(book.getAuthors()).thenReturn(List.of(author));

            Photo photo = mock(Photo.class);
            when(photo.getPhotoFile()).thenReturn("photo.png");
            when(book.getPhoto()).thenReturn(photo);

            // Act
            BookSQLDataModel result = mapper.toDataModel(book);

            // Assert
            assertNotNull(result);
            assertEquals("9780134685991", result.getIsbn());
            assertEquals("Effective Java", result.getTitle().toString());
            assertEquals("A Java classic", result.getDescription());
            assertEquals("Programming", result.getGenre().getGenre());
            assertEquals(1, result.getAuthors().size());
        }

        @Test
        void shouldMapBookWhenGenreNotFoundAndSaved() {
            // Arrange
            Book book = mock(Book.class);
            Title title = mock(Title.class);
            Genre genre = new Genre("UnknownGenre");
            GenreSQLDataModel genreModel = new GenreSQLDataModel("UnknownGenre");

            when(book.getGenre()).thenReturn(genre);
            when(genreRepo.findByString("UnknownGenre")).thenReturn(Optional.empty());
            when(genreMapper.toDataModel(genre)).thenReturn(genreModel);
            when(genreRepo.save(genreModel)).thenReturn(genreModel);

            when(book.getIsbn()).thenReturn("9780134685991"); // valid ISBN
            when(book.getTitle()).thenReturn(title);
            when(title.toString()).thenReturn("Effective Java");

            Author author = mock(Author.class);
            AuthorSQLDataModel authorSQL = mock(AuthorSQLDataModel.class);
            when(author.getAuthorNumber()).thenReturn("A001");
            when(authorRepo.findByAuthorNumber("A001")).thenReturn(Optional.of(authorSQL));
            when(book.getAuthors()).thenReturn(List.of(author));

            // Act
            BookSQLDataModel result = mapper.toDataModel(book);

            // Assert
            assertNotNull(result);
            assertEquals("Effective Java", result.getTitle().toString());
            assertEquals("UnknownGenre", result.getGenre().getGenre());
            assertEquals(1, result.getAuthors().size());
        }

        @Test
        void shouldMapBookWhenAuthorNotFoundAndSaved() {
            // Arrange
            Book book = mock(Book.class);
            Author author = mock(Author.class);
            Title title = mock(Title.class);

            AuthorSQLDataModel authorModel =
                    new AuthorSQLDataModel("A404", "Some Author", "Some Bio", "photo.png", 1L);

            when(book.getAuthors()).thenReturn(List.of(author));
            when(author.getAuthorNumber()).thenReturn("A404");
            when(authorRepo.findByAuthorNumber("A404")).thenReturn(Optional.empty());
            when(authorMapper.toDataModel(author)).thenReturn(authorModel);
            when(authorRepo.save(authorModel)).thenReturn(authorModel);

            when(book.getTitle()).thenReturn(title);
            when(title.toString()).thenReturn("Effective Java");

            when(book.getIsbn()).thenReturn("9780134685991");

            // must have valid genre
            Genre genre = new Genre("Programming");
            GenreSQLDataModel genreSQL = new GenreSQLDataModel("Programming");
            when(book.getGenre()).thenReturn(genre);
            when(genreRepo.findByString("Programming")).thenReturn(Optional.of(genreSQL));

            // Act
            BookSQLDataModel result = mapper.toDataModel(book);

            // Assert
            assertNotNull(result);
            assertEquals("Effective Java", result.getTitle().toString());
            assertEquals("9780134685991", result.getIsbn());
            assertEquals("Programming", result.getGenre().getGenre());
            assertEquals(1, result.getAuthors().size());
        }

        @Test
        void shouldReturnNullBookIfDataModelHasNoAuthors() {
            BookSQLDataModel dm = mock(BookSQLDataModel.class);
            when(dm.getAuthors()).thenReturn(Collections.emptyList());
            assertNull(mapper.toDomain(dm));
        }

        @Test
        void shouldMapDataModelBackToBook() {
            // Arrange
            BookSQLDataModel dm = mock(BookSQLDataModel.class);
            when(dm.getIsbn()).thenReturn("9780134685991");
            TitleSQLDataModel titleSQL = new TitleSQLDataModel("Effective Java");
            when(dm.getTitle()).thenReturn(titleSQL);
            when(dm.getDescription()).thenReturn("Classic Java Book");

            GenreSQLDataModel genreSQL = new GenreSQLDataModel("Programming");
            when(dm.getGenre()).thenReturn(genreSQL);
            Genre genre = new Genre("Programming");
            when(genreMapper.toDomain(genreSQL)).thenReturn(genre);

            AuthorSQLDataModel authorSQL = mock(AuthorSQLDataModel.class);
            when(dm.getAuthors()).thenReturn(List.of(authorSQL));
            Author author = new Author("A001", "Joshua Bloch", "Bio");
            when(authorMapper.toDomain(authorSQL)).thenReturn(author);

            Book book = mapper.toDomain(dm);

            // Assert
            assertNotNull(book);
            assertEquals("9780134685991", book.getIsbn());
            assertEquals("Effective Java", book.getTitle().toString());
            assertEquals("Programming", book.getGenre().getGenre());
            assertEquals(1, book.getAuthors().size());
        }
    }
}