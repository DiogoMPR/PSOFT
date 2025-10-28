package pt.psoft.g1.psoftg1.readermanagement.api;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

/**
 * Unit tests for {@link TestBody}.
 * <p>
 * These opaque-box tests validate the external behavior of the {@code TestBody} class,
 * focusing on its public API (getters, setters, equals, hashCode, and toString)
 * without considering the internal implementation details or Lombok code generation.
 * </p>
 */
class TestBodyTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Ensures that the default constructor initializes all fields as null.
         */
        @Test
        void shouldInitializeFieldsAsNullByDefault() {
            TestBody testBody = new TestBody();

            assertNull(testBody.getFullName(), "Expected fullName to be null by default");
            assertNull(testBody.getPhoto(), "Expected photo to be null by default");
            assertNull(testBody.getAges(), "Expected ages list to be null by default");
        }

        /**
         * Verifies that the fullName field can be set and retrieved correctly.
         */
        @Test
        void shouldSetAndGetFullNameCorrectly() {
            TestBody testBody = new TestBody();
            testBody.setFullName("Alice Johnson");

            assertEquals("Alice Johnson", testBody.getFullName(),
                    "Expected getter to return the name previously set");
        }

        /**
         * Ensures that a MultipartFile mock can be assigned and retrieved.
         */
        @Test
        void shouldSetAndGetPhotoCorrectly() {
            TestBody testBody = new TestBody();
            MultipartFile mockFile = mock(MultipartFile.class);

            testBody.setPhoto(mockFile);

            assertEquals(mockFile, testBody.getPhoto(),
                    "Expected getter to return the same MultipartFile instance");
        }

        /**
         * Ensures that the ages list can be set and retrieved properly.
         */
        @Test
        void shouldSetAndGetAgesListCorrectly() {
            TestBody testBody = new TestBody();
            List<Long> ages = List.of(20L, 25L, 30L);

            testBody.setAges(ages);

            assertEquals(ages, testBody.getAges(),
                    "Expected ages list to match the one set");
            assertEquals(3, testBody.getAges().size(),
                    "Expected ages list to have 3 elements");
        }

        /**
         * Ensures that equals() and hashCode() behave consistently.
         */
        @Test
        void shouldBeEqualWhenFieldsMatch() {
            MultipartFile mockFile = mock(MultipartFile.class);
            List<Long> ages = List.of(18L, 22L);

            TestBody t1 = new TestBody();
            t1.setFullName("John Doe");
            t1.setPhoto(mockFile);
            t1.setAges(ages);

            TestBody t2 = new TestBody();
            t2.setFullName("John Doe");
            t2.setPhoto(mockFile);
            t2.setAges(ages);

            assertEquals(t1, t2, "Expected objects with identical fields to be equal");
            assertEquals(t1.hashCode(), t2.hashCode(),
                    "Expected equal objects to produce identical hash codes");
        }

        /**
         * Ensures that unequal fields result in inequality.
         */
        @Test
        void shouldNotBeEqualWhenFieldsDiffer() {
            TestBody t1 = new TestBody();
            t1.setFullName("Alice");

            TestBody t2 = new TestBody();
            t2.setFullName("Bob");

            assertNotEquals(t1, t2, "Expected different names to make objects unequal");
        }


        /**
         * Ensures that toString() includes the class name and relevant fields.
         */
        @Test
        void shouldIncludeFieldsInToString() {
            TestBody testBody = new TestBody();
            testBody.setFullName("Eve");
            testBody.setAges(List.of(25L, 30L));

            String result = testBody.toString();

            assertTrue(result.contains("Eve"), "Expected toString() to include fullName");
            assertTrue(result.contains("ages"), "Expected toString() to include field names");
        }

        /**
         * Ensures that null fields do not cause exceptions in toString().
         */

        @Test
        void shouldHandleNullValuesGracefullyInToString() {
            TestBody testBody = new TestBody();

            assertDoesNotThrow(() -> testBody.toString(),
                    "Expected toString() to handle null fields gracefully");
        }
    }
}