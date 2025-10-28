package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.repositories.impl.non_relational;

import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.LendingMongoDataModel;

import java.util.List;
import java.util.Optional;

/**
 * MongoDB repository interface for managing {@link LendingMongoDataModel} documents.
 * <p>
 * This repository provides access methods for performing CRUD operations
 * and simple custom queries on the {@code lending} collection.
 * </p>
 *
 * <p>Queries that require aggregation (such as averages or yearly statistics)
 * should be implemented using a custom repository and the {@code MongoTemplate} API.</p>
 */
@Profile("mongodb")
@Repository
public interface SpringDataLendingMongoRepository extends MongoRepository<LendingMongoDataModel, String> {

    /**
     * Finds a lending document by its natural identifier ({@code lendingNumber}).
     *
     * @param lendingNumber the natural key of the lending (e.g., "2025/42")
     * @return an {@link Optional} containing the matching lending document, or empty if not found
     */
    Optional<LendingMongoDataModel> findByLendingNumber(String lendingNumber);

    /**
     * Lists all lendings associated with a specific reader and book ISBN.
     *
     * @param readerNumber the reader’s unique number
     * @param isbn         the book’s ISBN code
     * @return a list of matching lending documents
     */
    @Query("{ 'book.isbn.isbn': ?1, 'readerDetails.readerNumber.readerNumber': ?0 }")
    List<LendingMongoDataModel> listByReaderNumberAndIsbn(String readerNumber, String isbn);

    /**
     * Lists all outstanding lendings (not yet returned) for a given reader.
     *
     * @param readerNumber the reader’s unique number
     * @return a list of lendings where {@code returnedDate} is {@code null}
     */
    @Query("{ 'readerDetails.readerNumber.readerNumber': ?0, 'returnedDate': null }")
    List<LendingMongoDataModel> listOutstandingByReaderNumber(String readerNumber);
}
