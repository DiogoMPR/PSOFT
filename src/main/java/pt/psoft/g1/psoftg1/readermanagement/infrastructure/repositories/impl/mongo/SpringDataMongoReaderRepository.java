package pt.psoft.g1.psoftg1.readermanagement.infrastructure.repositories.impl.mongo;

import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Mongo.ReaderDetailsMongoDataModel;
import pt.psoft.g1.psoftg1.readermanagement.services.ReaderBookCountDTO;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing {@link ReaderDetailsMongoDataModel} entities in a non-relational (MongoDB) database.
 * <p>
 * This interface extends {@link MongoRepository} and provides query methods for retrieving and filtering
 * reader details based on various attributes such as reader number, username, or phone number.
 * </p>
 */
@Profile("mongodb")
@Repository
public interface SpringDataMongoReaderRepository extends MongoRepository<ReaderDetailsMongoDataModel, String> {

    /**
     * Finds a reader by their unique reader number.
     *
     * @param readerNumber the reader's number
     * @return an {@link Optional} containing the reader details if found
     */
    @Query("{ 'readerNumber.readerNumber': ?0 }")
    Optional<ReaderDetailsMongoDataModel> findByReaderNumber(String readerNumber);

    /**
     * Finds all readers with a specific phone number.
     *
     * @param phoneNumber the phone number to search for
     * @return a list of readers matching the phone number
     */
    @Query("{ 'phoneNumber.phoneNumber': ?0 }")
    List<ReaderDetailsMongoDataModel> findByPhoneNumber(String phoneNumber);

    /**
     * Finds a reader by their username.
     *
     * @param username the reader's username
     * @return an {@link Optional} containing the reader details if found
     */
    @Query("{ 'reader.username': ?0 }")
    Optional<ReaderDetailsMongoDataModel> findByReaderUsername(String username);

    /**
     * Finds a reader by their user ID.
     *
     * @param userId the reader's user ID
     * @return an {@link Optional} containing the reader details if found
     */
    @Query("{ '_id': ?0 }")
    Optional<ReaderDetailsMongoDataModel> findByReaderId(String userId);

    /**
     * Counts the number of readers created in the current year.
     *
     * @return the count of readers created this year
     */
    @Query("{ 'createdAt': { $gte: ?0, $lte: ?1 } }")
    long countReadersCreatedBetween(LocalDate startOfYear, LocalDate endOfYear);

    /**
     * Retrieves the top readers based on the number of lendings made.
     * <p>
     * This query uses MongoDB aggregation to count lendings per reader.
     * </p>
     *
     * @param pageable pagination information
     * @return a paginated list of top readers
     */
    @Query("{}")
    Page<ReaderDetailsMongoDataModel> findAll(Pageable pageable);

    /**
     * Placeholder for retrieving top readers filtered by genre and date range.
     * <p>
     * To implement this feature in MongoDB, use an aggregation pipeline in a custom repository class.
     * </p>
     *
     * @param pageable pagination information
     * @param genre the genre to filter by (optional)
     * @param startDate start date for filtering lendings (optional)
     * @param endDate end date for filtering lendings (optional)
     * @return a paginated list of {@link ReaderBookCountDTO} objects
     */
    default Page<ReaderBookCountDTO> findTopByGenre(Pageable pageable, String genre, LocalDate startDate, LocalDate endDate) {
        throw new UnsupportedOperationException("Aggregation-based query must be implemented manually for MongoDB");
    }
}
