package pt.psoft.g1.psoftg1.configuration.factories.events;

import pt.psoft.g1.psoftg1.external.service.events.IEventsApiAdapter;

/**
 * Defines the contract for factories responsible for creating
 * instances of {@link IEventsApiAdapter}.
 * <p>
 * This interface abstracts the creation logic for external event API adapters,
 * allowing different factory implementations to be used interchangeably.
 * It supports the dynamic selection of an external API integration at runtime
 * based on configuration or contextual parameters.
 * </p>
 *
 * <p>
 * The goal is to decouple adapter instantiation from application logic,
 * following the Factory design pattern, thus improving flexibility and maintainability.
 * </p>
 */
public interface IEventsApiFactory {

    /**
     * Creates and returns an instance of the configured {@link IEventsApiAdapter}.
     *
     * @return an implementation of {@link IEventsApiAdapter}
     * @throws IllegalStateException if the configured adapter cannot be created
     */
    IEventsApiAdapter createAdapter();
}
