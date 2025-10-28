package pt.psoft.g1.psoftg1.authormanagement.infrastructure.repositories.impl.relational;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.authormanagement.api.AuthorLendingView;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.Relational.AuthorSQLDataModel;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.mappers.impl.AuthorSQLMapper;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorRepository;
import pt.psoft.g1.psoftg1.configuration.factories.IdGeneration.IIdGenerationStrategyFactory;
import pt.psoft.g1.psoftg1.shared.services.idGeneration.IIdGenerationStrategy;

@Profile("jpa")
@Primary
@Component
@RequiredArgsConstructor
public class AuthorRepositoryRelationalImpl implements AuthorRepository {
    
    private final SpringDataAuthorRepository sqlRepo;
    private final AuthorSQLMapper sqlMapper;
    private final IIdGenerationStrategyFactory idGenerationStrategyFactory;

    @Override
    public Optional<Author> findByAuthorNumber(String authorNumber) {
        return sqlRepo.findByAuthorNumber(authorNumber)
                .map(sqlMapper::toDomain);
    }

    @Override
    public List<Author> searchByNameNameStartsWith(String name) {
        List<Author> authors = new ArrayList<>();
        for (AuthorSQLDataModel sqlData : sqlRepo.searchByNameNameStartsWith(name)) {
            authors.add(sqlMapper.toDomain(sqlData));
        }
        return authors;
    }

    @Override
    public List<Author> searchByNameName(String name) {
        List<Author> authors = new ArrayList<>();
        for (AuthorSQLDataModel sqlData : sqlRepo.searchByNameName(name)) {
            authors.add(sqlMapper.toDomain(sqlData));
        }
        return authors;
    }

    @Override
    public Author save(Author author) {
        AuthorSQLDataModel sqlData = (AuthorSQLDataModel) sqlMapper.toDataModel(author);
        System.out.println("Olá " + sqlData.getAuthorNumber().toString());
        AuthorSQLDataModel saved = sqlRepo.save(sqlData);
        return sqlMapper.toDomain(saved);
    }

    @Override
    public void delete(Author author) {
        AuthorSQLDataModel sqlData = (AuthorSQLDataModel) sqlMapper.toDataModel(author);
        sqlRepo.delete(sqlData);
    }

    @Override
    public Iterable<Author> findAll() {
        List<Author> authors = new ArrayList<>();
        for (AuthorSQLDataModel sqlData : sqlRepo.findAll()) {
            authors.add(sqlMapper.toDomain(sqlData));
        }
        return authors;
    }

    @Override
    public Page<AuthorLendingView> findTopAuthorByLendings(Pageable pageableRules) {
        return sqlRepo.findTopAuthorByLendings(pageableRules);
    }

    @Override
    public List<Author> findCoAuthorsByAuthorNumber(String authorNumber) {
        List<Author> authors = new ArrayList<>();
        for (AuthorSQLDataModel sqlData : sqlRepo.findCoAuthorsByAuthorNumber(authorNumber)) {
            authors.add(sqlMapper.toDomain(sqlData));
        }
        return authors;
    }
}
