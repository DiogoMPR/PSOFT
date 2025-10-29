package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.repositories.impl.non_relational;

import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.FineMongoDataModel;

import java.util.Optional;

/**
 * Spring Data MongoDB repository for managing {@link FineMongoDataModel} entities.
 * <p>
 * Provides standard CRUD operations and a custom query for finding fines
 * based on the associated lending ID.
 * </p>
 *
 * <p>Used internally by the persistence layer to access fine data in MongoDB.</p>
 */
@Profile("mongodb")
@Repository
public interface SpringDataFineMongoRepository extends MongoRepository<FineMongoDataModel, String> {

    /**
     * Finds a fine by its associated lending ID.
     *
     * @param lendingId the ID of the associated lending
     * @return an {@link Optional} containing the found {@link FineMongoDataModel}, or empty if not found
     */
    @Query("{ 'lendingId': ?0 }")
    Optional<FineMongoDataModel> findByLendingId(String lendingId);
}
