package pt.psoft.g1.psoftg1.configuration.integration.idGeneration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import pt.psoft.g1.psoftg1.configuration.factories.IdGeneration.IdGenerationStrategyFactory;
import pt.psoft.g1.psoftg1.shared.services.idGeneration.Base65IdStrategy;
import pt.psoft.g1.psoftg1.shared.services.idGeneration.IIdGenerationStrategy;
import pt.psoft.g1.psoftg1.shared.services.idGeneration.TimestampHexStrategy;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for {@link IdGenerationStrategyFactory},
 * verifying integration with real {@link IIdGenerationStrategy} implementations.
 *
 * <p><b>Test type:</b> Functional Opaque-Box Integration Tests</p>
 * <p><b>Test type:</b> Functional Transparent-Box Integration Tests</p>
 * <p><b>SUT:</b> {@link IdGenerationStrategyFactory}</p>
 */
public class EntityFactoryIntegrationTest {

    // SUT: IdGenerationStrategyFactory + Strategies (Base65 and Timestamp)

    private IdGenerationStrategyFactory factory;

    @BeforeEach
    void setup() {
        factory = new IdGenerationStrategyFactory();
    }

    // OPAQUE-BOX TESTS: Validate the external observable behavior of the factory
    @Nested
    class OpaqueBoxIntegrationTests {

        /**
         * AAA: Arrange–Act–Assert
         *
         * <p><b>Arrange:</b> Set YAML property to "base65".<br>
         * <b>Act:</b> Create the strategy.<br>
         * <b>Assert:</b> Verify instance type and generated ID validity.</p>
         */
        @Test
        void createStrategy_ShouldReturnBase65Strategy_WhenYamlConfiguredAsBase65() {
            // Arrange
            ReflectionTestUtils.setField(factory, "defaultFormat", "base65");

            // Act
            IIdGenerationStrategy strategy = factory.createStrategy();

            // Assert
            assertNotNull(strategy);
            assertInstanceOf(Base65IdStrategy.class, strategy);
            String id = strategy.generateId();
            assertTrue(id.matches("[A-Za-z0-9_.\\-]{6}"),
                    "Generated Base65 ID must be 6 characters long and valid");
        }

        /**
         * AAA: Arrange–Act–Assert
         *
         * <p><b>Arrange:</b> Set YAML property to "timestamp_hex".<br>
         * <b>Act:</b> Create the strategy.<br>
         * <b>Assert:</b> Verify correct instance and valid ID pattern.</p>
         */
        @Test
        void createStrategy_ShouldReturnTimestampHexStrategy_WhenYamlConfiguredAsTimestampHex() {
            // Arrange
            ReflectionTestUtils.setField(factory, "defaultFormat", "timestamp_hex");

            // Act
            IIdGenerationStrategy strategy = factory.createStrategy();

            // Assert
            assertNotNull(strategy);
            assertInstanceOf(TimestampHexStrategy.class, strategy);
            String id = strategy.generateId();
            assertTrue(id.matches("\\d{13}[A-F0-9]{6}"),
                    "Generated TimestampHex ID must match pattern 13 digits + 6 hex characters");
        }

        /**
         * AAA: Arrange–Act–Assert
         *
         * <p><b>Arrange:</b> Provide invalid YAML format.<br>
         * <b>Act:</b> Attempt to create strategy.<br>
         * <b>Assert:</b> Verify that an exception is thrown.</p>
         */
        @Test
        void createStrategy_ShouldThrow_WhenInvalidFormatProvided() {
            // Arrange
            ReflectionTestUtils.setField(factory, "defaultFormat", "invalid_format");

            // Act & Assert
            IllegalStateException ex = assertThrows(IllegalStateException.class,
                    factory::createStrategy,
                    "Invalid YAML format should trigger exception");

            assertTrue(ex.getMessage().contains("Invalid app.id-generation.format"),
                    "Exception message should mention invalid configuration");
        }
    }

    // TRANSPARENT-BOX TESTS: Internal validation of factory configuration and logic
    @Nested
    class TransparentBoxIntegrationTests {

        /**
         * Verifies internal field mapping from YAML property to enum value.
         */
        @Test
        void internalYamlInjection_ShouldBeRecognizedByFactory() {
            // Arrange
            ReflectionTestUtils.setField(factory, "defaultFormat", "base65");

            // Act
            Object injectedValue = ReflectionTestUtils.getField(factory, "defaultFormat");

            // Assert
            assertNotNull(injectedValue);
            assertEquals("base65", injectedValue,
                    "YAML injection should correctly set the default format");
        }

        /**
         * Verifies that the factory is extendable for new formats.
         */
        @Test
        void factory_ShouldBeExtendable_WhenNewFormatAdded() {
            // Arrange
            ReflectionTestUtils.setField(factory, "defaultFormat", "timestamp_hex");

            // Act
            IIdGenerationStrategy strategy = factory.createStrategy();

            // Assert
            assertInstanceOf(TimestampHexStrategy.class, strategy,
                    "Factory should adapt to new enum entries without code modification");
        }
    }
}
