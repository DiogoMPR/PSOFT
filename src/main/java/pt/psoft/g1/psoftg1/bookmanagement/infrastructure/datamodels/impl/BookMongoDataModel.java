package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl;

import lombok.Getter;
import lombok.Setter;
import org.springframework.context.annotation.Profile;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreMongoDataModel;

import java.util.ArrayList;
import java.util.List;

/**
 * MongoDB data model for storing book entities.
 * <p>
 * This class represents how books are stored in a MongoDB collection.
 * It mirrors the SQL data model structure but uses MongoDB-specific annotations.
 * </p>
 */
@Getter
@Setter
@Document(collection = "book")
@Profile("mongodb")
public class BookMongoDataModel {

    /**
     * Unique identifier for the book document in MongoDB.
     */
    @Id
    private String id;

    /**
     * Version number for optimistic locking.
     */
    @Field("version")
    private long version;

    /**
     * International Standard Book Number (ISBN).
     */
    @Field("isbn")
    private IsbnMongoDataModel isbn;

    /**
     * Title of the book.
     */
    @Field("title")
    private TitleMongoDataModel title;

    /**
     * Description or summary of the book.
     */
    @Field("description")
    private DescriptionMongoDataModel description;

    /**
     * Genre associated with the book.
     */
    @Field("genre")
    private GenreMongoDataModel genre;

    /**
     * List of author identifiers (numeric IDs).
     */
    @Field("authorNumbers")
    private List<String> authorNumbers = new ArrayList<>();

    /**
     * URI pointing to the book's cover photo or image.
     */
    @Field("photoURI")
    private String photoURI;

    /**
     * Default protected constructor required by MongoDB for object mapping.
     */
    protected BookMongoDataModel() {
        // Required by MongoDB mapping
    }

    /**
     * Constructs a new {@code BookMongoDataModel} with the given parameters.
     *
     * @param id             unique MongoDB identifier
     * @param isbn           book ISBN
     * @param title          title of the book
     * @param description    book description
     * @param genre          associated genre data model
     * @param authorNumbers  list of author IDs
     * @param photoURI       URI for the book's photo
     * @param version        version number for concurrency control
     */
    public BookMongoDataModel(String id, IsbnMongoDataModel isbn, TitleMongoDataModel title, DescriptionMongoDataModel description,
                              GenreMongoDataModel genre, List<String> authorNumbers,
                              String photoURI, long version) {
        this.id = id;
        this.isbn = isbn;
        this.title = title;
        this.description = description;
        this.genre = genre;
        this.authorNumbers = authorNumbers != null ? authorNumbers : new ArrayList<>();
        this.photoURI = photoURI;
        this.version = version;
    }
}
