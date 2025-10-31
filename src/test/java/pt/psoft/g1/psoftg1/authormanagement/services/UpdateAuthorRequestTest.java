package pt.psoft.g1.psoftg1.authormanagement.services;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.*;

class UpdateAuthorRequestTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void constructor_shouldInitializeAllFieldsCorrectly() {
            MockMultipartFile photo = new MockMultipartFile("photo", "image.jpg", "image/jpeg", "img".getBytes());
            UpdateAuthorRequest request = new UpdateAuthorRequest("A detailed bio", "John Doe", photo, "photoUri123");

            assertEquals("A detailed bio", request.getBio());
            assertEquals("John Doe", request.getName());
            assertEquals(photo, request.getPhoto());
            assertEquals("photoUri123", request.getPhotoURI());
        }

        @Test
        void setters_shouldModifyFieldsCorrectly() {
            UpdateAuthorRequest request = new UpdateAuthorRequest();
            MockMultipartFile file = new MockMultipartFile("file", "pic.jpg", "image/jpeg", "data".getBytes());

            request.setName("Jane Smith");
            request.setBio("Updated biography");
            request.setPhoto(file);
            request.setPhotoURI("newUri");

            assertEquals("Jane Smith", request.getName());
            assertEquals("Updated biography", request.getBio());
            assertEquals(file, request.getPhoto());
            assertEquals("newUri", request.getPhotoURI());
        }

        @Test
        void equalsAndHashCode_shouldWorkForSameValues() {
            MockMultipartFile photo = new MockMultipartFile("photo", "same.jpg", "image/jpeg", "data".getBytes());
            UpdateAuthorRequest req1 = new UpdateAuthorRequest("Bio", "Alice", photo, "uri");
            UpdateAuthorRequest req2 = new UpdateAuthorRequest("Bio", "Alice", photo, "uri");

            assertEquals(req1, req2);
            assertEquals(req1.hashCode(), req2.hashCode());
        }

        @Test
        void equalsAndHashCode_shouldDifferForDifferentValues() {
            UpdateAuthorRequest req1 = new UpdateAuthorRequest("Bio1", "Bob", null, "uri1");
            UpdateAuthorRequest req2 = new UpdateAuthorRequest("Bio2", "Bob", null, "uri2");

            assertNotEquals(req1, req2);
            assertNotEquals(req1.hashCode(), req2.hashCode());
        }

        @Test
        void toString_shouldContainFieldValues() {
            UpdateAuthorRequest request = new UpdateAuthorRequest("Short bio", "Chris", null, "uriXYZ");
            String result = request.toString();

            assertTrue(result.contains("Short bio"));
            assertTrue(result.contains("Chris"));
            assertTrue(result.contains("uriXYZ"));
        }

        @Test
        void shouldHandleNullPhotoAndPhotoURIGracefully() {
            UpdateAuthorRequest request = new UpdateAuthorRequest("Bio example", "Tom", null, null);

            assertNull(request.getPhoto());
            assertNull(request.getPhotoURI());
            assertEquals("Bio example", request.getBio());
            assertEquals("Tom", request.getName());
        }
    }
}