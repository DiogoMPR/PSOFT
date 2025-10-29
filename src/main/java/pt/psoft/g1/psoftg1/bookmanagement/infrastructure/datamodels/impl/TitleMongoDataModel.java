package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.context.annotation.Profile;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * MongoDB representation of a book title.
 * <p>
 * This class encapsulates the book title information, ensuring validation and
 * safe persistence in MongoDB. It can be used as an embedded subdocument or
 * a standalone collection entry.
 * </p>
 */
@Profile("mongodb")
@Document(collection = "book_titles")
public class TitleMongoDataModel {

    private static final int TITLE_MAX_LENGTH = 128;

    /**
     * Unique identifier for the title document.
     */
    @Id
    private String id;

    /**
     * Title of the book.
     * Must be non-blank and up to 128 characters.
     */
    @NotBlank(message = "Title cannot be blank")
    @Size(min = 1, max = TITLE_MAX_LENGTH)
    @Field("title")
    private String title;

    /**
     * Constructs a new {@code TitleMongoDataModel} with the given title.
     *
     * @param title the book title
     */
    public TitleMongoDataModel(String title) {
        this.title = title;
    }

    /**
     * Default constructor required for MongoDB deserialization.
     */
    protected TitleMongoDataModel() {}

    public String getTitle() {
        return title;
    }
}
