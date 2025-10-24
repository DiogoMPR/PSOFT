package pt.psoft.g1.psoftg1.configuration.factories.IdGeneration;

import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.shared.services.idGeneration.IIdGenerationService;
import pt.psoft.g1.psoftg1.shared.services.idGeneration.IdGenerationService;

/**
 * Factory responsible for creating instances of {@link IIdGenerationService}.
 * <p>
 * This class encapsulates the logic for instantiating the main ID generation service
 * used throughout the application. The service acts as the central coordinator
 * for different {@link pt.psoft.g1.psoftg1.shared.services.idGeneration.IIdGenerationStrategy}
 * implementations.
 * </p>
 *
 * <p>
 * Following the <b>Factory Design Pattern</b>, this class abstracts the creation
 * process and allows for future extensions, such as initializing the service with
 * custom strategies, caching mechanisms, or external dependencies.
 * </p>
 */
@Component
public class IdGenerationServiceFactory implements IIdGenerationServiceFactory{

    /**
     * Creates a new instance of {@link IdGenerationService}.
     *
     * @return a fully initialized {@link IIdGenerationService} instance.
     */
    public IIdGenerationService createService() {
        return new IdGenerationService();
    }
}
