package pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.mongo;

import org.springframework.context.annotation.Profile;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorDataModel;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.mongo.EntityWithPhotoDataModel;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.mongo.NameDataModel;

/**
 * Data model representation of an {@code Author} entity stored in MongoDB.
 * <p>
 * This class serves as a plain data transfer object (DTO) between the domain layer
 * and the MongoDB persistence layer. It does not contain any business logic,
 * only the fields required to store and retrieve author data.
 * </p>
 *
 * <p>
 * The mapping between {@link pt.psoft.g1.psoftg1.authormanagement.model.Author}
 * and this MongoDB data model is typically handled by
 * {@code AuthorMongoMapper}.
 * </p>
 */
@Profile("mongodb")
@Document(collection = "author")
public class AuthorMongoDataModel extends EntityWithPhotoDataModel implements AuthorDataModel {

    /**
     * Unique identifier for the author. Corresponds to the {@code authorNumber}
     * in the domain model.
     */
    @Id
    private String authorNumber;

    /**
     * Version number used for optimistic locking and concurrency control.
     */
    private long version;

    /**
     * Author's name.
     */
    private NameDataModel name;

    /**
     * Short biography or description of the author.
     */
    private BioMongoDataModel bio;

    /**
     * URI or file path of the author's photo.
     */
    private String photoURI;

    // Default constructor required for MongoDB mapping
    public AuthorMongoDataModel() {
    }

    /**
     * Full constructor for creating an {@code AuthorMongoDataModel} instance.
     *
     * @param authorNumber unique author identifier
     * @param version      entity version
     * @param name         author's name
     * @param bio          author's biography
     * @param photoURI     URI or file path of the author's photo
     */
    public AuthorMongoDataModel(String authorNumber, long version, NameDataModel name, BioMongoDataModel bio, String photoURI) {
        this.authorNumber = authorNumber;
        this.version = version;
        this.name = name;
        this.bio = bio;
        this.photoURI = photoURI;
    }

    /**
     * Returns the unique author number.
     *
     * @return author number as a {@link String}
     */
    public String getAuthorNumber() {
        return authorNumber;
    }

    /**
     * Sets the author number.
     *
     * @param authorNumber unique author identifier
     */
    public void setAuthorNumber(String authorNumber) {
        this.authorNumber = authorNumber;
    }

    /**
     * Returns the current version of the author entity.
     *
     * @return version number
     */
    public Long getVersion() {
        return version;
    }

    /**
     * Sets the version number of the author entity.
     *
     * @param version version number
     */
    public void setVersion(long version) {
        this.version = version;
    }

    /**
     * Returns the author's name.
     *
     * @return author's name
     */
    public String getName() {
        return this.name != null ? this.name.toString() : null;
    }

    /**
     * Sets the author's name.
     *
     * @param name author's name
     */
    public void setName(NameDataModel name) {
        this.name = name;
    }

    /**
     * Returns the author's biography.
     *
     * @return author's biography
     */
    public String getBio() {
        return this.bio != null ? this.bio.toString() : null;
    }

    /**
     * Sets the author's biography.
     *
     * @param bio author's biography
     */
    public void setBio(BioMongoDataModel bio) {
        this.bio = bio;
    }

    /**
     * Returns the URI or file path of the author's photo.
     *
     * @return photo URI or file path
     */
    public String getPhotoURI() {
        return photoURI;
    }

    /**
     * Sets the URI or file path of the author's photo.
     *
     * @param photoURI photo URI or file path
     */
    public void setPhotoURI(String photoURI) {
        this.photoURI = photoURI;
    }
}
