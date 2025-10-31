package pt.psoft.g1.psoftg1.bookmanagement.services;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class CreateBookRequestTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {
        @Test
        void shouldSetAndGetAllFields() {
            CreateBookRequest request = new CreateBookRequest();
            MultipartFile photo = mock(MultipartFile.class);

            request.setDescription("A great story");
            request.setPhoto(photo);
            request.setPhotoURI("http://example.com/book.jpg");
            request.setAuthors(List.of("A1", "A2"));

            assertEquals("A great story", request.getDescription());
            assertEquals(photo, request.getPhoto());
            assertEquals("http://example.com/book.jpg", request.getPhotoURI());
            assertEquals(List.of("A1", "A2"), request.getAuthors());
        }

        @Test
        void shouldAllowNullPhotoAndUri() {
            CreateBookRequest request = new CreateBookRequest();
            request.setPhoto(null);
            request.setPhotoURI(null);

            assertNull(request.getPhoto());
            assertNull(request.getPhotoURI());
        }

        @Test
        void shouldHandleEmptyAuthors() {
            CreateBookRequest request = new CreateBookRequest();
            request.setAuthors(new ArrayList<>());

            assertNotNull(request.getAuthors());
            assertTrue(request.getAuthors().isEmpty());
        }

        @Test
        void shouldTestLombokGeneratedMethods() {
            MultipartFile photo = mock(MultipartFile.class);

            CreateBookRequest request1 = new CreateBookRequest();
            request1.setDescription("Desc1");
            request1.setPhoto(photo);
            request1.setPhotoURI("URI1");
            request1.setAuthors(List.of("A1"));

            CreateBookRequest request2 = new CreateBookRequest();
            request2.setDescription("Desc1");
            request2.setPhoto(photo);
            request2.setPhotoURI("URI1");
            request2.setAuthors(List.of("A1"));

            // equals & hashCode
            assertEquals(request1, request2);
            assertEquals(request1.hashCode(), request2.hashCode());

            // toString contains field data
            String toString = request1.toString();
            assertTrue(toString.contains("Desc1"));
            assertTrue(toString.contains("URI1"));
        }

        @Test
        void shouldNotEqualDifferentTypeOrNull() {
            CreateBookRequest request = new CreateBookRequest();
            assertNotEquals(request, null);
            assertNotEquals(request, "string");
        }

        @Test
        void shouldUseAllArgsConstructor() {
            MultipartFile photo = mock(MultipartFile.class);
            List<String> authors = List.of("A1", "A2");

            CreateBookRequest request = new CreateBookRequest();
            request.setDescription("desc");
            request.setPhoto(photo);
            request.setPhotoURI("uri");
            request.setAuthors(authors);

            assertEquals("desc", request.getDescription());
            assertEquals(photo, request.getPhoto());
            assertEquals("uri", request.getPhotoURI());
            assertEquals(authors, request.getAuthors());
        }

        @Test
        void shouldInstantiateWithNoArgsConstructor() {
            CreateBookRequest request = new CreateBookRequest();
            assertNull(request.getPhoto());
            assertNull(request.getPhotoURI());
            assertNull(request.getDescription());
        }

        @Test
        void shouldMutateFieldsAfterInitialization() {
            CreateBookRequest request = new CreateBookRequest();
            MultipartFile file = mock(MultipartFile.class);

            request.setPhoto(file);
            request.setPhotoURI("uri");
            request.setDescription("text");
            request.setAuthors(List.of("A5"));

            assertEquals(file, request.getPhoto());
            assertEquals("uri", request.getPhotoURI());
            assertEquals("text", request.getDescription());
            assertEquals(List.of("A5"), request.getAuthors());
        }
    }
}