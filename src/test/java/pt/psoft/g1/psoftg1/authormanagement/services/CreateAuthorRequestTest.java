package pt.psoft.g1.psoftg1.authormanagement.services;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.*;

class CreateAuthorRequestTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void constructor_shouldInitializeAllFieldsCorrectly() {
            MockMultipartFile photo = new MockMultipartFile("photo", "test.jpg", "image/jpeg", "imagecontent".getBytes());
            CreateAuthorRequest request = new CreateAuthorRequest("John Doe", "Author bio", photo, "photoUri");

            assertEquals("John Doe", request.getName());
            assertEquals("Author bio", request.getBio());
            assertEquals(photo, request.getPhoto());
            assertEquals("photoUri", request.getPhotoURI());
        }

        @Test
        void setters_shouldModifyFieldsCorrectly() {
            CreateAuthorRequest request = new CreateAuthorRequest();
            MockMultipartFile photo = new MockMultipartFile("file", "file.jpg", "image/jpeg", "abc".getBytes());

            request.setName("Jane Doe");
            request.setBio("A passionate writer");
            request.setPhoto(photo);
            request.setPhotoURI("uri123");

            assertEquals("Jane Doe", request.getName());
            assertEquals("A passionate writer", request.getBio());
            assertEquals(photo, request.getPhoto());
            assertEquals("uri123", request.getPhotoURI());
        }

        @Test
        void equalsAndHashCode_shouldWorkForSameValues() {
            MockMultipartFile photo = new MockMultipartFile("photo", "test.jpg", "image/jpeg", "imagecontent".getBytes());
            CreateAuthorRequest req1 = new CreateAuthorRequest("John", "Bio", photo, "uri");
            CreateAuthorRequest req2 = new CreateAuthorRequest("John", "Bio", photo, "uri");

            assertEquals(req1, req2);
            assertEquals(req1.hashCode(), req2.hashCode());
        }

        @Test
        void equalsAndHashCode_shouldDifferForDifferentValues() {
            CreateAuthorRequest req1 = new CreateAuthorRequest("John", "Bio1", null, "uri1");
            CreateAuthorRequest req2 = new CreateAuthorRequest("John", "Bio2", null, "uri2");

            assertNotEquals(req1, req2);
            assertNotEquals(req1.hashCode(), req2.hashCode());
        }

        @Test
        void toString_shouldContainFieldValues() {
            CreateAuthorRequest request = new CreateAuthorRequest("Alice", "Writer", null, "uri123");
            String result = request.toString();

            assertTrue(result.contains("Alice"));
            assertTrue(result.contains("Writer"));
            assertTrue(result.contains("uri123"));
        }

        @Test
        void shouldHandleNullPhotoAndPhotoURIGracefully() {
            CreateAuthorRequest request = new CreateAuthorRequest("Tom", "Biography", null, null);

            assertNull(request.getPhoto());
            assertNull(request.getPhotoURI());
            assertEquals("Tom", request.getName());
            assertEquals("Biography", request.getBio());
        }
    }
}