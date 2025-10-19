package pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl;

import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Entity
@Profile("jpa")
@Primary
public class PhotoDataModel {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long pk;

    @NotNull
    @Getter
    @Setter
    private String photoFile;

    protected PhotoDataModel() { }

    public PhotoDataModel(String photoFile)
    {
        setPhotoFile(photoFile);
    }
}
