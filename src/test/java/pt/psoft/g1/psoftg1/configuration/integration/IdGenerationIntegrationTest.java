package pt.psoft.g1.psoftg1.configuration.integration;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import pt.psoft.g1.psoftg1.PsoftG1Application;
import pt.psoft.g1.psoftg1.configuration.factories.IdGeneration.IdGenerationStrategyFactory;
import pt.psoft.g1.psoftg1.shared.services.idGeneration.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * End-to-End integration tests for the ID Generation subsystem.
 *
 * <p>Validates the full configuration and instantiation chain:
 * <b>application.yml ➜ IdGenerationStrategyFactory ➜ IdGenerationService ➜ Strategy</b>
 * </p>
 *
 * <p><b>Test Type:</b> Functional Opaque-Box End-to-End</p>
 * <p><b>SUT:</b> Entire ID Generation subsystem</p>
 */
@SpringBootTest(classes = PsoftG1Application.class)
class IdGenerationIntegrationTest {

    /**
     * Scenario 1: When YAML config specifies `base65`, system should use Base65IdStrategy.
     */
    @Nested
    @SpringBootTest(classes = PsoftG1Application.class)
    @TestPropertySource(properties = "app.id-generation.format=base65")
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    class Base65Configured {

        @Autowired
        private IdGenerationStrategyFactory strategyFactory;

        @Test
        void shouldUseBase65Strategy_WhenConfiguredInYaml() {
            // Act
            IIdGenerationStrategy strategy = strategyFactory.createStrategy();
            String id = strategy.generateId();

            // Assert
            assertInstanceOf(Base65IdStrategy.class, strategy,
                    "StrategyFactory should instantiate Base65IdStrategy when configured as base65");
            assertNotNull(id, "Generated ID should not be null");
            assertEquals(6, id.length(), "Base65 ID should have 6 characters");
            assertTrue(id.matches("[A-Za-z0-9_.\\-]+"),
                    "Base65 ID must only contain valid Base65 characters");
        }
    }

    /**
     * Scenario 2: When YAML config specifies `timestamp_hex`, system should use TimestampHexStrategy.
     */
    @Nested
    @SpringBootTest(classes = PsoftG1Application.class)
    @TestPropertySource(properties = "app.id-generation.format=timestamp_hex")
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    class TimestampHexConfigured {

        @Autowired
        private IdGenerationStrategyFactory strategyFactory;

        @Test
        void shouldUseTimestampHexStrategy_WhenConfiguredInYaml() {
            // Act
            IIdGenerationStrategy strategy = strategyFactory.createStrategy();
            String id = strategy.generateId();

            //  Assert
            assertInstanceOf(TimestampHexStrategy.class, strategy,
                    "StrategyFactory should instantiate TimestampHexStrategy when configured as timestamp_hex");
            assertNotNull(id, "Generated ID should not be null");
            assertTrue(id.matches("\\d{13}[A-F0-9]{6}"),
                    "TimestampHex ID must contain 13 digits + 6 hexadecimal characters");
        }
    }

    /**
     * Scenario 3: When YAML config is invalid, factory should throw IllegalStateException.
     */
    @Nested
    class InvalidConfig {
        @Test
        void shouldThrow_WhenInvalidFormatConfigured() throws Exception {
            //Arrange
            IdGenerationStrategyFactory factory = new IdGenerationStrategyFactory();
            java.lang.reflect.Field field = factory.getClass().getDeclaredField("defaultFormat");
            field.setAccessible(true);
            field.set(factory, "invalid_format");

            // Act & Assert
            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    factory::createStrategy,
                    "Factory must throw when the YAML format is invalid"
            );
            assertTrue(
                    exception.getMessage().contains("Invalid app.id-generation.format value"),
                    "Exception message should indicate invalid YAML config value"
            );
        }
    }

    /**
     * Scenario 4: Full system validation — verifying Service + Factory + Strategies chain.
     */
    @Nested
    @SpringBootTest(classes = PsoftG1Application.class)
    @TestPropertySource(properties = "app.id-generation.format=base65")
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    class FullSystemValidation {

        @Autowired
        private IdGenerationStrategyFactory strategyFactory;

        @Test
        void shouldGenerateConsistentIdsThroughFactoryAndService() {
            // Arrange
            IIdGenerationStrategy strategy = strategyFactory.createStrategy();
            IIdGenerationService service = new IdGenerationService();

            // Act
            String id1 = service.generateId(IdFormat.BASE65);
            String id2 = service.generateId(IdFormat.BASE65);
            String directId = strategy.generateId();

            // Assert
            assertNotNull(id1);
            assertNotNull(id2);
            assertNotNull(directId);
            assertNotEquals(id1, id2, "IDs generated sequentially must be unique");
            assertEquals(6, id1.length(), "Base65 IDs must always have 6 characters");
            assertTrue(id1.matches("[A-Za-z0-9_.\\-]+"));
        }
    }
}
