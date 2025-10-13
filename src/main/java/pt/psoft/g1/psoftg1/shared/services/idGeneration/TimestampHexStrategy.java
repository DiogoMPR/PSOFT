package pt.psoft.g1.psoftg1.shared.services.idGeneration;

import java.security.SecureRandom;
import java.time.Instant;

public class TimestampHexStrategy implements IIdGenerationStrategy{
    /**
     * Secure random generator used to produce the hexadecimal suffix.
     */
    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * Generates a unique ID composed of:
     * <ul>
     *   <li>The current timestamp in milliseconds since epoch</li>
     *   <li>A 6-digit random hexadecimal suffix</li>
     * </ul>
     *
     * @return a unique, time-based hexadecimal identifier
     */
    @Override
    public String generateId() {
        long timestamp = Instant.now().toEpochMilli();
        int randomSuffix = RANDOM.nextInt(0xFFFFFF);
        return timestamp + String.format("%06X", randomSuffix);
    }
}
