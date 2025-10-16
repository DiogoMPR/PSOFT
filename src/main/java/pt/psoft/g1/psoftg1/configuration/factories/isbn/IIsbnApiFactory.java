package pt.psoft.g1.psoftg1.configuration.factories.isbn;

import pt.psoft.g1.psoftg1.external.service.isbn.IIsbnApiAdapter;

/**
 * Factory interface for creating instances of {@link IIsbnApiAdapter}.
 * <p>
 * This interface defines the contract for factories that produce concrete
 * implementations of external Book API adapters (e.g., Google Books, ISBNdb),
 * based on the application's configuration.
 * </p>
 *
 * <h3>Responsibilities:</h3>
 * <ul>
 *     <li>Encapsulate the creation logic of book API adapters.</li>
 *     <li>Provide flexibility to switch between different providers at runtime.</li>
 *     <li>Ensure low coupling between the service layer and external API integrations.</li>
 * </ul>
 */
public interface IIsbnApiFactory {

    /**
     * Creates and returns a configured instance of {@link IIsbnApiAdapter}.
     * <p>
     * The specific adapter implementation returned depends on the configuration
     * defined in {@code application.yml} under {@code app.isbn-provider.active}.
     * </p>
     *
     * @return a fully configured {@link IIsbnApiAdapter} ready for use
     * @throws IllegalStateException if the configured provider is invalid or unsupported
     */
    IIsbnApiAdapter createAdapter();
}

