package pt.psoft.g1.psoftg1.readermanagement.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link CreateReaderRequest}.
 *
 * <p>
 * These are opaque-box tests that validate only the observable behavior
 * of the class — getters, setters, and object state — without depending
 * on internal implementation details.
 * </p>
 */
class CreateReaderRequestTest {

    private CreateReaderRequest request;

    @BeforeEach
    void setUp() {
        request = new CreateReaderRequest();
    }

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {
        @Test
        void testDefaultValues_AreNullOrFalse() {
            assertNull(request.getUsername());
            assertNull(request.getPassword());
            assertNull(request.getFullName());
            assertNull(request.getBirthDate());
            assertNull(request.getPhoneNumber());
            assertNull(request.getPhoto());
            assertNull(request.getInterestList());
            assertFalse(request.getGdpr());
            assertFalse(request.getMarketing());
            assertFalse(request.getThirdParty());
        }

        @Test
        void testSettersAndGetters_WorkCorrectly() {
            request.setUsername("user@example.com");
            request.setPassword("SecurePass123");
            request.setFullName("John Doe");
            request.setBirthDate("1990-05-21");
            request.setPhoneNumber("+351987654321");

            MockMultipartFile photo = new MockMultipartFile("photo", "pic.jpg", "image/jpeg", new byte[]{1, 2, 3});
            request.setPhoto(photo);

            request.setInterestList(List.of("Sci-Fi", "Fantasy"));

            request.setGdpr(true);
            request.setMarketing(true);
            request.setThirdParty(false);

            assertEquals("user@example.com", request.getUsername());
            assertEquals("SecurePass123", request.getPassword());
            assertEquals("John Doe", request.getFullName());
            assertEquals("1990-05-21", request.getBirthDate());
            assertEquals("+351987654321", request.getPhoneNumber());
            assertEquals(photo, request.getPhoto());
            assertEquals(List.of("Sci-Fi", "Fantasy"), request.getInterestList());
            assertTrue(request.getGdpr());
            assertTrue(request.getMarketing());
            assertFalse(request.getThirdParty());
        }

        @Test
        void testCanToggleBooleanFlags() {
            request.setGdpr(true);
            request.setMarketing(false);
            request.setThirdParty(true);

            assertTrue(request.getGdpr());
            assertFalse(request.getMarketing());
            assertTrue(request.getThirdParty());

            request.setGdpr(false);
            request.setMarketing(true);
            request.setThirdParty(false);

            assertFalse(request.getGdpr());
            assertTrue(request.getMarketing());
            assertFalse(request.getThirdParty());
        }

        @Test
        void testInterestListCanBeUpdated() {
            request.setInterestList(List.of("Mystery"));
            assertEquals(1, request.getInterestList().size());
            assertEquals("Mystery", request.getInterestList().get(0));

            request.setInterestList(List.of("Romance", "Drama"));
            assertEquals(2, request.getInterestList().size());
            assertTrue(request.getInterestList().contains("Drama"));
        }

        @Test
        void testPhotoCanBeAssignedAndRetrieved() {
            MockMultipartFile mockFile = new MockMultipartFile("photo", "reader.png", "image/png", "img".getBytes());
            request.setPhoto(mockFile);
            assertNotNull(request.getPhoto());
            assertEquals("reader.png", request.getPhoto().getOriginalFilename());
        }

        @Test
        void testToStringContainsExpectedFields() {
            request.setUsername("reader@example.com");
            request.setFullName("Jane Reader");

            String str = request.toString();
            assertTrue(str.contains("reader@example.com"));
            assertTrue(str.contains("Jane Reader"));
        }
    }
}