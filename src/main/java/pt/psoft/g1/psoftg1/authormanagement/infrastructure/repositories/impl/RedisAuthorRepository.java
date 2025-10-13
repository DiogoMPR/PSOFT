package pt.psoft.g1.psoftg1.authormanagement.infrastructure.repositories.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;
import pt.psoft.g1.psoftg1.authormanagement.api.AuthorLendingView;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public interface RedisAuthorRepository extends AuthorRepository, CrudRepository<Author, Long> {
    
    @Override
    default Optional<Author> findByAuthorNumber(Long authorNumber) {
        return findById(authorNumber);
    }

    @Override
    default List<Author> searchByNameNameStartsWith(String name) {
        return StreamSupport.stream(findAll().spliterator(), false)
                .filter(author -> author.getName() != null && 
                         author.getName().toLowerCase().startsWith(name.toLowerCase()))
                .collect(Collectors.toList());
    }

    @Override
    default List<Author> searchByNameName(String name) {
        return StreamSupport.stream(findAll().spliterator(), false)
                .filter(author -> author.getName() != null && 
                         author.getName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
    }

    @Override
    default Page<AuthorLendingView> findTopAuthorByLendings(Pageable pageableRules) {
        // Para Redis, implementação simplificada (sem relacionamentos complexos)
        return new PageImpl<>(List.of(), pageableRules, 0);
    }

    @Override
    default List<Author> findCoAuthorsByAuthorNumber(Long authorNumber) {
        // Para Redis, implementação simplificada (sem relacionamentos complexos)
        return List.of();
    }
}