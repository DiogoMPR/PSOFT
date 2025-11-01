package pt.psoft.g1.psoftg1.usermanagement.model;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LibrarianTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Tests that a {@link Librarian} instance is correctly created
         * when provided with valid username and password.
         *
         * <p>Verifies that:
         * <ul>
         *   <li>The username matches the provided value.</li>
         *   <li>The librarian is enabled by default.</li>
         *   <li>No authorities are assigned by the base constructor.</li>
         * </ul>
         */
        @Test
        void shouldCreateLibrarianWithValidCredentials() {
            Librarian librarian = new Librarian("lib@example.com", "Valid123!");

            assertEquals("lib@example.com", librarian.getUsername(), "Username should match the provided value");
            assertTrue(librarian.isEnabled(), "Librarian should be enabled by default");
            assertTrue(librarian.getAuthorities().isEmpty(), "Base constructor should not assign authorities automatically");
        }

        /**
         * Tests that the {@link Librarian#newLibrarian(String, String, String)} factory method
         * correctly assigns username, password, name, and role.
         *
         * <p>Verifies that:
         * <ul>
         *   <li>The username and name fields are set correctly.</li>
         *   <li>The role list contains one authority (LIBRARIAN).</li>
         * </ul>
         */
        @Test
        void shouldCreateLibrarianUsingFactoryMethod() {
            Librarian librarian = Librarian.newLibrarian("lib@example.com", "Secure123!", "John Doe");

            assertEquals("lib@example.com", librarian.getUsername(), "Username should match provided value");
            assertEquals("John Doe", librarian.getName().toString(), "Name should match provided value");
            assertEquals(1, librarian.getAuthorities().size(), "Should have exactly one authority");
            assertEquals(Role.LIBRARIAN,
                    librarian.getAuthorities().iterator().next().getAuthority(),
                    "Authority should be LIBRARIAN");
        }

        /**
         * Tests that the password is encoded when a plain text password is provided.
         */
        @Test
        void shouldEncodePasswordWhenPlainTextIsGiven() {
            Librarian librarian = new Librarian("lib@example.com", "Plain123!");
            String encodedPassword = librarian.getPassword();

            assertNotEquals("Plain123!", encodedPassword, "Password should be stored in encoded form");
            assertTrue(encodedPassword.startsWith("$2"), "Encoded password should use BCrypt format");
        }

        /**
         * Tests that passing a pre-encoded BCrypt password does not re-encode it.
         */
        @Test
        void shouldNotReencodePasswordIfAlreadyEncoded() {
            String bcryptPassword = "$2a$10$abcdefghabcdefghabcdefghabcdefghabcdefghabcdefghi";
            Librarian librarian = new Librarian("lib@example.com", bcryptPassword);

            assertEquals(bcryptPassword, librarian.getPassword(), "Password should not be re-encoded if already hashed");
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {

        /**
         * Tests that the protected no-arg constructor initializes all internal fields to null or default values.
         */
        @Test
        void shouldInitializeFieldsToNullWithProtectedConstructor() {
            Librarian librarian = new Librarian();

            assertNull(librarian.getId(), "ID should be null initially");
            assertNull(librarian.getUsername(), "Username should be null initially");
            assertNull(librarian.getPassword(), "Password should be null initially");
            assertTrue(librarian.getAuthorities().isEmpty(), "Authorities should be empty by default");
        }

        /**
         * Tests that the factory method internally assigns the librarian role only once.
         */
        @Test
        void shouldAssignOnlyOneLibrarianRole() {
            Librarian librarian = Librarian.newLibrarian("lib@example.com", "Pass123!", "Jane Doe");

            long librarianRoles = librarian.getAuthorities().stream()
                    .filter(a -> a.getAuthority().equals(Role.LIBRARIAN))
                    .count();

            assertEquals(1, librarianRoles, "Librarian role should be assigned exactly once");
        }

        /**
         * Tests that {@link Librarian#newLibrarian(String, String, String)} internally sets the name field
         * by wrapping it into a {@link pt.psoft.g1.psoftg1.shared.model.Name} object.
         */
        @Test
        void shouldWrapNameInNameObject() {
            Librarian librarian = Librarian.newLibrarian("lib@example.com", "Pass123!", "Alice Johnson");

            assertNotNull(librarian.getName(), "Name should be initialized");
            assertEquals("Alice Johnson", librarian.getName().toString(), "Name should match the provided input");
        }
    }
}