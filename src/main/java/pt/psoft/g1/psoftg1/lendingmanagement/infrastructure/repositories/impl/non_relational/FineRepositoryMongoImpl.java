package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.repositories.impl.non_relational;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.FineMongoDataModel;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.mappers.impl.FineMongoMapper;
import pt.psoft.g1.psoftg1.lendingmanagement.model.Fine;
import pt.psoft.g1.psoftg1.lendingmanagement.repositories.FineRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * MongoDB's implementation of the {@link pt.psoft.g1.psoftg1.lendingmanagement.repositories.FineRepository}.
 * <p>
 * This repository handles CRUD operations for {@link Fine} domain objects,
 * mapping them to {@link FineMongoDataModel} documents stored in MongoDB.
 * </p>
 *
 * <p>Active under the "mongo" Spring profile.</p>
 */
@Profile("mongodb")
@Primary
@Component
@RequiredArgsConstructor
public class FineRepositoryMongoImpl implements FineRepository {

    private final SpringDataFineMongoRepository fineRepo;
    private final FineMongoMapper fineMongoMapper;

    /**
     * Finds a fine by its associated lending ID.
     *
     * @param lendingId the ID of the associated lending
     * @return an Optional containing the Fine, or empty if not found
     */
    @Override
    public Optional<Fine> findByLendingNumber(String lendingId) {
        Optional<FineMongoDataModel> entityOpt = fineRepo.findByLendingId(lendingId);

        return entityOpt.map(dm -> fineMongoMapper.toDomain(dm, null));
    }

    /**
     * Retrieves all fines stored in MongoDB.
     *
     * @return an iterable collection of Fine objects
     */
    @Override
    public Iterable<Fine> findAll() {
        List<Fine> fines = new ArrayList<>();
        for (FineMongoDataModel f : fineRepo.findAll()) {
            Fine domain = fineMongoMapper.toDomain(f, null);
            if (domain != null) fines.add(domain);
        }
        return fines;
    }

    /**
     * Saves a fine to MongoDB.
     *
     * @param fine the Fine domain object to save
     * @return the saved Fine domain object
     */
    @Override
    public Fine save(Fine fine) {
        FineMongoDataModel dm = fineMongoMapper.toDataModel(fine);
        FineMongoDataModel saved = fineRepo.save(dm);
        return fineMongoMapper.toDomain(saved, fine.getLending());
    }

    /**
     * Deletes a fine from MongoDB.
     *
     * @param fine the fine to delete
     */
    public void delete(Fine fine) {
        FineMongoDataModel dm = fineMongoMapper.toDataModel(fine);
        fineRepo.delete(dm);
    }
}
