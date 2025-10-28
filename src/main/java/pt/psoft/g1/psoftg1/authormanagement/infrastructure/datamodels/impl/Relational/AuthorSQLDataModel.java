package pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.Relational;

import org.hibernate.StaleObjectStateException;

import jakarta.persistence.*;
import lombok.Getter;
import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorDataModel;
import pt.psoft.g1.psoftg1.authormanagement.services.UpdateAuthorRequest;
import pt.psoft.g1.psoftg1.exceptions.ConflictException;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.EntityWithPhotoDataModel;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.NameSQLDataModel;

@Entity
public class AuthorSQLDataModel extends EntityWithPhotoDataModel implements AuthorDataModel {
    
    @Id
    @Column(name = "AUTHOR_NUMBER", nullable = false, updatable = false)
    @Getter
    private String authorNumber;

    @Version
    private Long version;

    @Embedded
    private NameSQLDataModel name;

    @Embedded
    private BioSQLDataModel bio;

    public AuthorSQLDataModel(String name, String bio, String photoURI) {
        setName(name);
        setBio(bio);
        setPhotoInternal(photoURI);
    }

    public AuthorSQLDataModel(String authorNumber, String name, String bio, String photoURI, Long version) {
        this.authorNumber = authorNumber;
        setName(name);
        setBio(bio);
        setPhotoInternal(photoURI);
        this.version = version != null ? version : 0L;
    }

    protected AuthorSQLDataModel() {
        // for ORM only
    }

    // Getters e setters
    public Long getVersion() { return version; }

    public void setId(String id){
        this.authorNumber = id;
    }
    public String getName() { return this.name != null ? this.name.toString() : null; }
    public void setName(String name) { this.name = new NameSQLDataModel(name); }
    public String getBio() { return this.bio != null ? this.bio.toString() : null; }
    public void setBio(String bio) { this.bio = new BioSQLDataModel(bio); }
    public String getPhotoURI() { return this.photo != null ? this.photo.getPhotoFile() : null; }
    public void setPhotoURI(String photoURI) { setPhotoInternal(photoURI); }

    // Métodos de negócio (mantém)
    public void applyPatch(final long desiredVersion, final UpdateAuthorRequest request) {
        if (this.version != desiredVersion)
            throw new StaleObjectStateException("Object was already modified by another user", this.authorNumber);
        if (request.getName() != null)
            setName(request.getName());
        if (request.getBio() != null)
            setBio(request.getBio());
        if(request.getPhotoURI() != null)
            setPhotoInternal(request.getPhotoURI());
    }

    public void removePhoto(long desiredVersion) {
        if(desiredVersion != this.version) {
            throw new ConflictException("Provided version does not match latest version of this object");
        }
        setPhotoInternal(null);
    }
}
