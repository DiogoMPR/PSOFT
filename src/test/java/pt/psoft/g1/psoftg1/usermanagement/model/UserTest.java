package pt.psoft.g1.psoftg1.usermanagement.model;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Tests that a {@link User} instance is correctly created
         * when provided with valid username and password.
         *
         * <p>Verifies that:
         * <ul>
         *   <li>The username matches the provided value.</li>
         *   <li>The password is stored as a BCrypt hash (not plain text).</li>
         *   <li>The user is enabled by default.</li>
         * </ul>
         */
        @Test
        void shouldCreateUserWithValidUsernameAndPassword() {
            User user = new User("test@example.com", "Password123");

            assertEquals("test@example.com", user.getUsername(), "Username should match the one provided");
            assertTrue(user.isEnabled(), "User should be enabled by default");
            assertTrue(user.getPassword().startsWith("$2"), "Password should be stored as a BCrypt hash");
        }

        /**
         * Tests that setting a BCrypt-encoded password directly does not re-encode it.
         *
         * <p>This ensures that passwords already hashed are preserved as-is.</p>
         */
        @Test
        void shouldAcceptAlreadyEncodedPasswordWithoutReEncoding() {
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
            String encoded = encoder.encode("MySecret");

            User user = new User("encoded@example.com", encoded);

            assertEquals(encoded, user.getPassword(), "Already encoded password should remain unchanged");
        }

        /**
         * Tests that setting a {@code null} password throws an exception.
         *
         * <p>This ensures that password validation prevents null assignments.</p>
         */
        @Test
        void shouldThrowExceptionWhenPasswordIsNull() {
            assertThrows(IllegalArgumentException.class,
                    () -> new User("user@example.com", null),
                    "Constructor should reject null passwords");
        }

        /**
         * Tests that {@link User#newUser(String, String, String)} factory method
         * correctly initializes username, password, and name fields.
         */
        @Test
        void shouldCreateUserUsingFactoryMethodWithName() {
            User user = User.newUser("factory@example.com", "Pass123!Word", "John Doe");

            assertEquals("factory@example.com", user.getUsername());
            assertEquals("John Doe", user.getName().getName(), "Name should match provided value");
            assertTrue(user.getPassword().startsWith("$2"), "Password should be encrypted");
        }

        /**
         * Tests that {@link User#newUser(String, String, String, String)} factory method
         * correctly assigns the role to the user.
         */
        @Test
        void shouldCreateUserWithRoleUsingFactoryMethod() {
            User user = User.newUser("roleuser@example.com", "Pass123!Word", "Alice", "ADMIN");

            assertEquals("roleuser@example.com", user.getUsername());
            assertEquals("Alice", user.getName().getName());
            assertTrue(user.getAuthorities().stream().anyMatch(r -> r.getAuthority().equals("ADMIN")),
                    "User should contain the ADMIN role");
        }

        /**
         * Tests that all account status checks return true when the user is enabled.
         */
        @Test
        void shouldReturnTrueForAllAccountStatusChecksWhenEnabled() {
            User user = new User("active@example.com", "Secret123");
            user.setEnabled(true);

            assertTrue(user.isAccountNonExpired());
            assertTrue(user.isAccountNonLocked());
            assertTrue(user.isCredentialsNonExpired());
        }

        /**
         * Tests that account status checks return false when the user is disabled.
         */
        @Test
        void shouldReturnFalseForAllAccountStatusChecksWhenDisabled() {
            User user = new User("inactive@example.com", "Secret123");
            user.setEnabled(false);

            assertFalse(user.isAccountNonExpired());
            assertFalse(user.isAccountNonLocked());
            assertFalse(user.isCredentialsNonExpired());
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {

        /**
         * Tests that the no-argument protected constructor leaves all fields uninitialized.
         */
        @Test
        void shouldInitializeFieldsToNullWithDefaultConstructor() {
            User user = new User();

            assertNull(user.getId(), "ID should be null");
            assertNull(user.getUsername(), "Username should be null");
            assertNull(user.getPassword(), "Password should be null");
            assertNull(user.getCreatedAt(), "CreatedAt should be null");
            assertNull(user.getModifiedAt(), "ModifiedAt should be null");
            assertTrue(user.getAuthorities().isEmpty(), "Authorities should be empty by default");
        }

        @Test
        void shouldSetNameUsingStringValue() {
            User user = new User("john@example.com", "Pass123!Word");
            user.setName("John Doe");

            assertEquals("John Doe", user.getName().getName());
        }

        /**
         * Tests that {@link User#addAuthority(Role)} adds a role to the authorities set.
         */
        @Test
        void shouldAddAuthorityToUser() {
            User user = new User("user@example.com", "Pass123!Word");
            Role role = new Role("USER");

            user.addAuthority(role);

            assertTrue(user.getAuthorities().contains(role), "Authorities should contain added role");
        }

        @Test
        void shouldReplaceAuthorities() {
            User user = new User("user@example.com", "Pass123!Word");
            user.addAuthority(new Role("OLD"));

            user.setAuthorities(Set.of(new Role("NEW")));

            assertEquals(1, user.getAuthorities().size());
            assertTrue(user.getAuthorities().stream().anyMatch(r -> r.getAuthority().equals("NEW")));
        }

        /**
         * Tests that {@link User#setPassword(String)} encodes plain text passwords using BCrypt.
         */
        @Test
        void shouldEncodePlainPasswordUsingBCrypt() {
            User user = new User("test@example.com", "Pass123!Word");

            assertTrue(user.getPassword().startsWith("$2"), "Password should be encoded with BCrypt");
            assertTrue(new BCryptPasswordEncoder().matches("Pass123!Word", user.getPassword()),
                    "Encoded password should match original value");
        }

        /**
         * Tests that version, createdAt, and ID can be manually set and retrieved.
         */
        @Test
        void shouldSetAndGetVersionAndTimestampsAndId() {
            User user = new User();
            user.setVersion(5L);
            user.setId("123");
            LocalDateTime now = LocalDateTime.now();
            user.setCreatedAt(now);

            assertEquals(5L, user.getVersion());
            assertEquals("123", user.getId());
            assertEquals(now, user.getCreatedAt());
        }

        /**
         * Tests that {@link User#setEnabled(boolean)} properly toggles enabled state.
         */
        @Test
        void shouldEnableAndDisableUser() {
            User user = new User("enabled@example.com", "Pass123!Word");

            user.setEnabled(false);
            assertFalse(user.isEnabled());

            user.setEnabled(true);
            assertTrue(user.isEnabled());
        }
    }
}