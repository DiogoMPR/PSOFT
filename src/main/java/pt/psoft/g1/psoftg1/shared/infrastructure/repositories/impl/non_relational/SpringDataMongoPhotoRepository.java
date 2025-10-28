package pt.psoft.g1.psoftg1.shared.infrastructure.repositories.impl.non_relational;

import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.mongo.PhotoDataModel;

/**
 * MongoDB repository interface for managing {@link PhotoDataModel} entities.
 * <p>
 * Provides CRUD operations and custom query methods for photo documents.
 * This interface mirrors the relational {@code SpringDataPhotoRepository},
 * ensuring consistent behavior across persistence profiles.
 * </p>
 */
@Profile("mongodb")
@Repository
public interface SpringDataMongoPhotoRepository extends MongoRepository<PhotoDataModel, String> {

    /**
     * Deletes a photo document by its file path.
     *
     * @param photoFile the photo file path to delete
     */
    @Transactional
    void deleteByPhotoFile(String photoFile);
}
