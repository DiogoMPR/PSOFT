package pt.psoft.g1.psoftg1.genremanagement.infrastructure.repositories.impl.relational_redis;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pt.psoft.g1.psoftg1.bookmanagement.services.GenreBookCountDTO;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreRedisDataModel;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreSQLDataModel;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.mappers.impl.GenreRedisMapper;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.mappers.impl.GenreSQLMapper;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.repositories.impl.relational.SpringDataGenreRepository;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;
import pt.psoft.g1.psoftg1.genremanagement.repositories.GenreRepository;
import pt.psoft.g1.psoftg1.genremanagement.services.GenreLendingsDTO;
import pt.psoft.g1.psoftg1.genremanagement.services.GenreLendingsPerMonthDTO;

@Slf4j
@Profile("jpa_redis")
@Primary
@Component
@RequiredArgsConstructor
public class GenreRepositoryRedisImpl implements GenreRepository {

    private final SpringDataGenreRepository sqlRepo;
    private final RedisGenreSpringRepo redisRepo;
    private final GenreSQLMapper sqlMapper;
    private final GenreRedisMapper redisMapper;

    @Override
    public Optional<Genre> findByString(String genreName) {
        log.debug("Finding genre by name: {}", genreName);

        // 1) Procura no cache Redis
        try {
            for (GenreRedisDataModel r : redisRepo.findAll()) {
                if (r.getGenre() != null && r.getGenre().equalsIgnoreCase(genreName)) {
                    Genre cached = redisMapper.toDomain(r);
                    log.debug("Genre {} found in Redis cache", genreName);
                    return Optional.of(cached);
                }
            }
        } catch (Exception e) {
            log.warn("Redis read failed (findByString): {}", e.getMessage());
        }

        // 2) Fallback para SQL
        Optional<GenreSQLDataModel> fromSql = sqlRepo.findByString(genreName);
        if (fromSql.isPresent()) {
            Genre g = sqlMapper.toDomain(fromSql.get());
            
            // 3) Atualiza cache
            try {
                GenreRedisDataModel redisData = redisMapper.toDataModel(g);
                redisRepo.save(redisData);
                log.debug("Genre {} cached in Redis", genreName);
            } catch (Exception e) {
                log.warn("Redis write failed while caching genre {}: {}", genreName, e.getMessage());
            }
            return Optional.of(g);
        }

        return Optional.empty();
    }

    @Override
    public Genre save(Genre genre) {
        log.debug("Saving genre: {}", genre.getGenre());

        // 1) Salva no SQL
        GenreSQLDataModel sqlData = sqlMapper.toDataModel(genre);
        GenreSQLDataModel saved = sqlRepo.save(sqlData);
        Genre savedModel = sqlMapper.toDomain(saved);

        // 2) Atualiza cache
        try {
            GenreRedisDataModel redisData = redisMapper.toDataModel(savedModel);
            redisRepo.save(redisData);
            log.debug("Genre {} cached in Redis after save", savedModel.getGenre());
        } catch (Exception e) {
            log.warn("Redis write failed after saving genre {}: {}", savedModel.getGenre(), e.getMessage());
        }

        return savedModel;
    }

    @Override
    public void delete(Genre genre) {
        log.debug("Deleting genre: {}", genre.getGenre());
        
        // 1) Deleta do SQL
        GenreSQLDataModel sqlData = sqlMapper.toDataModel(genre);
        sqlRepo.delete(sqlData);

        // 2) Remove do cache
        try {
            if (genre.getPk() != null) {
                redisRepo.deleteById(String.valueOf(genre.getPk()));
                log.debug("Genre {} removed from Redis cache", genre.getPk());
            }
        } catch (Exception e) {
            log.warn("Redis delete failed for genre {}: {}", genre.getPk(), e.getMessage());
        }
    }

    @Override
    public Iterable<Genre> findAll() {
        List<Genre> genres = new ArrayList<>();
        for (GenreSQLDataModel sqlData : sqlRepo.findAll()) {
            genres.add(sqlMapper.toDomain(sqlData));
        }
        return genres;
    }

    @Override
    public Page<GenreBookCountDTO> findTop5GenreByBookCount(Pageable pageable) {
        return sqlRepo.findTop5GenreByBookCount(pageable);
    }

    // NOTE:
    // These methods previously delegated to GenreRepositoryRelationalImpl (EntityManager based).
    // That concrete bean is not available under the jpa_redis profile. To keep the Redis impl
    // self-contained (like AuthorRepositoryRedisImpl), we do not inject the relational implementation.
    // Currently we return empty lists and log a warning so application does not fail.
    // If you need the original complex queries, either:
    //  - add "jpa" to active profiles (so relational impl beans are registered), or
    //  - implement equivalent queries in SpringDataGenreRepository and call them here.
    @Override
    public List<GenreLendingsPerMonthDTO> getLendingsPerMonthLastYearByGenre() {
        log.warn("Relational implementation for lendings per month is not available under 'jpa_redis'. Returning empty list.");
        return new ArrayList<>();
    }

    @Override
    public List<GenreLendingsDTO> getAverageLendingsInMonth(java.time.LocalDate month, pt.psoft.g1.psoftg1.shared.services.Page page) {
        log.warn("Relational implementation for average lendings is not available under 'jpa_redis'. Returning empty list.");
        return new ArrayList<>();
    }

    @Override
    public List<GenreLendingsPerMonthDTO> getLendingsAverageDurationPerMonth(java.time.LocalDate startDate, java.time.LocalDate endDate) {
        log.warn("Relational implementation for average duration per month is not available under 'jpa_redis'. Returning empty list.");
        return new ArrayList<>();
    }
}
