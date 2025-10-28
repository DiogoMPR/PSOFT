package pt.psoft.g1.psoftg1.genremanagement.infrastructure.repositories.impl.non_relational;

import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import pt.psoft.g1.psoftg1.bookmanagement.services.GenreBookCountDTO;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreMongoDataModel;

import java.util.List;
import java.util.Optional;

/**
 * MongoDB repository for {@link GenreMongoDataModel} entities.
 * <p>
 * This repository provides query methods equivalent to those available
 * in the SQL-based {@code SpringDataGenreRepository}, adapted to the
 * document-oriented MongoDB model.
 * </p>
 *
 * <p>Spring Data automatically implements the defined queries at runtime.</p>
 */
@Profile("mongodb")
@Repository
public interface SpringDataGenreMongoRepository extends MongoRepository<GenreMongoDataModel, String> {

    /**
     * Retrieves all genres stored in the MongoDB collection.
     *
     * @return a list of all {@link GenreMongoDataModel} documents
     */
    @Query("{}")
    List<GenreMongoDataModel> findAllGenres();

    /**
     * Finds a genre by its string name.
     *
     * @param genreName the name of the genre to search for
     * @return an {@link Optional} containing the found genre, or empty if none found
     */
    @Query("{ 'genre': ?0 }")
    Optional<GenreMongoDataModel> findByString(String genreName);

    /**
     * Aggregates book counts per genre, returning the top 5 genres
     * ordered by number of associated books.
     * <p>
     * This aggregation assumes a MongoDB collection named "book"
     * where each document contains a field {@code genre} referencing
     * the genre name.
     * </p>
     *
     * @param pageable a {@link Pageable} object to limit and sort the results
     * @return a page of {@link GenreBookCountDTO} representing the most popular genres
     */
    @Aggregation(pipeline = {
            "{ $lookup: { from: 'book', localField: 'genre', foreignField: 'genre.genre', as: 'books' } }",
            "{ $project: { genre: 1, bookCount: { $size: '$books' } } }",
            "{ $sort: { bookCount: -1 } }",
            "{ $limit: 5 }"
    })
    List<GenreBookCountDTO> findTop5GenreByBookCount(Pageable pageable);
}
