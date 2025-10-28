package pt.psoft.g1.psoftg1.authormanagement.infrastructure.repositories.impl.relational_redis;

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
import pt.psoft.g1.psoftg1.authormanagement.api.AuthorLendingView;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.Redis.AuthorRedisDataModel;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.Relational.AuthorSQLDataModel;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.mappers.impl.AuthorRedisMapper;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.mappers.impl.AuthorSQLMapper;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.repositories.impl.relational.SpringDataAuthorRepository;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorRepository;
import pt.psoft.g1.psoftg1.shared.services.idGeneration.IdGenerationService;

@Slf4j
@Profile("jpa_redis")
@Primary
@Component
@RequiredArgsConstructor
public class AuthorRepositoryRedisImpl implements AuthorRepository {
    
    private final SpringDataAuthorRepository sqlRepo;
    private final RedisAuthorSpringRepo redisRepo;
    private final AuthorSQLMapper sqlMapper;
    private final AuthorRedisMapper redisMapper;
    private final IdGenerationService generationService;

    @Override
    public Optional<Author> findByAuthorNumber(String authorNumber) {
        log.debug("Finding author by number: {}", authorNumber);
        
        // 1. Tenta cache Redis primeiro
        try {
            Optional<AuthorRedisDataModel> cached = redisRepo.findById(authorNumber);
            if (cached.isPresent()) {
                log.debug("Cache hit for author: {}", authorNumber);
                return Optional.of(redisMapper.toDomain(cached.get()));
            }
        } catch (Exception e) {
            log.warn("Cache read failed for author {}: {}", authorNumber, e.getMessage());
        }

        // 2. Cache miss - vai ao SQL
        Optional<AuthorSQLDataModel> fromSql = sqlRepo.findByAuthorNumber(authorNumber);
        if (fromSql.isPresent()) {
            Author author = sqlMapper.toDomain(fromSql.get());
            
            // 3. Actualiza cache Redis
            try {
                AuthorRedisDataModel redisData = (AuthorRedisDataModel) redisMapper.toDataModel(author);
                redisRepo.save(redisData);
                log.debug("Cache updated for author: {}", authorNumber);
            } catch (Exception e) {
                log.warn("Cache write failed for author {}: {}", authorNumber, e.getMessage());
            }
            
            return Optional.of(author);
        }
        
        return Optional.empty();
    }

    @Override
    public Author save(Author author) {
        log.debug("Saving author: {}", author.getAuthorNumber());
        
        // 1. Escreve no SQL (fonte de verdade)
        AuthorSQLDataModel sqlData = (AuthorSQLDataModel) sqlMapper.toDataModel(author);
        AuthorSQLDataModel saved = sqlRepo.save(sqlData);
        Author savedAuthor = sqlMapper.toDomain(saved);
        
        // 2. Actualiza cache Redis
        try {
            AuthorRedisDataModel redisData = (AuthorRedisDataModel) redisMapper.toDataModel(savedAuthor);
            redisRepo.save(redisData);
            log.debug("Cache updated after save for author: {}", savedAuthor.getAuthorNumber());
        } catch (Exception e) {
            log.warn("Cache write failed for author {}: {}", savedAuthor.getAuthorNumber(), e.getMessage());
        }
        
        return savedAuthor;
    }

    @Override
    public void delete(Author author) {
        log.debug("Deleting author: {}", author.getAuthorNumber());
        
        // 1. Remove do SQL
        AuthorSQLDataModel sqlData = (AuthorSQLDataModel) sqlMapper.toDataModel(author);
        sqlRepo.delete(sqlData);
        
        // 2. Remove do cache Redis
        try {
            if (author.getAuthorNumber() != null) {
                redisRepo.deleteById(author.getAuthorNumber());
                log.debug("Cache deleted for author: {}", author.getAuthorNumber());
            }
        } catch (Exception e) {
            log.warn("Cache delete failed for author {}: {}", author.getAuthorNumber(), e.getMessage());
        }
    }

    @Override
    public Iterable<Author> findAll() {
        // Operações de listagem sempre vão ao SQL (não faz sentido cachear tudo)
        List<Author> authors = new ArrayList<>();
        for (AuthorSQLDataModel sqlData : sqlRepo.findAll()) {
            authors.add(sqlMapper.toDomain(sqlData));
        }
        return authors;
    }

    @Override
    public List<Author> searchByNameNameStartsWith(String name) {
        // Buscas sempre vão ao SQL
        List<Author> authors = new ArrayList<>();
        for (AuthorSQLDataModel sqlData : sqlRepo.searchByNameNameStartsWith(name)) {
            authors.add(sqlMapper.toDomain(sqlData));
        }
        return authors;
    }

    @Override
    public List<Author> searchByNameName(String name) {
        // Buscas sempre vão ao SQL
        List<Author> authors = new ArrayList<>();
        for (AuthorSQLDataModel sqlData : sqlRepo.searchByNameName(name)) {
            authors.add(sqlMapper.toDomain(sqlData));
        }
        return authors;
    }

    @Override
    public Page<AuthorLendingView> findTopAuthorByLendings(Pageable pageableRules) {
        // Queries complexas sempre vão ao SQL
        return sqlRepo.findTopAuthorByLendings(pageableRules);
    }

    @Override
    public List<Author> findCoAuthorsByAuthorNumber(String authorNumber) {
        // Queries relacionais sempre vão ao SQL
        List<Author> authors = new ArrayList<>();
        for (AuthorSQLDataModel sqlData : sqlRepo.findCoAuthorsByAuthorNumber(authorNumber)) {
            authors.add(sqlMapper.toDomain(sqlData));
        }
        return authors;
    }
}
