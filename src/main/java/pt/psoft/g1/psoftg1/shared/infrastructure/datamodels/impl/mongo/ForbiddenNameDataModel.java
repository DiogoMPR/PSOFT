package pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.mongo;


import jakarta.validation.constraints.Size;
import org.bson.types.ObjectId;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * MongoDB data model representing a forbidden name.
 */
@Profile("mongodb")
@Primary
@Document(collection = "forbidden_names")
public class ForbiddenNameDataModel {

    /**
     * The unique identifier for this forbidden name document.
     */
    @Id
    private ObjectId id;

    /**
     * The forbidden name string.
     */
    @Size(min = 1)
    private String forbiddenName;

    /**
     * Default constructor required by Spring Data.
     */
    protected ForbiddenNameDataModel() {
        // For MongoDB mapping only
    }

    /**
     * Constructs a new ForbiddenNameMongoDataModel with the given name.
     *
     * @param forbiddenName the name that should be marked as forbidden
     */
    public ForbiddenNameDataModel(String forbiddenName) {
        setForbiddenName(forbiddenName);
    }

    /**
     * Gets the MongoDB document ID.
     *
     * @return the document ID
     */
    public ObjectId getId() {
        return id;
    }

    /**
     * Gets the forbidden name.
     *
     * @return the forbidden name string
     */
    public String getForbiddenName() {
        return forbiddenName;
    }

    /**
     * Sets the forbidden name.
     *
     * @param forbiddenName the name to set as forbidden
     */
    public void setForbiddenName(String forbiddenName) {
        this.forbiddenName = forbiddenName;
    }
}
