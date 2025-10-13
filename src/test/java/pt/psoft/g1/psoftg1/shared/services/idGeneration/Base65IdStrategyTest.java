package pt.psoft.g1.psoftg1.shared.services.idGeneration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test suite for {@link Base65IdStrategy}.
 * <p>
 * This class performs <b>Functional Opaque-Box Tests</b> — meaning tests focus on
 * verifying the observable behavior of the class under test (SUT),
 * without considering its internal implementation details.
 * </p>
 *
 * <p><b>SUT (System Under Test):</b> {@link Base65IdStrategy}</p>
 */
class Base65IdStrategyTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.

    @Nested
    class OpaqueBoxTests {

        /**
         * Tests that {@link Base65IdStrategy#generateId()} returns a valid Base65 string.
         * <p>
         * This test verifies the following aspects:
         * <ul>
         *   <li>The generated ID is not {@code null}.</li>
         *   <li>The generated ID has exactly 6 characters.</li>
         *   <li>The generated ID contains only valid Base65 characters:
         *       {@code [A-Za-z0-9_.-]}</li>
         * </ul>
         * </p>
         *
         * <p><b>Type:</b> Functional Opaque-Box Test</p>
         * <p><b>Expected Result:</b> The method must produce a non-null, 6-character string
         * that matches the allowed Base65 pattern.</p>
         */
        @Test
        void generateId_ShouldReturnValidBase65String() {
            // Arrange - SUT: Base65IdStrategy
            Base65IdStrategy sut = new Base65IdStrategy();

            // Act
            String id = sut.generateId();

            // Assert
            assertNotNull(id, "The generated ID must not be null");
            assertEquals(6, id.length(), "The generated ID must have 6 characters");
            assertTrue(id.matches("[A-Za-z0-9_\\-\\.]+"),
                    "The generated ID must contain only valid Base65 characters");
        }

        /**
         * Tests that two consecutive calls to {@link Base65IdStrategy#generateId()}
         * produce different values.
         * <p>
         * This ensures that the ID generation logic avoids collisions between calls
         * within the same runtime environment.
         * </p>
         *
         * <p><b>Type:</b> Functional Opaque-Box Test</p>
         * <p><b>Expected Result:</b> {@code id1} and {@code id2} must not be equal.</p>
         */
        @Test
        void generateId_ShouldReturnUniqueIds() {
            // Arrange - SUT: Base65IdStrategy
            Base65IdStrategy sut = new Base65IdStrategy();

            // Act
            String id1 = sut.generateId();
            String id2 = sut.generateId();

            // Assert
            assertNotEquals(id1, id2,
                    "Two consecutively generated IDs should be unique");
        }

        /**
         * Tests that {@link Base65IdStrategy#generateId()} can generate a large number
         * of unique IDs without duplication.
         * <p>
         * This test verifies the scalability and reliability of the internal
         * uniqueness control mechanism (e.g., the in-memory Set of generated IDs).
         * </p>
         *
         * <p><b>Type:</b> Functional Opaque-Box Test</p>
         * <p><b>Expected Result:</b> After generating 10,000 IDs, the total number of
         * unique IDs must equal 10,000 — meaning no duplicates were produced.</p>
         */
        @Test
        void generateId_ShouldGenerateThousandsOfUniqueIds() {
            // Arrange - SUT: Base65IdStrategy
            Base65IdStrategy sut = new Base65IdStrategy();

            // Act
            int total = 10_000;
            Set<String> ids = new HashSet<>();
            for (int i = 0; i < total; i++) {
                ids.add(sut.generateId());
            }

            // Assert
            assertEquals(total, ids.size(),
                    "All generated IDs must be unique");
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior

    @Nested
    class TransparentBoxTests {
        @BeforeEach
        void resetGeneratedIds() throws Exception {
            Field field = Base65IdStrategy.class.getDeclaredField("generatedIds");
            field.setAccessible(true);
            Set<String> generatedIds = (Set<String>) field.get(null);
            generatedIds.clear();
        }

        /**
         * Tests the internal private method {@code generateRandomId()} using reflection.
         * <p>
         * Verifies that it produces a random Base65 ID of correct length and valid characters.
         * </p>
         *
         * <p><b>Expected:</b> Returns 6-character Base65 string.</p>
         */
        @Test
        void generateRandomId_ShouldReturnValidBase65String() throws Exception {
            // Arrange
            Base65IdStrategy sut = new Base65IdStrategy();
            Method method = Base65IdStrategy.class.getDeclaredMethod("generateRandomId");
            method.setAccessible(true);

            // Act
            String randomId = (String) method.invoke(sut);

            // Assert
            assertNotNull(randomId, "Random ID should not be null");
            assertEquals(6, randomId.length(), "Random ID must be 6 characters long");
            assertTrue(randomId.matches("[A-Za-z0-9_\\-\\.]+"),
                    "Random ID must contain only Base65 characters");
        }

        /**
         * Tests that the internal static field {@code generatedIds} correctly stores generated IDs.
         * <p>
         * This validates the in-memory duplicate tracking mechanism.
         * </p>
         *
         * <p><b>Expected:</b> After generating one ID, the internal {@code generatedIds} set should contain it.</p>
         */
        @Test
        void generatedIds_ShouldContainPreviouslyGeneratedId() throws Exception {
            // Arrange
            Base65IdStrategy sut = new Base65IdStrategy();

            // Act
            String id = sut.generateId();

            Field field = Base65IdStrategy.class.getDeclaredField("generatedIds");
            field.setAccessible(true);
            Set<String> generatedIds = (Set<String>) field.get(null);

            // Assert
            assertTrue(generatedIds.contains(id),
                    "The generatedIds set must contain the generated ID");
        }

        /**
         * Tests that {@link Base65IdStrategy#generateId()} re-generates a new ID
         * if a duplicate already exists in memory.
         * <p>
         * This test simulates a forced duplicate by manually inserting an existing ID
         * into the {@code generatedIds} field before generation.
         * </p>
         *
         * <p><b>Expected:</b> The returned ID must differ from the pre-inserted one.</p>
         */
        @Test
        void generateId_ShouldRegenerateIfDuplicateDetected() throws Exception {
            // Arrange
            Base65IdStrategy sut = new Base65IdStrategy();
            Field field = Base65IdStrategy.class.getDeclaredField("generatedIds");
            field.setAccessible(true);
            Set<String> generatedIds = (Set<String>) field.get(null);
            String duplicate = "ABC123";
            generatedIds.add(duplicate);

            // Act
            String newId = sut.generateId();

            // Assert
            assertNotEquals(duplicate, newId,
                    "Generated ID should not equal the duplicate value");
        }

        /**
         * Ensures that the Base65 character set is complete and unique.
         * <p>
         * This checks the private static field {@code BASE65_CHARS} for:
         * <ul>
         *     <li>Correct number of characters (65).</li>
         *     <li>No duplicate entries.</li>
         * </ul>
         * </p>
         *
         * <p><b>Expected:</b> 65 unique Base65 characters.</p>
         */
        @Test
        void base65CharacterSet_ShouldContain65UniqueCharacters() throws Exception {
            // Arrange
            Field field = Base65IdStrategy.class.getDeclaredField("BASE65_CHARS");
            field.setAccessible(true);
            char[] chars = (char[]) field.get(null);

            // Assert
            assertEquals(65, chars.length, "BASE65_CHARS must contain 65 characters");
            Set<Character> unique = new HashSet<>();
            for (char c : chars) {
                assertTrue(unique.add(c),
                        "Duplicate character detected in BASE65_CHARS: " + c);
            }
        }
    }
}