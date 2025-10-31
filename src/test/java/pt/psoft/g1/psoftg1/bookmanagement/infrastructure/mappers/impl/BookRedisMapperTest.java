package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.mappers.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookRedisDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.bookmanagement.model.Title;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;
import pt.psoft.g1.psoftg1.shared.model.Photo;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BookRedisMapperTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void shouldReturnNullWhenBookIsNull() {
            BookRedisMapper mapper = new BookRedisMapper();
            assertNull(mapper.toDataModel(null));
        }

        @Test
        void shouldMapBookWithAllFieldsCorrectly() {
            // Arrange
            Book book = mock(Book.class);
            when(book.getPk()).thenReturn("B001");
            when(book.getIsbn()).thenReturn("9780134685991");
            when(book.getDescription()).thenReturn("A great Java book");
            when(book.getVersion()).thenReturn(2L);

            Title title = mock(Title.class);
            when(title.toString()).thenReturn("Effective Java");
            when(book.getTitle()).thenReturn(title);

            Genre genre = new Genre("Programming");
            when(book.getGenre()).thenReturn(genre);

            Author author = mock(Author.class);
            when(author.getAuthorNumber()).thenReturn("A123");
            when(author.getBio()).thenReturn("Java expert");
            when(author.getVersion()).thenReturn(1L);
            when(author.getName()).thenReturn("Joshua Bloch");
            when(book.getAuthors()).thenReturn(List.of(author));

            Photo photo = mock(Photo.class);
            when(photo.getPhotoFile()).thenReturn("photoUri.png");
            when(book.getPhoto()).thenReturn(photo);

            BookRedisMapper mapper = new BookRedisMapper();

            // Act
            BookRedisDataModel result = mapper.toDataModel(book);

            // Assert
            assertNotNull(result);
            assertEquals("B001", result.getPk());
            assertEquals("9780134685991", result.getIsbn().toString());
            assertEquals("Effective Java", result.getTitle());
            assertEquals("A great Java book", result.getDescription().toString());
            assertEquals("Programming", result.getGenre().getGenre());
            assertEquals(1, result.getAuthors().size());
            assertEquals("Joshua Bloch", result.getAuthors().get(0).getName());
            assertEquals(2L, result.getVersion());
        }

        @Test
        void shouldHandleNullPhotoProperly() {
            Book book = mock(Book.class);
            when(book.getPk()).thenReturn("B002");
            when(book.getIsbn()).thenReturn("9780321356680");
            Title title = mock(Title.class);
            when(title.toString()).thenReturn("Effective Java");
            when(book.getDescription()).thenReturn("Improving design");
            when(book.getGenre()).thenReturn(new Genre("Software"));
            when(book.getAuthors()).thenReturn(List.of());
            when(book.getPhoto()).thenReturn(null);
            when(book.getVersion()).thenReturn(1L);

            BookRedisMapper mapper = new BookRedisMapper();
            BookRedisDataModel result = mapper.toDataModel(book);

            assertNull(result.getPhotoURI());
        }

        @Test
        void shouldHandleBookWithoutAuthors() {
            Book book = mock(Book.class);
            when(book.getPk()).thenReturn("B003");
            when(book.getIsbn()).thenReturn("9780201616224");
            when(book.getDescription()).thenReturn("Classic GoF book");
            when(book.getGenre()).thenReturn(new Genre("Architecture"));
            when(book.getAuthors()).thenReturn(null);
            when(book.getPhoto()).thenReturn(null);
            when(book.getVersion()).thenReturn(3L);

            BookRedisMapper mapper = new BookRedisMapper();
            BookRedisDataModel result = mapper.toDataModel(book);

            assertNotNull(result);
            assertEquals("Architecture", result.getGenre().getGenre());
        }

        @Test
        void shouldHandleBookWithoutGenre() {
            Book book = mock(Book.class);
            when(book.getPk()).thenReturn("B004");
            when(book.getIsbn()).thenReturn("9780132350884");
            Title title = mock(Title.class);
            when(title.toString()).thenReturn("Effective Java");
            when(book.getDescription()).thenReturn("A handbook of Agile craftsmanship");
            when(book.getGenre()).thenReturn(null);
            when(book.getAuthors()).thenReturn(List.of());
            when(book.getPhoto()).thenReturn(null);
            when(book.getVersion()).thenReturn(1L);

            BookRedisMapper mapper = new BookRedisMapper();
            BookRedisDataModel result = mapper.toDataModel(book);

            assertNotNull(result);
            assertNull(result.getGenre());
        }

        @Test
        void shouldThrowWhenConvertingFromRedisToDomain() {
            BookRedisMapper mapper = new BookRedisMapper();
            assertThrows(UnsupportedOperationException.class,
                    () -> mapper.toDomain(mock(BookRedisDataModel.class)));
        }
    }
}