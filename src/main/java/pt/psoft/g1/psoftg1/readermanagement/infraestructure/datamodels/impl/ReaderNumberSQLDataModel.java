package pt.psoft.g1.psoftg1.readermanagement.infraestructure.datamodels.impl;

import jakarta.persistence.*;
import java.io.Serializable;

import pt.psoft.g1.psoftg1.readermanagement.repositories.ReaderNumberDataModel;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.Primary;

@Embeddable
@Profile("jpa")
@Primary
public class ReaderNumberSQLDataModel implements ReaderNumberDataModel, Serializable {

    // kept for interface compatibility but not persisted as its own column in the parent entity
    @Transient
    private Long pk; // kept as field to satisfy interface, but not a DB id for this embeddable

    @jakarta.persistence.Column(name = "READER_NUMBER")
    private String readerNumber;

    protected ReaderNumberSQLDataModel() {}

    public ReaderNumberSQLDataModel(String readerNumber) {
        this.readerNumber = readerNumber;
    }

    public Long getPk() {
        return pk;
    }

    public void setPk(Long pk) {
        this.pk = pk;
    }

    @Override
    public String getReaderNumber() {
        return readerNumber;
    }

    @Override
    public void setReaderNumber(String readerNumber) {
        this.readerNumber = readerNumber;
    }
}
