package pt.psoft.g1.psoftg1.configuration.factories.idGeneration;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.configuration.factories.IdGeneration.IdGenerationStrategyFactory;
import pt.psoft.g1.psoftg1.shared.services.idGeneration.Base65IdStrategy;
import pt.psoft.g1.psoftg1.shared.services.idGeneration.IIdGenerationStrategy;
import pt.psoft.g1.psoftg1.shared.services.idGeneration.TimestampHexStrategy;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link IdGenerationStrategyFactory}.
 *
 * <p>
 * Includes both:
 * <ul>
 *   <li><b>Opaque-box tests</b>: Verify visible behavior through public API.</li>
 *   <li><b>Transparent-box tests</b>: Inspect and manipulate internal configuration field.</li>
 * </ul>
 * </p>
 */
class IdGenerationStrategyFactoryTest {

    private IdGenerationStrategyFactory sut;

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.

    /**
     * Ensures that the default configuration ("base65") creates a Base65IdStrategy instance.
     */
    @Nested
    class OpaqueBoxTests {
        @Test
        void createStrategy_ShouldReturnBase65IdStrategy_WhenDefaultFormatUsed() {
            // Arrange
            sut = new IdGenerationStrategyFactory();
            setPrivateField(sut, "defaultFormat", "base65");

            // Act
            IIdGenerationStrategy strategy = sut.createStrategy();

            // Assert
            assertNotNull(strategy);
            assertEquals(Base65IdStrategy.class, strategy.getClass(),
                    "Factory should return Base65IdStrategy for 'base65' format");
        }

        /**
         * Ensures that the TIMESTAMP_HEX format creates a TimestampHexStrategy instance.
         */
        @Test
        void createStrategy_ShouldReturnTimestampHexStrategy_WhenConfiguredAsTimestampHex() {
            // Arrange
            sut = new IdGenerationStrategyFactory();
            setPrivateField(sut, "defaultFormat", "timestamp_hex");

            // Act
            IIdGenerationStrategy strategy = sut.createStrategy();

            // Assert
            assertNotNull(strategy);
            assertEquals(TimestampHexStrategy.class, strategy.getClass(),
                    "Factory should return TimestampHexStrategy for 'timestamp_hex' format");
        }

        /**
         * Ensures that invalid configuration throws an IllegalStateException.
         */
        @Test
        void createStrategy_ShouldThrowIllegalStateException_WhenInvalidFormat() {
            // Arrange
            sut = new IdGenerationStrategyFactory();
            setPrivateField(sut, "defaultFormat", "invalid_format");

            // Act & Assert
            IllegalStateException ex = assertThrows(
                    IllegalStateException.class,
                    sut::createStrategy,
                    "Invalid configuration should trigger IllegalStateException"
            );

            assertTrue(ex.getMessage().contains("Invalid app.id-generation.format value"),
                    "Exception message should indicate invalid configuration");
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {

        /**
         * Ensures that the internal defaultFormat field is correctly mapped to an Enum value.
         */
        @Test
        void internalField_ShouldMapCorrectlyToEnum() throws Exception {
            // Arrange
            sut = new IdGenerationStrategyFactory();
            Field formatField = IdGenerationStrategyFactory.class.getDeclaredField("defaultFormat");
            formatField.setAccessible(true);
            formatField.set(sut, "BASE65");

            // Act
            IIdGenerationStrategy strategy = sut.createStrategy();

            // Assert
            assertEquals(Base65IdStrategy.class, strategy.getClass(),
                    "Default format 'BASE65' should map correctly to Base65IdStrategy");
        }

        /**
         * Ensures that an unsupported format triggers IllegalStateException,
         * and the original IllegalArgumentException is preserved as the cause.
         */
        @Test
        void createStrategy_ShouldWrapIllegalArgumentException_AsIllegalStateException() throws Exception {
            // Arrange
            sut = new IdGenerationStrategyFactory();
            Field formatField = IdGenerationStrategyFactory.class.getDeclaredField("defaultFormat");
            formatField.setAccessible(true);
            formatField.set(sut, "unsupported");

            // Act
            Exception ex = assertThrows(IllegalStateException.class, sut::createStrategy);

            // Assert
            assertInstanceOf(IllegalArgumentException.class, ex.getCause(),
                    "IllegalArgumentException should be preserved as the cause");
        }

        /**
         * Ensures that the defaultFormat field is case-insensitive.
         */
        @Test
        void createStrategy_ShouldBeCaseInsensitive() {
            // Arrange
            sut = new IdGenerationStrategyFactory();
            setPrivateField(sut, "defaultFormat", "TiMeStamp_HEX");

            // Act
            IIdGenerationStrategy strategy = sut.createStrategy();

            // Assert
            assertEquals(TimestampHexStrategy.class, strategy.getClass(),
                    "Format should be case-insensitive when selecting strategy");
        }
    }

    // Helper Method
    private void setPrivateField(Object target, String fieldName, String value) {
        try {
            Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Exception e) {
            fail("Failed to set private field via reflection: " + e.getMessage());
        }
    }
}