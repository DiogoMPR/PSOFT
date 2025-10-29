package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl;

import org.springframework.context.annotation.Profile;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.lendingmanagement.model.Lending;
import pt.psoft.g1.psoftg1.readermanagement.model.ReaderDetails;

import java.time.LocalDate;

/**
 * The {@code LendingMongoDataModel} class represents the non-relational data model
 * for persisting {@link Lending} entities in a MongoDB collection.
 * <p>
 * Each document in the {@code lending} collection corresponds to a single lending record,
 * associating a {@link Book} with a {@link ReaderDetails}, including start and return dates,
 * lending identifiers, and possible fine calculation data.
 *
 * <p>This class acts as a Data Transfer Object (DTO) between the domain layer
 * and the persistence layer, specifically adapted for MongoDB storage.
 */
@Profile("mongodb")
@Document(collection = "lending")
public class LendingMongoDataModel {

    @Id
    private String id;
    private String lendingNumber;
    private Book book;
    private ReaderDetails readerDetails;
    private LocalDate startDate;
    private LocalDate limitDate;
    private LocalDate returnedDate;
    private int fineValuePerDayInCents;

    /** Default constructor required by Spring Data and mappers. */
    public LendingMongoDataModel() {
    }

    /** Full constructor. */
    public LendingMongoDataModel(
            String id,
            String lendingNumber,
            Book book,
            ReaderDetails readerDetails,
            LocalDate startDate,
            LocalDate limitDate,
            LocalDate returnedDate,
            int fineValuePerDayInCents
    ) {
        this.id = id;
        this.lendingNumber = lendingNumber;
        this.book = book;
        this.readerDetails = readerDetails;
        this.startDate = startDate;
        this.limitDate = limitDate;
        this.returnedDate = returnedDate;
        this.fineValuePerDayInCents = fineValuePerDayInCents;
    }

    // --- Getters e Setters ---

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getLendingNumber() {
        return lendingNumber;
    }

    public void setLendingNumber(String lendingNumber) {
        this.lendingNumber = lendingNumber;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public ReaderDetails getReaderDetails() {
        return readerDetails;
    }

    public void setReaderDetails(ReaderDetails readerDetails) {
        this.readerDetails = readerDetails;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getLimitDate() {
        return limitDate;
    }

    public void setLimitDate(LocalDate limitDate) {
        this.limitDate = limitDate;
    }

    public LocalDate getReturnedDate() {
        return returnedDate;
    }

    public void setReturnedDate(LocalDate returnedDate) {
        this.returnedDate = returnedDate;
    }

    public int getFineValuePerDayInCents() {
        return fineValuePerDayInCents;
    }

    public void setFineValuePerDayInCents(int fineValuePerDayInCents) {
        this.fineValuePerDayInCents = fineValuePerDayInCents;
    }
}
