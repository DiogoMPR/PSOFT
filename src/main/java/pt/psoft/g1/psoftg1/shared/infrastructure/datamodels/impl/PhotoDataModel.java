package pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.nio.file.Path;

@Entity
@Table(name = "photo")
@Getter
@Setter
public class PhotoDataModel {
    @Id
    @GeneratedValue(strategy= GenerationType.AUTO)
    private Long pk;

    @NotNull
    @Column(name = "photo_file", nullable = false)
    @Setter
    @Getter
    private String photoFile;

    protected PhotoDataModel (){}

    public PhotoDataModel (Path photoPath){
        setPhotoFile(photoPath.toString());
    }

    public PhotoDataModel(String photoURI) {
        this.photoFile = photoURI;
    }
}
