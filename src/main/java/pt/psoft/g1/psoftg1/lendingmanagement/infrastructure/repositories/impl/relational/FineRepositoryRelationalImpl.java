package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.repositories.impl.relational;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;

import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.mappers.impl.FineSQLMapper;
import pt.psoft.g1.psoftg1.lendingmanagement.model.Fine;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.FineSQLDataModel;
import pt.psoft.g1.psoftg1.lendingmanagement.repositories.FineRepository;

@Profile("jpa")
@Primary
@RequiredArgsConstructor
@Repository
public class FineRepositoryRelationalImpl implements FineRepository
{
    private final SpringDataFineRepository fineRepo;
    private final FineSQLMapper fineSQLMapper;

    @Override
    public Optional<Fine> findByLendingNumber(String lendingNumber)
    {
        Optional<FineSQLDataModel> entityOpt = fineRepo.findByLendingNumber(lendingNumber);
        if (entityOpt.isPresent())
        {
            return Optional.ofNullable(fineSQLMapper.toDomain(entityOpt.get()));
        }
        else
        {
            return Optional.empty();
        }
    }

    @Override
    public Iterable<Fine> findAll()
    {
        List<Fine> fines = new ArrayList<>();
        for (FineSQLDataModel f: fineRepo.findAll())
        {
            Fine m = fineSQLMapper.toDomain(f);
            if (m != null) fines.add(m);
        }

        return fines;
    }

    @Override
    public Fine save(Fine fine)
    {
        pt.psoft.g1.psoftg1.lendingmanagement.repositories.FineDataModel dm = fineSQLMapper.toDataModel(fine);
        FineSQLDataModel saved = fineRepo.save((FineSQLDataModel) dm);
        return fineSQLMapper.toDomain(saved);
    }

}
