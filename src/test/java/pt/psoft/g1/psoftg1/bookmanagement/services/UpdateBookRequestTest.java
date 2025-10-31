package pt.psoft.g1.psoftg1.bookmanagement.services;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.web.multipart.MultipartFile;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class UpdateBookRequestTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void shouldInitializeFieldsUsingAllArgsConstructor() {
            List<String> authors = List.of("A1", "A2");
            UpdateBookRequest dto = new UpdateBookRequest("ISBN001", "Clean Code", "Programming", authors, "A great book");

            assertEquals("ISBN001", dto.getIsbn());
            assertEquals("Clean Code", dto.getTitle());
            assertEquals("Programming", dto.getGenre());
            assertEquals("A great book", dto.getDescription());
            assertEquals(authors, dto.getAuthors());
        }

        @Test
        void shouldSetAndGetAllFieldsUsingSettersAndGetters() {
            UpdateBookRequest dto = new UpdateBookRequest();

            dto.setIsbn("ISBN002");
            dto.setDescription("Another great book");
            dto.setPhotoURI("photo.png");
            MultipartFile photo = mock(MultipartFile.class);
            dto.setPhoto(photo);

            Genre genre = mock(Genre.class);
            dto.setGenreObj(genre);

            List<Author> authorObjs = List.of(mock(Author.class));
            dto.setAuthorObjList(authorObjs);

            assertEquals("ISBN002", dto.getIsbn());
            assertEquals("Another great book", dto.getDescription());
            assertEquals("photo.png", dto.getPhotoURI());
            assertEquals(photo, dto.getPhoto());
            assertEquals(genre, dto.getGenreObj());
            assertEquals(authorObjs, dto.getAuthorObjList());
        }

        @Test
        void shouldVerifyEqualsAndHashCode() {
            List<String> authors = List.of("A1");
            UpdateBookRequest dto1 = new UpdateBookRequest("ISBN100", "Book A", "Genre A", authors, "Desc");
            UpdateBookRequest dto2 = new UpdateBookRequest("ISBN100", "Book A", "Genre A", authors, "Desc");
            UpdateBookRequest dto3 = new UpdateBookRequest("ISBN200", "Book B", "Genre B", List.of("A2"), "Another Desc");

            assertEquals(dto1, dto2);
            assertEquals(dto1.hashCode(), dto2.hashCode());
            assertNotEquals(dto1, dto3);
            assertNotEquals(dto1.hashCode(), dto3.hashCode());
        }

        @Test
        void shouldProduceReadableToStringOutput() {
            UpdateBookRequest dto = new UpdateBookRequest("ISBN999", "Title X", "Drama", List.of("AuthX"), "Nice");
            String result = dto.toString();

            assertTrue(result.contains("ISBN999"));
            assertTrue(result.contains("Title X"));
            assertTrue(result.contains("Drama"));
        }

        @Test
        void shouldHandleNullFieldsGracefully() {
            UpdateBookRequest dto = new UpdateBookRequest();
            dto.setPhotoURI(null);
            dto.setPhoto(null);
            dto.setGenreObj(null);

            assertNull(dto.getPhotoURI());
            assertNull(dto.getPhoto());
            assertNull(dto.getGenreObj());
        }

        @Test
        void shouldNotBeEqualToDifferentTypeOrNull() {
            UpdateBookRequest dto = new UpdateBookRequest("ISBN300", "Book X", "Tech", List.of("A3"), "Description");
            assertNotEquals(dto, null);
            assertNotEquals(dto, "SomeString");
        }
    }
}