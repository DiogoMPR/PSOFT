package pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.mongo;

import jakarta.validation.constraints.NotNull;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * MongoDB data model representing a photo entity.
 * <p>
 * This class is the MongoDB equivalent of {@code PhotoDataModel} used in JPA.
 * It stores a reference (e.g., URI, path, or filename) to a photo file.
 * </p>
 */
@Document(collection = "photos")
@Profile("mongodb")
@Primary
public class PhotoDataModel {

    /**
     * The unique identifier for this photo document.
     */
    @Id
    private String id;

    /**
     * The file path or URI of the stored photo.
     */
    @NotNull
    private String photoFile;

    /**
     * Default constructor required by Spring Data MongoDB.
     */
    protected PhotoDataModel() {
        // For MongoDB mapping only
    }

    /**
     * Constructs a new {@code PhotoMongoDataModel} with the given file path or URI.
     *
     * @param photoFile the file path or URI of the photo
     */
    public PhotoDataModel(String photoFile) {
        this.photoFile = photoFile;
    }

    /**
     * Returns the document ID.
     *
     * @return the ID of this photo
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the file path or URI of the stored photo.
     *
     * @return the photo file path or URI
     */
    public String getPhotoFile() {
        return photoFile;
    }

    /**
     * Sets the file path or URI of the stored photo.
     *
     * @param photoFile the photo file path or URI to set
     */
    public void setPhotoFile(String photoFile) {
        this.photoFile = photoFile;
    }
}
