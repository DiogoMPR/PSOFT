package pt.psoft.g1.psoftg1.authormanagement.infrastructure.repositories.impl.non_relational;

import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.mongo.AuthorMongoDataModel;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data MongoDB repository for {@link AuthorMongoDataModel}.
 * <p>
 * This interface provides CRUD operations automatically through Spring Data MongoDB
 * and declares custom query methods for author lookups by name and author number.
 * </p>
 */
@Profile("mongodb")
@Repository
public interface SpringDataAuthorMongoRepository extends MongoRepository<AuthorMongoDataModel, String> {

    /**
     * Finds an author by its numeric author number.
     *
     * @param authorNumber the unique numeric identifier of the author
     * @return an Optional containing the author if found, or empty otherwise
     */
    @Query("{ '_id' : ?0 }")
    Optional<AuthorMongoDataModel> findByAuthorNumber(String authorNumber);

    /**
     * Finds all authors whose name starts with the given prefix (case-insensitive).
     *
     * @param name the starting letters of the author's name
     * @return a list of matching authors
     */
    @Query("{ 'name.name' : { $regex: '^?0', $options: 'i' } }")
    List<AuthorMongoDataModel> searchByNameNameStartsWith(String name);

    /**
     * Finds all authors with the exact given name (case-insensitive).
     *
     * @param name the full name of the author
     * @return a list of matching authors
     */
    @Query("{ 'name.name' : { $regex: ?0, $options: 'i' } }")
    List<AuthorMongoDataModel> searchByNameName(String name);
}
