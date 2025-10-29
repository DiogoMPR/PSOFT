package pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.mongo;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.mapping.Field;
import pt.psoft.g1.psoftg1.shared.model.StringUtilsCustom;

/**
 * MongoDB's data model representation of an author's biography.
 *
 * <p>This class serves as the persistence-layer equivalent of the
 * {@link pt.psoft.g1.psoftg1.authormanagement.model.Bio} domain model.
 * It is intended to be used when storing or retrieving biography data
 * from MongoDB collections.</p>
 *
 * <p>Currently, this class acts as a placeholder and will be extended
 * with the appropriate fields and annotations once MongoDB persistence
 * is integrated for author management.</p>
 */
@Profile("mongodb")
public class BioMongoDataModel {

    /**
     * Maximum allowed length for the biography text.
     */
    private static final int BIO_MAX_LENGTH = 4096;

    @Field("bio")
    @NotNull
    @Size(min = 1, max = BIO_MAX_LENGTH)
    private String bio;

    /**
     * Constructs a {@code BioMongoDataModel} instance with the given biography text.
     *
     * @param bio the biography text; must be non-null, non-blank, and less than or equal to 4096 characters.
     * @throws IllegalArgumentException if the biography is null, blank, or exceeds the maximum length.
     */
    public BioMongoDataModel(String bio) {
        setBio(bio);
    }

    /**
     * Protected no-argument constructor required for object mapping frameworks (e.g., Spring Data MongoDB).
     */
    protected BioMongoDataModel() {
    }

    /**
     * Sets the biography text after validation and sanitization.
     *
     * @param bio the biography text to set; must be valid.
     * @throws IllegalArgumentException if the text is null, blank, or too long.
     */
    public void setBio(String bio) {
        if (bio == null)
            throw new IllegalArgumentException("Bio cannot be null");
        if (bio.isBlank())
            throw new IllegalArgumentException("Bio cannot be blank");
        if (bio.length() > BIO_MAX_LENGTH)
            throw new IllegalArgumentException("Bio has a maximum of 4096 characters");
        this.bio = StringUtilsCustom.sanitizeHtml(bio);
    }

    /**
     * Returns the biography text.
     *
     * @return the sanitized biography text.
     */
    public String getBio() {
        return bio;
    }

    /**
     * Returns the biography text as a string representation.
     *
     * @return the biography text.
     */
    @Override
    public String toString() {
        return bio;
    }
}
