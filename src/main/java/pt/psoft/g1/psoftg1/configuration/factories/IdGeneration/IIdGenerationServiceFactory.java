package pt.psoft.g1.psoftg1.configuration.factories.IdGeneration;

import pt.psoft.g1.psoftg1.shared.services.idGeneration.IIdGenerationService;

/**
 * Factory interface responsible for defining the contract for creating
 * instances of {@link IIdGenerationService}.
 * <p>
 * This interface abstracts the instantiation logic of the main ID generation service,
 * promoting loose coupling and allowing different factory implementations
 * to be provided depending on the application context or environment.
 * </p>
 *
 * <p>
 * Following the <b>Factory Design Pattern</b>, this interface enables
 * the creation of {@link IIdGenerationService} objects without exposing
 * the underlying instantiation details to client classes.
 * </p>
 *
 */
public interface IIdGenerationServiceFactory {

    /**
     * Creates and returns a new instance of {@link IIdGenerationService}.
     * <p>
     * The returned service acts as the central entry point for generating
     * unique identifiers according to the configured ID generation strategies.
     * </p>
     *
     * @return a newly created {@link IIdGenerationService} instance.
     */
    IIdGenerationService createService();
}
