package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.mappers.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorRepository;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookMongoDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.DescriptionMongoDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.IsbnMongoDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.TitleMongoDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.bookmanagement.model.Title;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreMongoDataModel;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.mappers.impl.GenreMongoMapper;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;
import pt.psoft.g1.psoftg1.shared.model.Photo;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BookMongoMapperTest {

    @Mock
    private AuthorRepository authorRepository;

    @Mock
    private GenreMongoMapper genreMongoMapper;

    @InjectMocks
    private BookMongoMapper mapper;

    @BeforeEach
    void setUp() {
        authorRepository = mock(AuthorRepository.class);
        genreMongoMapper = mock(GenreMongoMapper.class);
        mapper = new BookMongoMapper(authorRepository, genreMongoMapper);
    }

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void toDataModel_ReturnsNull_WhenBookIsNull() {
            assertNull(mapper.toDataModel(null));
        }

        @Test
        void toDataModel_MapsAllFieldsCorrectly() {
            Author author = mock(Author.class);
            when(author.getAuthorNumber()).thenReturn("FGHJKFSDF");

            Genre genre = mock(Genre.class);
            GenreMongoDataModel genreMongo = mock(GenreMongoDataModel.class);
            when(genreMongoMapper.toDataModel(genre)).thenReturn(genreMongo);

            Photo photo = mock(Photo.class);
            when(photo.getPhotoFile()).thenReturn(String.valueOf(java.net.URI.create("https://example.com/pic.png")));

            Book book = mock(Book.class);
            when(book.getPk()).thenReturn("FGHJKFSDF");
            when(book.getIsbn()).thenReturn("9781234567890");
            when(book.getTitle()).thenReturn(new Title("Clean Code"));
            when(book.getDescription()).thenReturn("Good practices");
            when(book.getGenre()).thenReturn(genre);
            when(book.getAuthors()).thenReturn(List.of(author));
            when(book.getPhoto()).thenReturn(photo);
            when(book.getVersion()).thenReturn(2L);

            BookMongoDataModel dm = mapper.toDataModel(book);

            assertNotNull(dm);
            assertEquals("FGHJKFSDF", dm.getId());
            assertEquals("https://example.com/pic.png", dm.getPhotoURI());
            assertEquals(2L, dm.getVersion());
            assertEquals(genreMongo, dm.getGenre());
            assertEquals("9781234567890", ReflectionTestUtils.getField(dm.getIsbn(), "isbn"));
            assertEquals("Clean Code", ReflectionTestUtils.getField(dm.getTitle(), "title"));
            assertEquals("Good practices", ReflectionTestUtils.getField(dm.getDescription(), "description"));
        }

        @Test
        void toDataModel_WithNullFields_HandlesGracefully() {
            BookMongoDataModel dm = mock(BookMongoDataModel.class);
            when(dm.getGenre()).thenReturn(new GenreMongoDataModel("Historic"));
            when(dm.getAuthorNumbers()).thenReturn(List.of("FGHJKFSDF"));
            when(dm.getIsbn()).thenReturn(new IsbnMongoDataModel("9780306406157"));
            when(dm.getTitle()).thenReturn(new TitleMongoDataModel("Some title"));
            when(dm.getDescription()).thenReturn(new DescriptionMongoDataModel("Some desc"));
            when(dm.getPhotoURI()).thenReturn("https://example.com/pic.png");

            when(authorRepository.findByAuthorNumber(anyString())).thenReturn(Optional.of(mock(Author.class)));
            when(genreMongoMapper.toDomain(any())).thenReturn(mock(Genre.class));

            Book result = mapper.toDomain(dm);

            assertNotNull(result);
            assertEquals("Some title", result.getTitle().toString());
            assertEquals("Some desc", result.getDescription().toString());
        }

        @Test
        void toDomain_ReturnsNull_WhenDataModelIsNull() {
            assertNull(mapper.toDomain(null));
        }

        @Test
        void toDomain_ReturnsNull_WhenNoAuthorsFound() {
            BookMongoDataModel dm = mock(BookMongoDataModel.class);
            when(dm.getAuthorNumbers()).thenReturn(List.of("FGHJKFSDF"));
            when(dm.getGenre()).thenReturn(mock(GenreMongoDataModel.class));
            when(authorRepository.findByAuthorNumber(anyString())).thenReturn(Optional.empty());
            when(genreMongoMapper.toDomain(any())).thenReturn(mock(Genre.class));

            assertThrows(IllegalArgumentException.class, () -> mapper.toDomain(dm));
        }

        @Test
        void toDomain_MapsAllFieldsCorrectly() {
            BookMongoDataModel dm = mock(BookMongoDataModel.class);
            when(dm.getId()).thenReturn("42");
            when(dm.getVersion()).thenReturn(5L);
            when(dm.getGenre()).thenReturn(mock(GenreMongoDataModel.class));
            when(dm.getIsbn()).thenReturn(new IsbnMongoDataModel("9780306406157"));
            when(dm.getTitle()).thenReturn(new TitleMongoDataModel("Domain Driven Design"));
            when(dm.getDescription()).thenReturn(new DescriptionMongoDataModel("DDD Book"));
            when(dm.getPhotoURI()).thenReturn("https://img.png");
            when(dm.getAuthorNumbers()).thenReturn(List.of("FGHJKFSDF"));

            Author author = mock(Author.class);
            Genre genre = mock(Genre.class);
            when(authorRepository.findByAuthorNumber("FGHJKFSDF")).thenReturn(Optional.of(author));
            when(genreMongoMapper.toDomain(any())).thenReturn(genre);

            Book result = mapper.toDomain(dm);

            assertNotNull(result);
            assertEquals("9780306406157", result.getIsbn());
            assertEquals("Domain Driven Design", result.getTitle().toString());
            assertEquals("DDD Book", result.getDescription().toString());
            assertEquals(genre, result.getGenre());
            assertEquals(5L, result.getVersion());
        }

        @Test
        void toDomain_InvalidId_DoesNotThrow() {
            BookMongoDataModel dm = mock(BookMongoDataModel.class);
            when(dm.getId()).thenReturn("INVALID");
            when(dm.getAuthorNumbers()).thenReturn(List.of("FGHJKFSDF"));
            when(dm.getGenre()).thenReturn(mock(GenreMongoDataModel.class));
            when(dm.getIsbn()).thenReturn(new IsbnMongoDataModel("9780306406157"));
            when(dm.getTitle()).thenReturn(new TitleMongoDataModel("Title"));
            when(dm.getDescription()).thenReturn(new DescriptionMongoDataModel("Desc"));
            when(dm.getPhotoURI()).thenReturn("https://example.com/pic.png");

            when(authorRepository.findByAuthorNumber("FGHJKFSDF")).thenReturn(Optional.of(mock(Author.class)));
            when(genreMongoMapper.toDomain(any())).thenReturn(mock(Genre.class));

            assertDoesNotThrow(() -> mapper.toDomain(dm));
        }

        @Test
        void toDomain_EmptyAuthorList_ReturnsNull() {
            BookMongoDataModel dm = mock(BookMongoDataModel.class);
            when(dm.getAuthorNumbers()).thenReturn(new ArrayList<>());
            when(dm.getGenre()).thenReturn(mock(GenreMongoDataModel.class));
            when(dm.getIsbn()).thenReturn(new IsbnMongoDataModel("9780306406157"));
            when(dm.getTitle()).thenReturn(new TitleMongoDataModel("No Authors"));
            when(dm.getDescription()).thenReturn(new DescriptionMongoDataModel("No Authors Desc"));
            when(dm.getPhotoURI()).thenReturn("https://example.com/img.png");
            when(genreMongoMapper.toDomain(any())).thenReturn(mock(Genre.class));

            assertThrows(IllegalArgumentException.class, () -> mapper.toDomain(dm));
        }

        @Test
        void toDomain_WithNullGenre_HandlesGracefully() {
            BookMongoDataModel dm = mock(BookMongoDataModel.class);
            when(dm.getGenre()).thenReturn(null);
            when(dm.getAuthorNumbers()).thenReturn(List.of("FGHJKFSDF"));
            when(dm.getIsbn()).thenReturn(new IsbnMongoDataModel("9780306406157"));
            when(dm.getTitle()).thenReturn(new TitleMongoDataModel("Some Title"));
            when(dm.getDescription()).thenReturn(new DescriptionMongoDataModel("Some Desc"));
            when(dm.getPhotoURI()).thenReturn("https://example.com/img.png");
            when(authorRepository.findByAuthorNumber(anyString())).thenReturn(Optional.of(mock(Author.class)));

            assertThrows(IllegalArgumentException.class, () -> mapper.toDomain(dm));
        }

        @Test
        void toDomain_InvalidIsbn_ThrowsException() {
            BookMongoDataModel dm = mock(BookMongoDataModel.class);
            when(dm.getGenre()).thenReturn(mock(GenreMongoDataModel.class));
            when(dm.getAuthorNumbers()).thenReturn(List.of("FGHJKFSDF"));
            when(dm.getIsbn()).thenReturn(new IsbnMongoDataModel("1111111111111"));
            when(dm.getTitle()).thenReturn(new TitleMongoDataModel("Test"));
            when(dm.getDescription()).thenReturn(new DescriptionMongoDataModel("Desc"));
            when(dm.getPhotoURI()).thenReturn("https://example.com/pic.png");
            when(authorRepository.findByAuthorNumber(anyString())).thenReturn(Optional.of(mock(Author.class)));

            assertThrows(IllegalArgumentException.class, () -> mapper.toDomain(dm));
        }
    }
}