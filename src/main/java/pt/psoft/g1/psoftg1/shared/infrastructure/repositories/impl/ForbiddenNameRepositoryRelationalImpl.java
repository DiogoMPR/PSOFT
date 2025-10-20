package pt.psoft.g1.psoftg1.shared.infrastructure.repositories.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;
import pt.psoft.g1.psoftg1.shared.infrastructure.mappers.impl.ForbiddenNameEntityMapper;
import pt.psoft.g1.psoftg1.shared.model.ForbiddenName;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.ForbiddenNameDataModel;
import pt.psoft.g1.psoftg1.shared.repositories.ForbiddenNameRepository;

@Profile({"jpa","jpa_redis"})
@Primary
@RequiredArgsConstructor
@Repository
public class ForbiddenNameRepositoryRelationalImpl implements ForbiddenNameRepository
{
    private final SpringDataForbiddenNameRepository forbiddenNameRepository;
    private final ForbiddenNameEntityMapper forbiddenNameEntityMapper;

    @Override
    public Iterable<ForbiddenName> findAll()
    {
        List<ForbiddenName> fn = new ArrayList<>();
        for (ForbiddenNameDataModel f: forbiddenNameRepository.findAll())
        {
            fn.add(forbiddenNameEntityMapper.toModel(f));
        }

        return fn;
    }

    @Override
    public List<ForbiddenName> findByForbiddenNameIsContained(String pat)
    {
        List<ForbiddenName> fn = new ArrayList<>();
        for (ForbiddenNameDataModel f: forbiddenNameRepository.findByForbiddenNameIsContained(pat))
        {
            fn.add(forbiddenNameEntityMapper.toModel(f));
        }

        return fn;
    }

    @Override
    public ForbiddenName save(ForbiddenName forbiddenName)
    {
        return forbiddenNameEntityMapper.toModel(forbiddenNameRepository.save(forbiddenNameEntityMapper.toEntity(forbiddenName)));
    }

    @Override
    public Optional<ForbiddenName> findByForbiddenName(String forbiddenName)
    {
        Optional<ForbiddenNameDataModel> entityOpt = forbiddenNameRepository.findByForbiddenName(forbiddenName);
        if (entityOpt.isPresent())
        {
            return Optional.of(forbiddenNameEntityMapper.toModel(entityOpt.get()));
        }
        else
        {
            return Optional.empty();
        }
    }

    @Override
    public int deleteForbiddenName(String forbiddenName)
    {
        return forbiddenNameRepository.deleteForbiddenName(forbiddenName);
    }

}
