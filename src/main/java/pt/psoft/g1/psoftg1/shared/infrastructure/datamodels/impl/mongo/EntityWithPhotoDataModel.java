package pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.mongo;

import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.lang.Nullable;

/**
 * Abstract base class for MongoDB entities that can have an associated photo.
 */
@Profile("mongodb")
@Primary
@Document
public class EntityWithPhotoDataModel {

    /**
     * Reference to the photo document associated with this entity.
     * May be null if no photo is assigned.
     */
    @Nullable
    @DBRef(lazy = true)
    private PhotoDataModel photo;

    /**
     * Default constructor (required by Spring Data).
     */
    protected EntityWithPhotoDataModel() { }

    /**
     * Constructor that assigns a photo model.
     *
     * @param photo the photo model to associate
     */
    public EntityWithPhotoDataModel(PhotoDataModel photo) {
        setPhotoInternal(photo);
    }

    /**
     * Gets the associated photo document.
     *
     * @return the photo or null if not set
     */
    @Nullable
    public PhotoDataModel getPhoto() {
        return photo;
    }

    /**
     * Sets the associated photo document.
     *
     * @param photo the photo to set
     */
    public void setPhoto(PhotoDataModel photo) {
        this.photo = photo;
    }

    /**
     * Internal setter for assigning a photo document directly.
     *
     * @param photoModel the photo model
     */
    protected void setPhotoInternal(PhotoDataModel photoModel) {
        this.photo = photoModel;
    }

    /**
     * Internal setter for assigning a photo via its URI string.
     *
     * @param photoURI the URI of the photo to associate
     */
    protected void setPhotoInternal(String photoURI) {
        setPhotoInternal(new PhotoDataModel(photoURI));
    }
}
