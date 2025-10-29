package pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.mongo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * MongoDB embeddable-style data model representing a user's name.
 * <p>
 * This class is the MongoDB equivalent of {@code NameDataModel} used in JPA.
 * It can be embedded directly into other MongoDB documents.
 * </p>
 */
@Profile("mongodb")
public class NameDataModel {

    /**
     * The name value stored within the document.
     */
    @Field("name")
    @NotNull
    @NotBlank
    private String name;

    /**
     * Default constructor required by Spring Data MongoDB.
     */
    protected NameDataModel() {
        // For MongoDB mapping only
    }

    /**
     * Constructs a new NameMongoDataModel with the given name.
     *
     * @param name the name value
     */
    public NameDataModel(String name) {
        this.name = name;
    }

    /**
     * Returns the name string.
     *
     * @return the name value
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name string.
     *
     * @param name the name value to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns a string representation of the name.
     *
     * @return the name as a string
     */
    @Override
    public String toString() {
        return name;
    }
}
