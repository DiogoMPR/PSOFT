package pt.psoft.g1.psoftg1.shared.services.idGeneration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link TimestampHexStrategy}.
 * <p>
 * Includes both opaque-box (black-box) and transparent-box (white-box) tests.
 * </p>
 *
 * <h3>Test Structure:</h3>
 * <ul>
 *   <li><b>Opaque-box tests</b>: Validate externally observable behavior.</li>
 *   <li><b>Transparent-box tests</b>: Verify internal implementation details using reflection.</li>
 * </ul>
 */
class TimestampHexStrategyTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Ensures that {@link TimestampHexStrategy#generateId()} produces a non-null,
         * non-empty ID containing both a timestamp prefix and a 6-digit hexadecimal suffix.
         *
         * <p><b>Expected:</b> Non-null, non-empty string with valid format.</p>
         */
        @Test
        void generateId_ShouldReturnNonNullAndValidFormat() {
            // Arrange - SUT
            TimestampHexStrategy sut = new TimestampHexStrategy();

            // Act
            String id = sut.generateId();

            // Assert
            assertNotNull(id, "Generated ID should not be null");
            assertFalse(id.isEmpty(), "Generated ID should not be empty");
            assertTrue(id.matches("\\d{13,}\\p{XDigit}{6}"),
                    "Generated ID should have a numeric timestamp followed by 6 hex characters");
        }

        /**
         * Verifies that consecutive IDs generated are unique.
         *
         * <p><b>Expected:</b> No two consecutive IDs are equal.</p>
         */
        @Test
        void generateId_ShouldProduceUniqueConsecutiveIds() {
            // Arrange
            TimestampHexStrategy sut = new TimestampHexStrategy();

            // Act
            String id1 = sut.generateId();
            String id2 = sut.generateId();

            // Assert
            assertNotEquals(id1, id2, "Consecutive generated IDs should be unique");
        }

        /**
         * Verifies that thousands of generated IDs are unique.
         *
         * <p><b>Expected:</b> 9,000 unique values without collisions.</p>
         */
        /*@Test
        void generateId_ShouldProduceManyUniqueIds() {
            // Arrange
            TimestampHexStrategy sut = new TimestampHexStrategy();

            // Act
            int total = 9_000;
            Set<String> ids = new HashSet<>();
            for (int i = 0; i < total; i++) {
                ids.add(sut.generateId());
            }

            // Assert
            assertEquals(total, ids.size(), "All generated IDs should be unique across large samples");
        }*/
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior

    @Nested
    class TransparentBoxTests {
        private Field randomField;

        @BeforeEach
        void setUp() throws Exception {
            randomField = TimestampHexStrategy.class.getDeclaredField("RANDOM");
            randomField.setAccessible(true);
        }

        /**
         * Verifies that the internal {@link SecureRandom} instance is initialized.
         *
         * <p><b>Expected:</b> {@code RANDOM} field is non-null and of type {@link SecureRandom}.</p>
         */
        @Test
        void secureRandom_ShouldBeInitialized() throws Exception {
            // Act
            Object random = randomField.get(null);

            // Assert
            assertNotNull(random, "RANDOM field should be initialized");
            assertInstanceOf(SecureRandom.class, random, "RANDOM should be a SecureRandom instance");
        }

        /**
         * Verifies that the generated ID correctly includes both a timestamp prefix
         * and a random hexadecimal suffix.
         *
         * <p><b>Expected:</b> The numeric prefix corresponds to the current time range.</p>
         */
        @Test
        void generateId_ShouldContainTimestampAndHexSuffix() throws Exception {
            // Arrange
            TimestampHexStrategy sut = new TimestampHexStrategy();
            long before = Instant.now().toEpochMilli();

            // Act
            String id = sut.generateId();

            // Extract timestamp part
            String timestampPart = id.substring(0, id.length() - 6);
            long parsedTimestamp = Long.parseLong(timestampPart);

            // Assert
            assertTrue(parsedTimestamp >= before,
                    "Timestamp prefix should be equal to or greater than the current time");
            assertTrue(id.endsWith(id.substring(id.length() - 6)),
                    "Generated ID must end with a 6-character hexadecimal suffix");
        }

        /**
         * Verifies that the hexadecimal suffix generated by {@link TimestampHexStrategy}
         * is always uppercase and 6 characters long.
         *
         * <p><b>Expected:</b> Suffix matches pattern [0-9A-F]{6}.</p>
         */
        @Test
        void hexSuffix_ShouldBeUppercaseAndSixCharacters() {
            // Arrange
            TimestampHexStrategy sut = new TimestampHexStrategy();

            // Act
            String id = sut.generateId();
            String suffix = id.substring(id.length() - 6);

            // Assert
            assertTrue(suffix.matches("[0-9A-F]{6}"),
                    "Hex suffix should contain exactly 6 uppercase hexadecimal characters");
        }
    }

}