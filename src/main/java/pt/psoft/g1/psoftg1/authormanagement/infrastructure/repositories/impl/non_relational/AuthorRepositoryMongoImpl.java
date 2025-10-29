package pt.psoft.g1.psoftg1.authormanagement.infrastructure.repositories.impl.non_relational;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.authormanagement.api.AuthorLendingView;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.mongo.AuthorMongoDataModel;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.mappers.impl.AuthorMongoMapper;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * MongoDB implementation of the {@link AuthorRepository} interface.
 * <p>
 * This repository handles persistence and queries for {@link Author} entities
 * using MongoDB as the data source. It relies on:
 * </p>
 * <ul>
 *     <li>{@link SpringDataAuthorMongoRepository} — Spring Data Mongo repository for basic CRUD operations</li>
 *     <li>{@link AuthorMongoMapper} — to map between domain and data model objects</li>
 *     <li>{@link MongoTemplate} — for custom queries and aggregation pipelines</li>
 * </ul>
 *
 * <p>
 * Active only when the Spring profile "mongo" is enabled.
 * </p>
 */
@Profile("mongodb")
@Primary
@Component
@RequiredArgsConstructor
public class AuthorRepositoryMongoImpl implements AuthorRepository {

    private final SpringDataAuthorMongoRepository mongoRepo;
    private final AuthorMongoMapper mongoMapper;
    private final MongoTemplate mongoTemplate;

    /**
     * Finds an {@link Author} by their unique author number.
     *
     * @param authorNumber unique numeric identifier of the author
     * @return an {@link Optional} containing the {@link Author} if found, otherwise empty
     */
    // String authorNumber
    @Override
    public Optional<Author> findByAuthorNumber(String authorNumber) {
        return mongoRepo.findByAuthorNumber(authorNumber)
                .map(mongoMapper::toDomain);
    }

    /**
     * Searches authors whose names start with the given string.
     *
     * @param name the prefix to match author names
     * @return a list of matching {@link Author} instances
     */
    @Override
    public List<Author> searchByNameNameStartsWith(String name) {
        List<Author> authors = new ArrayList<>();
        for (var mongoData : mongoRepo.searchByNameNameStartsWith(name)) {
            authors.add(mongoMapper.toDomain(mongoData));
        }
        return authors;
    }

    /**
     * Searches authors whose names exactly match the given string.
     *
     * @param name the exact name to search for
     * @return a list of authors with the given name
     */
    @Override
    public List<Author> searchByNameName(String name) {
        List<Author> authors = new ArrayList<>();
        for (var mongoData : mongoRepo.searchByNameName(name)) {
            authors.add(mongoMapper.toDomain(mongoData));
        }
        return authors;
    }

    /**
     * Saves an {@link Author} entity to the database.
     *
     * @param author the author to save
     * @return the saved author, mapped back to the domain model
     */
    @Override
    public Author save(Author author) {
        var mongoData = mongoMapper.toDataModel(author);
        var saved = mongoRepo.save(mongoData);
        return mongoMapper.toDomain(saved);
    }

    /**
     * Deletes an {@link Author} entity from the database.
     *
     * @param author the author to delete
     */
    @Override
    public void delete(Author author) {
        var mongoData = mongoMapper.toDataModel(author);
        mongoRepo.delete(mongoData);
    }

    /**
     * Retrieves all authors stored in the database.
     *
     * @return an iterable collection of all authors
     */
    @Override
    public Iterable<Author> findAll() {
        List<Author> authors = new ArrayList<>();
        for (var mongoData : mongoRepo.findAll()) {
            authors.add(mongoMapper.toDomain(mongoData));
        }
        return authors;
    }

    /**
     * Retrieves a paginated list of the top authors ranked by their total number of lendings.
     * <p>
     * This query uses MongoDB aggregation to:
     * </p>
     * <ul>
     *     <li>Join the "book_authors" and "lending" collections</li>
     *     <li>Count the number of lendings per author</li>
     *     <li>Sort authors by lending count in descending order</li>
     *     <li>Paginate the results based on {@link Pageable}</li>
     * </ul>
     *
     * @param pageableRules pagination rules (page number, size, etc.)
     * @return a {@link Page} of {@link AuthorLendingView} objects representing top authors
     */
    @Override
    public Page<AuthorLendingView> findTopAuthorByLendings(Pageable pageableRules) {
        Aggregation agg = Aggregation.newAggregation(
                Aggregation.lookup("book_authors", "_id", "authorNumber", "bookAuthors"),
                Aggregation.unwind("bookAuthors", true),
                Aggregation.lookup("lending", "bookAuthors.bookId", "bookId", "lendings"),
                Aggregation.unwind("lendings", true),
                Aggregation.group("name").count().as("lendings"),
                Aggregation.sort(Sort.by(Sort.Direction.DESC, "lendings")),
                Aggregation.skip((long) pageableRules.getPageNumber() * pageableRules.getPageSize()),
                Aggregation.limit(pageableRules.getPageSize())
        );

        List<AuthorLendingView> result = mongoTemplate.aggregate(agg, "author", AuthorLendingView.class)
                .getMappedResults();

        return new PageImpl<>(result, pageableRules, result.size());
    }

    /**
     * Finds all co-authors of a given author.
     * <p>
     * This query first retrieves all books associated with the given author number,
     * then finds other authors linked to the same books (excluding the given author).
     * </p>
     *
     * @param authorNumber unique numeric identifier of the author
     * @return a list of {@link Author} objects representing co-authors
     */
    @Override
    public List<Author> findCoAuthorsByAuthorNumber(String authorNumber) {
        Aggregation findBooks = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("authorNumber").is(authorNumber)),
                Aggregation.project("bookId")
        );
        List<String> bookIds = mongoTemplate.aggregate(findBooks, "book_authors", String.class)
                .getMappedResults();

        if (bookIds.isEmpty()) return new ArrayList<>();

        Aggregation coAuthorsAgg = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("bookId").in(bookIds)
                        .and("authorNumber").ne(authorNumber)),
                Aggregation.lookup("author", "authorNumber", "_id", "authorDetails"),
                Aggregation.unwind("authorDetails", true),
                Aggregation.replaceRoot("authorDetails"),
                Aggregation.group("_id", "name", "bio", "photoURI", "version")
        );

        List<AuthorMongoDataModel> coAuthorModels =
                mongoTemplate.aggregate(coAuthorsAgg, "book_authors", AuthorMongoDataModel.class)
                        .getMappedResults();

        List<Author> coAuthors = new ArrayList<>();
        for (var model : coAuthorModels) {
            coAuthors.add(mongoMapper.toDomain(model));
        }
        return coAuthors;
    }
}
