package pt.psoft.g1.psoftg1.shared.services.idGeneration;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link IdGenerationService}.
 *
 * <p>
 * This test suite includes:
 * <ul>
 *     <li><b>Transparent-box tests:</b> Verifying internal map structure, delegation logic,
 *     and exception handling through reflection and mocks.</li>
 *     <li><b>Opaque-box tests:</b> Testing visible behavior using real strategy implementations.</li>
 * </ul>
 * </p>
 */
class IdGenerationServiceTest {

    private IdGenerationService sut;

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {
        /**
         * AAA: Arrange–Act–Assert
         *
         * <p><b>Arrange:</b> Use real Base65 strategy.<br>
         * <b>Act:</b> Generate ID.<br>
         * <b>Assert:</b> Verify format and length.</p>
         */
        @Test
        void generateId_WithBase65_ShouldProduceValidId() {
            // Arrange
            sut = new IdGenerationService();

            // Act
            String id = sut.generateId(IdFormat.BASE65);

            // Assert
            assertNotNull(id);
            assertEquals(6, id.length(), "BASE65 ID should have 6 characters");
            assertTrue(id.matches("[A-Za-z0-9_\\-\\.]+"),
                    "BASE65 ID must only contain valid characters");
        }

        /**
         * Ensures that BASE65 strategy produces unique IDs across many calls.
         */
        @Test
        void generateId_WithBase65_ShouldProduceUniqueIds() {
            // Arrange
            sut = new IdGenerationService();

            // Act
            Set<String> ids = new HashSet<>();
            for (int i = 0; i < 1000; i++) {
                ids.add(sut.generateId(IdFormat.BASE65));
            }

            // Assert
            assertEquals(1000, ids.size(), "All BASE65 IDs should be unique");
        }

        /**
         * Ensures that TIMESTAMP_HEX strategy produces a valid timestamp-hex pattern.
         */
        @Test
        void generateId_WithTimestampHex_ShouldProduceValidId() {
            // Arrange
            sut = new IdGenerationService();

            // Act
            String id = sut.generateId(IdFormat.TIMESTAMP_HEX);

            // Assert
            assertNotNull(id);
            assertTrue(id.matches("\\d{13,}[0-9A-F]{6}"),
                    "ID must include a timestamp and 6 hex characters");
        }

        /**
         * Ensures that TIMESTAMP_HEX IDs are unique across multiple generations.
         */
        @Test
        void generateId_WithTimestampHex_ShouldProduceUniqueIds() {
            // Arrange
            sut = new IdGenerationService();

            // Act
            Set<String> ids = new HashSet<>();
            for (int i = 0; i < 1000; i++) {
                ids.add(sut.generateId(IdFormat.TIMESTAMP_HEX));
            }

            // Assert
            assertEquals(1000, ids.size(), "All TIMESTAMP_HEX IDs should be unique");
        }

    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {
        @Test
        void constructor_ShouldRegisterBothStrategies() throws Exception {
            // Arrange
            sut = new IdGenerationService();
            Field mapField = IdGenerationService.class.getDeclaredField("strategyMap");
            mapField.setAccessible(true);

            // Act
            Map<?, ?> map = (Map<?, ?>) mapField.get(sut);

            // Assert
            assertEquals(2, map.size(), "Should contain two registered strategies");
            assertTrue(map.containsKey(IdFormat.BASE65), "BASE65 strategy must exist");
            assertTrue(map.containsKey(IdFormat.TIMESTAMP_HEX), "TIMESTAMP_HEX strategy must exist");
        }

        /**
         * Verifies that the service delegates ID generation
         * to the correct strategy based on the provided format.
         */
        @Test
        void generateId_ShouldDelegateToCorrectStrategy() throws Exception {
            // Arrange
            sut = new IdGenerationService();
            IIdGenerationStrategy mockStrategy = mock(IIdGenerationStrategy.class);
            when(mockStrategy.generateId()).thenReturn("MOCKED_ID");

            Field mapField = IdGenerationService.class.getDeclaredField("strategyMap");
            mapField.setAccessible(true);
            Map<IdFormat, IIdGenerationStrategy> map =
                    (Map<IdFormat, IIdGenerationStrategy>) mapField.get(sut);
            map.put(IdFormat.BASE65, mockStrategy);

            // Act
            String id = sut.generateId(IdFormat.BASE65);

            // Assert
            verify(mockStrategy, times(1)).generateId();
            assertEquals("MOCKED_ID", id, "Returned ID should match the mocked value");
        }

        /**
         * Verifies that providing an unsupported format throws an exception.
         */
        @Test
        void generateId_ShouldThrowException_WhenUnsupportedFormat() throws Exception{
            // Arrange
            IdGenerationService sut = new IdGenerationService();
            Field field = IdGenerationService.class.getDeclaredField("strategyMap");
            field.setAccessible(true);
            Map<IdFormat, IIdGenerationStrategy> strategyMap =
                    (Map<IdFormat, IIdGenerationStrategy>) field.get(sut);
            strategyMap.clear();

            // Act & Assert
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> sut.generateId(IdFormat.BASE65),
                    "When no strategy exists, should throw IllegalArgumentException"
            );

            assertTrue(ex.getMessage().contains("Unsupported ID format"),
                    "Exception message should mention unsupported ID format");
        }

        /**
         * Verifies that providing null format causes a IllegalArgumentException.
         */
        @Test
        void generateId_ShouldThrowException_WhenFormatIsNull() {
            // Arrange
            sut = new IdGenerationService();

            // Act & Assert
            assertThrows(IllegalArgumentException.class,
                    () -> sut.generateId(null),
                    "Passing null format should throw IllegalArgumentException");
        }
    }
}