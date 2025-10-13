package pt.psoft.g1.psoftg1.shared.services.idGeneration;

import java.util.EnumMap;
import java.util.Map;
public class IdGenerationService implements IIdGenerationService{
    /**
     * Internal map linking each {@link IdFormat} to its corresponding
     * {@link IIdGenerationStrategy} implementation.
     */
    private final Map<IdFormat, IIdGenerationStrategy> strategyMap = new EnumMap<>(IdFormat.class);

    /**
     * Default constructor that registers all available ID generation strategies.
     */
    public IdGenerationService() {
        strategyMap.put(IdFormat.BASE65, new Base65IdStrategy());
        strategyMap.put(IdFormat.TIMESTAMP_HEX, new TimestampHexStrategy());
    }

    /**
     * Generates a new unique ID using the strategy corresponding to the specified format.
     *
     * @param format the {@link IdFormat} that determines which strategy to use.
     * @return a newly generated unique ID as a {@link String}.
     * @throws IllegalArgumentException if the provided format is not supported.
     */
    public String generateId(IdFormat format) {
        IIdGenerationStrategy strategy = strategyMap.get(format);
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported ID format: " + format);
        }
        return strategy.generateId();
    }
}
