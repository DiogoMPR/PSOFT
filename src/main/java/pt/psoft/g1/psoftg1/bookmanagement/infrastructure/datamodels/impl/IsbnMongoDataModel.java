package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.context.annotation.Profile;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * MongoDB representation of a book's ISBN.
 * <p>
 * This class encapsulates the ISBN value as a document or embedded subdocument
 * within the BookMongoDataModel collection.
 * </p>
 */
@Profile("mongodb")
@Document(collection = "book_isbns")
public class IsbnMongoDataModel {

    /**
     * Unique identifier for the ISBN document.
     */
    @Id
    private String id;

    /**
     * ISBN value — must contain between 10 and 13 characters.
     */
    @NotNull
    @Size(min = 10, max = 13)
    @Field("isbn")
    private String isbn;

    /**
     * Constructs a new ISBN with the specified value.
     *
     * @param isbn the ISBN string
     */
    public IsbnMongoDataModel(String isbn) {
        setIsbn(isbn);
    }

    /**
     * Default constructor for MongoDB deserialization.
     */
    protected IsbnMongoDataModel() {}

    /**
     * Sets the ISBN value.
     *
     * @param isbn ISBN string (10–13 characters)
     */
    private void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getIsbn() {
        return isbn;
    }
}
