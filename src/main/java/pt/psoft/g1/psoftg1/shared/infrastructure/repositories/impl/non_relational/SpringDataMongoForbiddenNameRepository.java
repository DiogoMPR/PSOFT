package pt.psoft.g1.psoftg1.shared.infrastructure.repositories.impl.non_relational;

import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.mongo.ForbiddenNameDataModel;

/**
 * MongoDB repository interface for managing {@link ForbiddenNameDataModel} entities.
 * <p>
 * Provides basic CRUD operations and supports query derivation for forbidden names.
 * This repository mirrors the behavior of the relational JPA equivalent to maintain
 * architectural consistency across persistence profiles.
 * </p>
 */
@Profile("mongodb")
@Repository
public interface SpringDataMongoForbiddenNameRepository extends MongoRepository<ForbiddenNameDataModel, String> {

    /**
     * Deletes a forbidden name document by its value.
     *
     * @param forbiddenName the forbidden name string to delete
     */
    @Transactional
    void deleteByForbiddenName(String forbiddenName);
}
