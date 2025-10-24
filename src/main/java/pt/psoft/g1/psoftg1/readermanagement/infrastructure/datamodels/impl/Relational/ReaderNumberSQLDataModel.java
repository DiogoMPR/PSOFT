package pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Relational;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
//import pt.psoft.g1.psoftg1.readermanagement.repositories.ReaderNumberDataModel;

import java.time.LocalDate;


@Embeddable
public class ReaderNumberSQLDataModel {
    @Column(name = "READER_NUMBER")
    private String readerNumber;

    public ReaderNumberSQLDataModel(int year, int number) {
        this.readerNumber = year + "/" + number;
    }

    public ReaderNumberSQLDataModel(int number) {
        this.readerNumber = LocalDate.now().getYear() + "/" + number;
    }

    public ReaderNumberSQLDataModel(String readerNumber) {
        this.readerNumber = readerNumber;
    }

    protected ReaderNumberSQLDataModel() {}

    public String toString() {
        return this.readerNumber;
    }
}
