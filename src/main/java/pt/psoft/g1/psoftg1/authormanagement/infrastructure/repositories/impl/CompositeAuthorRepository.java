package pt.psoft.g1.psoftg1.authormanagement.infrastructure.repositories.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pt.psoft.g1.psoftg1.authormanagement.api.AuthorLendingView;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorRepository;

import java.util.List;
import java.util.Optional;

@Slf4j
@RequiredArgsConstructor
public class CompositeAuthorRepository implements AuthorRepository {

    private final AuthorRepository primaryRepository;   // SQL (fonte de verdade)
    private final AuthorRepository cacheRepository;     // Redis (cache)

    @Override
    public Optional<Author> findByAuthorNumber(Long authorNumber) {
        // Tenta cache primeiro
        try {
            Optional<Author> cached = cacheRepository.findByAuthorNumber(authorNumber);
            if (cached.isPresent()) {
                log.debug("Cache hit for author: {}", authorNumber);
                return cached;
            }
        } catch (Exception e) {
            log.warn("Cache read failed for author {}: {}", authorNumber, e.getMessage());
        }
        
        // Cache miss - vai ao SQL
        log.debug("Cache miss for author: {}, fetching from primary", authorNumber);
        Optional<Author> fromPrimary = primaryRepository.findByAuthorNumber(authorNumber);
        
        // Actualiza cache se encontrou
        if (fromPrimary.isPresent()) {
            try {
                cacheRepository.save(fromPrimary.get());
                log.debug("Updated cache for author: {}", authorNumber);
            } catch (Exception e) {
                log.warn("Cache write failed for author {}: {}", authorNumber, e.getMessage());
            }
        }
        
        return fromPrimary;
    }

    @Override
    public Author save(Author author) {
        // Escreve primeiro no SQL (fonte de verdade)
        Author saved = primaryRepository.save(author);
        
        // Actualiza cache
        try {
            cacheRepository.save(saved);
            log.debug("Saved author {} to cache", saved.getAuthorNumber());
        } catch (Exception e) {
            log.warn("Cache write failed for author {}: {}", saved.getAuthorNumber(), e.getMessage());
            // Não falha - SQL é fonte de verdade
        }
        
        return saved;
    }

    @Override
    public void delete(Author author) {
        primaryRepository.delete(author);
        
        try {
            cacheRepository.delete(author);
            log.debug("Deleted author {} from cache", author.getAuthorNumber());
        } catch (Exception e) {
            log.warn("Cache delete failed for author {}: {}", author.getAuthorNumber(), e.getMessage());
        }
    }

    // Queries complexas sempre vão ao SQL
    @Override
    public Iterable<Author> findAll() {
        return primaryRepository.findAll();
    }

    @Override
    public List<Author> searchByNameName(String name) {
        return primaryRepository.searchByNameName(name);
    }

    @Override
    public List<Author> searchByNameNameStartsWith(String name) {
        return primaryRepository.searchByNameNameStartsWith(name);
    }

    @Override
    public Page<AuthorLendingView> findTopAuthorByLendings(Pageable pageableRules) {
        return primaryRepository.findTopAuthorByLendings(pageableRules);
    }

    @Override
    public List<Author> findCoAuthorsByAuthorNumber(Long authorNumber) {
        return primaryRepository.findCoAuthorsByAuthorNumber(authorNumber);
    }
}