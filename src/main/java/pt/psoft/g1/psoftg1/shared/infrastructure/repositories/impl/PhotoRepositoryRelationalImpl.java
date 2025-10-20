package pt.psoft.g1.psoftg1.shared.infrastructure.repositories.impl;

import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;
import pt.psoft.g1.psoftg1.shared.infrastructure.mappers.impl.PhotoEntityMapper;
import pt.psoft.g1.psoftg1.shared.repositories.PhotoRepository;

@Profile({"jpa","jpa_redis"})
@Primary
@RequiredArgsConstructor
@Repository
public class PhotoRepositoryRelationalImpl implements PhotoRepository
{
    private final SpringDataPhotoRepository photoRepository;
    private final PhotoEntityMapper photoEntityMapper;

    @Override
    public void deleteByPhotoFile(String photoFile)
    {
        photoRepository.deleteByPhotoFile(photoFile);
    }
}
