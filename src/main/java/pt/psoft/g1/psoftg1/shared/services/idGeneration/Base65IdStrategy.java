package pt.psoft.g1.psoftg1.shared.services.idGeneration;

import java.security.SecureRandom;
import java.util.HashSet;
import java.util.Set;

public class Base65IdStrategy implements IIdGenerationStrategy {

    /**
     * Base65 character set used for encoding Ids
     */
    private static final char[] BASE65_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_.".toCharArray();

    /**
     * The fixed length of each generated ID.
     */
    private static final int ID_LENGTH = 6;

    /**
     * Secure random generator used for producing cryptographically strong random values.
     */
    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * Set of all generated IDs to prevent duplicates within the same runtime.
     */
    private static final Set<String> generatedIds = new HashSet<>();

    /**
     * Generates a new unique Base65 ID consisting of 6 random characters.
     * <p>If a generated ID already exists in memory, a new one will be created until a unique value is found.</p>
     *
     * @return a unique 6-character Base65 ID.
     */
    @Override
    public synchronized String generateId(){
        String id;
        do {
            id = generateRandomId();
        } while (generatedIds.contains(id));

        generatedIds.add(id);
        return id;
    }

    /**
     * Generates a random 6-character string from the Base65 character set.
     *
     * @return a randomly generated Base65 ID (not guaranteed unique).
     */
    private String generateRandomId() {

        StringBuilder sb = new StringBuilder(ID_LENGTH);

        for (int i = 0; i < ID_LENGTH; i++) {
            sb.append(BASE65_CHARS[RANDOM.nextInt(BASE65_CHARS.length)]);
        }
        return sb.toString();
    }
}
