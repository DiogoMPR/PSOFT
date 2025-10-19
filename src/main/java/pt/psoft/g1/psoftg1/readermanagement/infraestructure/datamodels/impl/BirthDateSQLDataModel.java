package pt.psoft.g1.psoftg1.readermanagement.infraestructure.datamodels.impl;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDate;

import pt.psoft.g1.psoftg1.readermanagement.repositories.BirthDateDataModel;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.Primary;

@Embeddable
@Profile("jpa")
@Primary
public class BirthDateSQLDataModel implements BirthDateDataModel, Serializable {

    @Transient
    private Long pk;

    private LocalDate birthDate;

    protected BirthDateSQLDataModel() {}

    public BirthDateSQLDataModel(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    @Override
    public Long getPk() {
        return pk;
    }

    @Override
    public void setPk(Long pk) {
        this.pk = pk;
    }

    @Override
    public LocalDate getBirthDate() {
        return birthDate;
    }

    @Override
    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }
}