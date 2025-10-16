package pt.psoft.g1.psoftg1.configuration.factories.IdGeneration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.shared.services.idGeneration.Base65IdStrategy;
import pt.psoft.g1.psoftg1.shared.services.idGeneration.IIdGenerationStrategy;
import pt.psoft.g1.psoftg1.shared.services.idGeneration.IdFormat;
import pt.psoft.g1.psoftg1.shared.services.idGeneration.TimestampHexStrategy;

/**
 * Factory responsible for creating instances of {@link IIdGenerationStrategy}
 * based on the configuration defined in the application YAML file.
 * <p>
 * This class reads the configured ID format from <code>application.yml</code>:
 * <pre>
 * app:
 *   id-generation:
 *     format: base65
 * </pre>
 * and dynamically selects the appropriate ID generation strategy.
 * </p>
 *
 * <p>Supported formats include:
 * <ul>
 *   <li><b>BASE65</b> — Generates short alphanumeric IDs using a Base65 alphabet.</li>
 *   <li><b>TIMESTAMP_HEX</b> — Generates time-based IDs combined with a random hexadecimal suffix.</li>
 * </ul>
 * </p>
 *
 * <p>
 * This factory follows the <b>Factory Design Pattern</b> and can easily be
 * extended to support new ID formats without modifying the existing codebase.
 * </p>
 */
@Component
public class IdGenerationStrategyFactory implements IIdGenerationStrategyFactory{

    /**
     * Default ID generation format.
     * <p>
     * The value is injected from the configuration property
     * <code>app.id-generation.format</code> defined in the
     * <code>application.yml</code> file.
     * </p>
     * <p>
     * If not specified, it defaults to <b>base65</b>.
     * </p>
     */
    @Value("${app.id-generation.format:base65}")
    private String defaultFormat;

    /**
     * Creates and returns an instance of {@link IIdGenerationStrategy}
     * based on the configured ID format.
     *
     * @return an implementation of {@link IIdGenerationStrategy} corresponding
     *         to the specified ID format.
     * @throws IllegalArgumentException if the configured format is not supported.
     */
    public IIdGenerationStrategy createStrategy() {
        try{
            IdFormat format = IdFormat.valueOf(defaultFormat.toUpperCase());
            return switch (format) {
                case BASE65 -> new Base65IdStrategy();
                case TIMESTAMP_HEX -> new TimestampHexStrategy();
            };
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Invalid app.id-generation.format value: " + defaultFormat, e);
        }
    }
}
