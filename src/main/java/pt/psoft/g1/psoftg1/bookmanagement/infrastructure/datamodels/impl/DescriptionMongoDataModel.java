package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl;

import jakarta.validation.constraints.Size;
import org.springframework.context.annotation.Profile;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * MongoDB's representation of a book's description.
 * <p>
 * This class stores the book description as a standalone document or an embedded subdocument
 * within the BookMongoDataModel collection.
 * </p>
 */
@Profile("mongodb")
@Document(collection = "book_descriptions")
public class DescriptionMongoDataModel {

    private static final int DESC_MAX_LENGTH = 4096;

    /**
     * Unique identifier for the description document.
     */
    @Id
    private String id;

    /**
     * Text content of the book's description.
     */
    @Size(max = DESC_MAX_LENGTH)
    @Field("description")
    private String description;

    /**
     * Constructs a new description with the specified text.
     *
     * @param description textual description of the book
     */
    public DescriptionMongoDataModel(String description) {
        setDescription(description);
    }

    /**
     * Default constructor for MongoDB deserialization.
     */
    protected DescriptionMongoDataModel() {}

    /**
     * Sets the description text.
     *
     * @param description textual content (max 4096 characters)
     */
    private void setDescription(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
