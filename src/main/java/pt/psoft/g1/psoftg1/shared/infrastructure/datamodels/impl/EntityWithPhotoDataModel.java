package pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl;

import jakarta.annotation.Nullable;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Profile("jpa")
@Primary
@Getter
@MappedSuperclass
public abstract class EntityWithPhotoDataModel{
    @Nullable
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "photo_id",  nullable = true)
    @Getter
    @Setter
    private PhotoDataModel photo;

    protected EntityWithPhotoDataModel() { }

    public EntityWithPhotoDataModel(PhotoDataModel photo)
    {
        setPhotoInternal(photo);
    }

    protected void setPhotoInternal(PhotoDataModel photoModel)
    {
        this.photo = photoModel;
    }
    protected void setPhotoInternal(String photoURI)
    {
        setPhotoInternal(new PhotoDataModel(photoURI));
    }
}
