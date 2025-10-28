package pt.psoft.g1.psoftg1.shared.infrastructure.repositories.impl.non_relational;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.mongo.ForbiddenNameDataModel;
import pt.psoft.g1.psoftg1.shared.infrastructure.mappers.impl.ForbiddenNameEntityMongoMapper;
import pt.psoft.g1.psoftg1.shared.model.ForbiddenName;
import pt.psoft.g1.psoftg1.shared.repositories.ForbiddenNameRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * MongoDB's implementation of the {@link ForbiddenNameRepository} interface.
 * <p>
 * Provides CRUD operations for managing forbidden names in a MongoDB collection.
 * This implementation mirrors the relational JPA version while leveraging
 * MongoDB’s document-oriented data access via Spring Data.
 * </p>
 */
@Profile("mongodb")
@Primary
@Repository
@RequiredArgsConstructor
public class ForbiddenNameMongoRepositoryImpl implements ForbiddenNameRepository {

    private final SpringDataMongoForbiddenNameRepository forbiddenNameRepository;
    private final ForbiddenNameEntityMongoMapper forbiddenNameEntityMongoMapper;

    /**
     * Retrieves all forbidden names from the MongoDB collection.
     *
     * @return an iterable collection of {@link ForbiddenName} objects
     */
    @Override
    public Iterable<ForbiddenName> findAll() {
        List<ForbiddenName> names = new ArrayList<>();
        for (ForbiddenNameDataModel f : forbiddenNameRepository.findAll()) {
            names.add(forbiddenNameEntityMongoMapper.toModel(f));
        }
        return names;
    }

    /**
     * Finds all forbidden names containing a given substring.
     *
     * @param pat the substring pattern to search for
     * @return a list of {@link ForbiddenName} objects matching the pattern
     */
    @Override
    public List<ForbiddenName> findByForbiddenNameIsContained(String pat) {
        List<ForbiddenName> results = new ArrayList<>();
        for (ForbiddenNameDataModel f : forbiddenNameRepository.findAll()) {
            if (f.getForbiddenName() != null && f.getForbiddenName().contains(pat)) {
                results.add(forbiddenNameEntityMongoMapper.toModel(f));
            }
        }
        return results;
    }

    /**
     * Saves a forbidden name document to the MongoDB collection.
     *
     * @param forbiddenName the domain model to persist
     * @return the saved {@link ForbiddenName} model
     */
    @Override
    public ForbiddenName save(ForbiddenName forbiddenName) {
        ForbiddenNameDataModel savedEntity = forbiddenNameRepository.save(
                forbiddenNameEntityMongoMapper.toEntity(forbiddenName)
        );
        return forbiddenNameEntityMongoMapper.toModel(savedEntity);
    }

    /**
     * Finds a forbidden name document by its exact value.
     *
     * @param forbiddenName the forbidden name to find
     * @return an {@link Optional} containing the matching {@link ForbiddenName} if found
     */
    @Override
    public Optional<ForbiddenName> findByForbiddenName(String forbiddenName) {
        Optional<ForbiddenNameDataModel> entityOpt =
                forbiddenNameRepository.findAll()
                        .stream()
                        .filter(f -> f.getForbiddenName() != null &&
                                f.getForbiddenName().equalsIgnoreCase(forbiddenName))
                        .findFirst();

        return entityOpt.map(forbiddenNameEntityMongoMapper::toModel);
    }

    /**
     * Deletes a forbidden name document by its value.
     *
     * @param forbiddenName the forbidden name string to delete
     * @return 1 if a document was deleted, 0 otherwise
     */
    @Override
    public int deleteForbiddenName(String forbiddenName) {
        Optional<ForbiddenNameDataModel> entityOpt =
                forbiddenNameRepository.findAll()
                        .stream()
                        .filter(f -> f.getForbiddenName().equalsIgnoreCase(forbiddenName))
                        .findFirst();

        if (entityOpt.isPresent()) {
            forbiddenNameRepository.delete(entityOpt.get());
            return 1;
        }
        return 0;
    }
}
