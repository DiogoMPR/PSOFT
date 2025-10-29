package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.repositories.impl.non_relational;

import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookMongoDataModel;

import java.util.List;
import java.util.Optional;

/**
 * MongoDB repository for managing {@link BookMongoDataModel} entities.
 *
 * <p>Provides query methods for finding, filtering, and searching
 * books stored in a MongoDB collection.</p>
 *
 * <p>Extends {@link MongoRepository} to inherit common CRUD operations.</p>
 */
@Profile("mongodb")
@Repository
public interface SpringDataBookMongoRepository extends MongoRepository<BookMongoDataModel, String> {

    /**
     * Finds a book by its ISBN (unique).
     *
     * @param isbn the ISBN of the book
     * @return an optional BookMongoDataModel
     */
    @Query("{ 'isbn.isbn' : ?0 }")
    Optional<BookMongoDataModel> findByIsbn(String isbn);

    /**
     * Searches for books whose title matches exactly the provided string.
     *
     * @param title the title to match
     * @return list of books with the exact title
     */
    @Query("{ 'title.title' : { $regex: '^' + ?0 + '$', $options: 'i' } }")
    List<BookMongoDataModel> findByTitle(String title);

    /**
     * Searches for books whose title starts with the given prefix.
     *
     * <p>Uses a MongoDB regular expression equivalent of LIKE 'prefix%'</p>
     */
    @Query("{ 'title.title': { $regex: '^?0', $options: 'i' } }")
    List<BookMongoDataModel> findByTitleStartsWith(String prefix);

    /**
     * Finds all books that belong to a given genre.
     *
     * @param genreName the genre name
     * @return list of books from that genre
     */
    @Query("{ 'genre.genre' : ?0 }")
    List<BookMongoDataModel> findByGenre(String genreName);

    /**
     * Finds all books written by a given author.
     *
     * @param authorNumber the author's numeric identifier
     * @return list of books authored by the given author
     */

    @Query("{ 'authorNumbers': ?0 }")
    List<BookMongoDataModel> findByAuthorNumber(String authorNumber);
}
