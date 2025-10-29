package pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Mongo;

import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * MongoDB data model representing the {@code ReaderNumber} value object.
 * <p>
 * This class is used for persistence in the MongoDB {@code reader} collection.
 * It stores the unique identifier of a reader in the format {@code "YYYY/number"}.
 * </p>
 */
@Profile("mongodb")

public class ReaderNumberMongoDataModel {

    /**
     * The string representation of the reader number,
     * typically formatted as {@code "YYYY/number"}.
     */
    @Field("readerNumber")
    private String readerNumber;

    /**
     * Default constructor for frameworks that require it (e.g., Spring Data).
     */
    public ReaderNumberMongoDataModel() {}

    /**
     * Constructs a new {@code ReaderNumberMongoDataModel} with the specified reader number.
     *
     * @param readerNumber the string representation of the reader number (e.g., {@code "2025/1234"}).
     */
    public ReaderNumberMongoDataModel(String readerNumber) {
        this.readerNumber = readerNumber;
    }

    /**
     * Returns the reader number string.
     *
     * @return the reader number (e.g., {@code "2025/1234"}).
     */
    public String getReaderNumber() {
        return readerNumber;
    }

    /**
     * Sets the reader number.
     *
     * @param readerNumber the reader number string to set (e.g., {@code "2025/1234"}).
     */
    public void setReaderNumber(String readerNumber) {
        this.readerNumber = readerNumber;
    }
}
