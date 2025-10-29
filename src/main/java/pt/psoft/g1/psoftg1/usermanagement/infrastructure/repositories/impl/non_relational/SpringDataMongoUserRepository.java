package pt.psoft.g1.psoftg1.usermanagement.infrastructure.repositories.impl.non_relational;

import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import pt.psoft.g1.psoftg1.exceptions.NotFoundException;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Mongo.UserMongoDataModel;

import java.util.List;
import java.util.Optional;

/**
 * MongoDB repository for managing {@link UserMongoDataModel} entities.
 * <p>
 * This repository provides CRUD operations and custom query methods
 * for accessing and managing user data stored in a MongoDB collection.
 * </p>
 *
 * <p>
 * Unlike the SQL implementation, this repository does not use caching
 * annotations, since caching in Mongo environments is usually managed
 * externally or at the service layer.
 * </p>
 *
 * <p>
 * This interface is automatically implemented by Spring Data MongoDB
 * at runtime and activated under the {@code "mongodb"} profile.
 * </p>
 */
@Repository
@Profile("mongodb")
public interface SpringDataMongoUserRepository extends MongoRepository<UserMongoDataModel, String> {

    /**
     * Saves all given users in the MongoDB collection.
     *
     * @param entities iterable collection of {@link UserMongoDataModel} entities to save
     * @param <S>      the concrete subtype of {@link UserMongoDataModel}
     * @return a {@link List} containing the saved entities
     */
    @Override
    <S extends UserMongoDataModel> List<S> saveAll(Iterable<S> entities);

    /**
     * Saves a single user entity in MongoDB.
     *
     * @param entity the {@link UserMongoDataModel} entity to save
     * @param <S>    the concrete subtype of {@link UserMongoDataModel}
     * @return the saved entity
     */
    @Override
    <S extends UserMongoDataModel> S save(S entity);

    /**
     * Retrieves a user by its MongoDB identifier.
     *
     * @param id the MongoDB document ID
     * @return an {@link Optional} containing the user if found, or empty otherwise
     */
    @Override
    Optional<UserMongoDataModel> findById(String id);

    /**
     * Retrieves a user by its MongoDB identifier or throws a {@link NotFoundException} if not found.
     * <p>
     * This method mimics the behavior of the SQL version to provide consistent API usage across persistence layers.
     * </p>
     *
     * @param id the MongoDB document ID
     * @return the found {@link UserMongoDataModel} if it exists and is enabled
     * @throws NotFoundException if the user is not found or disabled
     */
    default UserMongoDataModel getById(final String id) {
        final Optional<UserMongoDataModel> maybeUser = findById(id);
        return maybeUser
                .filter(UserMongoDataModel::isEnabled)
                .orElseThrow(() -> new NotFoundException(UserMongoDataModel.class, id));
    }

    /**
     * Finds a user by its unique username.
     *
     * @param username the username to search for
     * @return an {@link Optional} containing the user if found, or empty otherwise
     */
    Optional<UserMongoDataModel> findByUsername(String username);

    /**
     * Finds all users whose name matches the provided full name.
     * <p>
     * This query searches within the embedded {@code name.name} field of the {@link UserMongoDataModel}.
     * </p>
     *
     * @param name the full name of the user
     * @return a {@link List} of matching users
     */
    @Query("{ 'name.name': ?0 }")
    List<UserMongoDataModel> findByNameName(String name);
}
