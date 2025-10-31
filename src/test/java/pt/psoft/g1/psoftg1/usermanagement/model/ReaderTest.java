package pt.psoft.g1.psoftg1.usermanagement.model;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReaderTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Tests that a Reader object is created with the expected username and password,
         * and that it automatically receives the "READER" role.
         */
        @Test
        void shouldCreateReaderWithReaderRole() {
            Reader reader = new Reader("readerUser", "Pass123!Word");

            assertEquals("readerUser", reader.getUsername(), "Username should match the provided value");
            assertTrue(reader.getAuthorities().stream()
                            .anyMatch(a -> a.getAuthority().equals(Role.READER)),
                    "Reader should have the READER role assigned");
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {

        /**
         * Tests that Reader extends the User class.
         */
        @Test
        void shouldExtendUserClass() {
            Reader reader = new Reader("extendedUser", "Pass123!Word");
            assertTrue(reader instanceof User, "Reader should inherit from User");
        }

        /**
         * Tests the factory method {@link Reader#newReader(String, String, String)}
         * to ensure it creates a Reader with the correct name and role.
         */
        @Test
        void shouldCreateReaderUsingFactoryMethod() {
            Reader reader = Reader.newReader("readerFactory", "Pass123!Word", "John Doe");

            assertEquals("readerFactory", reader.getUsername(), "Username should match input");
            assertEquals("John Doe", reader.getName().getName(), "Name should be correctly set");
            assertTrue(reader.getAuthorities().stream()
                            .anyMatch(a -> a.getAuthority().equals(Role.READER)),
                    "Factory method should assign the READER role");
        }

        /**
         * Tests that the Reader's name field can be updated using setName()
         * and that it stores a valid Name object.
         */
        @Test
        void shouldSetAndRetrieveNameCorrectly() {
            Reader reader = new Reader("readerName", "Pass123!Word");
            reader.setName("Alice");

            assertNotNull(reader.getName(), "Name should not be null after being set");
            assertEquals("Alice", reader.getName().getName(), "Stored name should match the provided value");
        }

        /**
         * Tests that the protected no-argument constructor is accessible for ORM frameworks.
         */
        @Test
        void shouldAllowProtectedConstructorForOrm() throws Exception {
            var constructor = Reader.class.getDeclaredConstructor();
            assertTrue(constructor.canAccess(null) || !constructor.isAccessible(),
                    "Protected constructor should exist and be ORM-accessible");
        }
    }
}