package pt.psoft.g1.psoftg1.configuration.factories.IdGeneration;

import pt.psoft.g1.psoftg1.shared.services.idGeneration.IIdGenerationStrategy;

/**
 * Defines the contract for factories responsible for creating instances of
 * {@link IIdGenerationStrategy}.
 * <p>
 * Implementations of this interface determine which ID generation strategy
 * should be instantiated based on configuration or runtime context.
 * </p>
 *
 * <p>
 * This abstraction follows the <b>Factory Design Pattern</b>, allowing new
 * ID generation strategies to be integrated without modifying client code.
 * </p>
 *
 */
public interface IIdGenerationStrategyFactory {

    /**
     * Creates and returns an instance of {@link IIdGenerationStrategy}.
     * <p>
     * The specific implementation returned depends on configuration settings
     * (for example, those defined in <code>application.yml</code>) or other
     * runtime criteria.
     * </p>
     *
     * @return an initialized {@link IIdGenerationStrategy} instance.
     */
    IIdGenerationStrategy createStrategy();
}
