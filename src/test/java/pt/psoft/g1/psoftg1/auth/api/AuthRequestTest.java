package pt.psoft.g1.psoftg1.auth.api;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthRequestTest {

    @Nested
    class OpaqueBoxTests {

        @Test
        void constructor_ShouldInitializeFieldsCorrectly() {
            AuthRequest request = new AuthRequest("user@example.com", "StrongP@ss1");

            assertEquals("user@example.com", request.getUsername());
            assertEquals("StrongP@ss1", request.getPassword());
        }

        @Test
        void settersAndGetters_ShouldWorkCorrectly() {
            AuthRequest request = new AuthRequest();
            request.setUsername("test@example.com");
            request.setPassword("MyP@ssword123");

            assertEquals("test@example.com", request.getUsername());
            assertEquals("MyP@ssword123", request.getPassword());
        }

        @Test
        void noArgsConstructor_ShouldInitializeToNull() {
            AuthRequest request = new AuthRequest();

            assertNull(request.getUsername());
            assertNull(request.getPassword());
        }

        @Test
        void allArgsConstructor_ShouldSetValuesCorrectly() {
            AuthRequest request = new AuthRequest("john@example.com", "Pass1234$");

            assertNotNull(request);
            assertEquals("john@example.com", request.getUsername());
            assertEquals("Pass1234$", request.getPassword());
        }

    }
}