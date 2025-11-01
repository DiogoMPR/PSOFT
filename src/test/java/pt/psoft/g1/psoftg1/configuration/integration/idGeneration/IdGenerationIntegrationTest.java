package pt.psoft.g1.psoftg1.configuration.integration.idGeneration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.shared.services.idGeneration.*;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test suite for {@link IdGenerationService} integrating multiple ID strategies.
 *
 * <p>This class focuses on verifying the correct integration between the service layer and the
 * strategy layer, ensuring that the {@link IdGenerationService} correctly delegates ID generation
 * tasks to the configured {@link IIdGenerationStrategy} instances.</p>
 *
 * <p><b>Test Type:</b> Functional Transparent-Box Integration Tests</p>
 * <p><b>SUT (System Under Test):</b> {@link IdGenerationService}</p>
 */
class IdGenerationIntegrationTest {

    // SUT: IdGenerationService + Strategies (Base65 and Timestamp)
    private IdGenerationService idGenerationService;

    @BeforeEach
    void setup() {
        idGenerationService = new IdGenerationService();
    }

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxIntegrationTests {

        /**
         * Ensures the service correctly delegates to {@link Base65IdStrategy}.
         */
        @Test
        void generateId_ShouldUseBase65Strategy_WhenBase65FormatProvided() {
            // Arrange
            var format = IdFormat.BASE65;

            // Act
            String id = idGenerationService.generateId(format);

            // Assert
            assertNotNull(id, "Generated ID should not be null");
            assertEquals(6, id.length(), "Base65 ID should have 6 characters");
            assertTrue(id.matches("[A-Za-z0-9_.\\-]+"),
                    "Base65 ID must only contain valid characters");
        }

        /**
         * Ensures the service correctly delegates to {@link TimestampHexStrategy}.
         */
        @Test
        void generateId_ShouldUseTimestampHexStrategy_WhenTimestampHexFormatProvided() {
            // Arrange
            var format = IdFormat.TIMESTAMP_HEX;

            // Act
            String id = idGenerationService.generateId(format);

            // Assert
            assertNotNull(id, "Generated ID should not be null");
            assertTrue(id.matches("\\d{13}[A-F0-9]{6}"),
                    "TimestampHex ID must contain 13 digits + 6 hex characters");
        }

        /**
         * Ensures IDs generated from different strategies are distinct.
         */
        @Test
        void generateId_ShouldProduceDifferentIdsAcrossStrategies() {
            // Arrange & Act
            String idBase65 = idGenerationService.generateId(IdFormat.BASE65);
            String idHex = idGenerationService.generateId(IdFormat.TIMESTAMP_HEX);

            // Assert
            assertNotEquals(idBase65, idHex, "IDs from different strategies must differ");
        }

        /**
         * Ensures the service throws when an unsupported format is provided.
         */
        @Test
        void generateId_ShouldThrow_WhenUnsupportedFormatProvided() {
            // Arrange
            IdFormat unsupported = null;

            // Act & Assert
            assertThrows(IllegalArgumentException.class, () -> idGenerationService.generateId(unsupported));
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxIntegrationTests {

        /**
         * Verifies that the internal strategy map in {@link IdGenerationService}
         * correctly associates formats with strategy instances.
         */
        @Test
        void internalMap_ShouldContainAllExpectedStrategies() throws Exception {
            // Arrange
            Field mapField = IdGenerationService.class.getDeclaredField("strategyMap");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            var strategyMap = (java.util.Map<IdFormat, IIdGenerationStrategy>) mapField.get(idGenerationService);

            // Assert
            assertNotNull(strategyMap, "Internal strategy map must not be null");
            assertTrue(strategyMap.containsKey(IdFormat.BASE65),
                    "Strategy map must contain Base65 mapping");
            assertTrue(strategyMap.containsKey(IdFormat.TIMESTAMP_HEX),
                    "Strategy map must contain TimestampHex mapping");
            assertInstanceOf(Base65IdStrategy.class, strategyMap.get(IdFormat.BASE65));
            assertInstanceOf(TimestampHexStrategy.class, strategyMap.get(IdFormat.TIMESTAMP_HEX));
        }

        /**
         * Ensures that removing a strategy from the map triggers an exception when called.
         */
        @Test
        void generateId_ShouldThrow_WhenStrategyRemovedFromInternalMap() throws Exception {
            // Arrange
            Field mapField = IdGenerationService.class.getDeclaredField("strategyMap");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            var strategyMap = (java.util.Map<IdFormat, IIdGenerationStrategy>) mapField.get(idGenerationService);
            strategyMap.remove(IdFormat.BASE65);

            // Act & Assert
            assertThrows(IllegalArgumentException.class, () -> idGenerationService.generateId(IdFormat.BASE65),
                    "Should throw when internal map no longer contains strategy");
        }
    }
}
