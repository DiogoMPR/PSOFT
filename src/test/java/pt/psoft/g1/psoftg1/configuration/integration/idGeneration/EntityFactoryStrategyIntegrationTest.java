package pt.psoft.g1.psoftg1.configuration.integration.idGeneration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.configuration.factories.IdGeneration.IdGenerationServiceFactory;
import pt.psoft.g1.psoftg1.shared.services.idGeneration.*;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test suite for {@link IdGenerationServiceFactory}.
 *
 * <p>This class verifies the correct integration between:
 * <ul>
 *   <li>{@link IdGenerationServiceFactory}</li>
 *   <li>{@link IdGenerationService}</li>
 *   <li>{@link IIdGenerationStrategy} implementations ({@link Base65IdStrategy}, {@link TimestampHexStrategy})</li>
 * </ul>
 * ensuring the factory produces a fully functional and properly wired service.</p>
 *
 * <p><b>Test Type:</b> Functional Integration Test</p>
 * <p><b>SUT:</b> {@link IdGenerationServiceFactory}</p>
 */
public class EntityFactoryStrategyIntegrationTest {

    // SUT: IdGenerationServiceFactory + IdGenerationService + Strategies (Base65 and Timestamp)
    private IdGenerationServiceFactory factory;

    @BeforeEach
    void setup() {
        factory = new IdGenerationServiceFactory();
    }

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxIntegrationTests {

        /**
         * Ensures the factory creates a non-null service instance.
         */
        @Test
        void createService_ShouldReturn_NonNullService() {
            // Act
            IIdGenerationService service = factory.createService();

            // Assert
            assertNotNull(service, "Factory should create a non-null IdGenerationService");
            assertInstanceOf(IdGenerationService.class, service,
                    "Factory must return an instance of IdGenerationService");
        }

        /**
         * Ensures the created service successfully generates Base65 IDs.
         */
        @Test
        void createdService_ShouldGenerate_ValidBase65Id() {
            // Arrange
            IIdGenerationService service = factory.createService();

            // Act
            String id = service.generateId(IdFormat.BASE65);

            // Assert
            assertNotNull(id, "Generated Base65 ID should not be null");
            assertEquals(6, id.length(), "Base65 ID must have 6 characters");
            assertTrue(id.matches("[A-Za-z0-9_.\\-]+"),
                    "Base65 ID must contain only Base65 characters");
        }

        /**
         * Ensures the created service successfully generates TimestampHex IDs.
         */
        @Test
        void createdService_ShouldGenerate_ValidTimestampHexId() {
            // Arrange
            IIdGenerationService service = factory.createService();

            // Act
            String id = service.generateId(IdFormat.TIMESTAMP_HEX);

            // Assert
            assertNotNull(id, "Generated TimestampHex ID should not be null");
            assertTrue(id.matches("\\d{13}[A-F0-9]{6}"),
                    "TimestampHex ID must match the expected pattern");
        }

        /**
         * Ensures that IDs from different formats differ.
         */
        @Test
        void createdService_ShouldGenerateDifferentIds_ForDifferentFormats() {
            // Arrange
            IIdGenerationService service = factory.createService();

            // Act
            String idBase65 = service.generateId(IdFormat.BASE65);
            String idHex = service.generateId(IdFormat.TIMESTAMP_HEX);

            // Assert
            assertNotEquals(idBase65, idHex,
                    "IDs from Base65 and TimestampHex formats should differ");
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxIntegrationTests {
        /**
         * Verifies that the created service contains all expected strategy mappings internally.
         */
        @Test
        void createdService_ShouldContain_AllExpectedStrategies() throws Exception {
            // Arrange
            IdGenerationService service = (IdGenerationService) factory.createService();
            Field mapField = IdGenerationService.class.getDeclaredField("strategyMap");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<IdFormat, IIdGenerationStrategy> strategyMap =
                    (Map<IdFormat, IIdGenerationStrategy>) mapField.get(service);

            // Assert
            assertNotNull(strategyMap, "Strategy map must not be null");
            assertTrue(strategyMap.containsKey(IdFormat.BASE65), "Strategy map must include Base65 strategy");
            assertTrue(strategyMap.containsKey(IdFormat.TIMESTAMP_HEX), "Strategy map must include TimestampHex strategy");

            assertInstanceOf(Base65IdStrategy.class, strategyMap.get(IdFormat.BASE65),
                    "Base65 mapping must use Base65IdStrategy");
            assertInstanceOf(TimestampHexStrategy.class, strategyMap.get(IdFormat.TIMESTAMP_HEX),
                    "TimestampHex mapping must use TimestampHexStrategy");
        }

        /**
         * Ensures that if a strategy is manually removed from the map, the service throws an exception.
         */
        @Test
        void createdService_ShouldThrow_WhenStrategyRemoved() throws Exception {
            // Arrange
            IdGenerationService service = (IdGenerationService) factory.createService();
            Field mapField = IdGenerationService.class.getDeclaredField("strategyMap");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<IdFormat, IIdGenerationStrategy> strategyMap =
                    (Map<IdFormat, IIdGenerationStrategy>) mapField.get(service);

            strategyMap.remove(IdFormat.BASE65);

            // Act & Assert
            assertThrows(IllegalArgumentException.class,
                    () -> service.generateId(IdFormat.BASE65),
                    "Should throw if Base65 strategy was removed from the internal map");
        }
    }
}
