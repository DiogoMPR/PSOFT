package pt.psoft.g1.psoftg1.shared.infrastructure.repositories.impl.non_relational;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import pt.psoft.g1.psoftg1.shared.repositories.PhotoRepository;

/**
 * MongoDB's implementation of the {@link PhotoRepository} interface.
 * <p>
 * Provides data access operations for photo documents stored in MongoDB.
 * This implementation mirrors the behavior of the relational JPA version
 * to maintain consistency across persistence profiles.
 * </p>
 */
@Profile("mongodb")
@Primary
@RequiredArgsConstructor
@Repository
public class PhotoMongoRepositoryImpl implements PhotoRepository {

    private final SpringDataMongoPhotoRepository photoRepository;

    /**
     * Deletes a photo document by its file path.
     *
     * @param photoFile the file path of the photo to delete
     */
    @Override
    public void deleteByPhotoFile(String photoFile) {
        photoRepository.deleteByPhotoFile(photoFile);
    }
}
