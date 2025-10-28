package pt.psoft.g1.psoftg1.usermanagement.infrastructure.repositories.impl.non_relational;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import pt.psoft.g1.psoftg1.shared.services.Page;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Mongo.UserMongoDataModel;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.mappers.impl.UserMongoMapper;
import pt.psoft.g1.psoftg1.usermanagement.model.User;
import pt.psoft.g1.psoftg1.usermanagement.repositories.UserRepository;
import pt.psoft.g1.psoftg1.usermanagement.services.SearchUsersQuery;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


/**
 * MongoDB's implementation of {@link UserRepository}.
 * <p>
 * Provides persistence operations for {@link User} entities stored in a MongoDB database.
 * This implementation mirrors {@link pt.psoft.g1.psoftg1.usermanagement.infrastructure.repositories.impl.relational.UserRepositoryRelationalImpl},
 * but uses {@link SpringDataMongoUserRepository} instead of JPA and EntityManager.
 * </p>
 */
@Profile("mongodb")
@Primary
@Repository
@RequiredArgsConstructor
public class UserMongoRepositoryImpl implements UserRepository {

    private final SpringDataMongoUserRepository mongoRepository;
    private final UserMongoMapper userMongoMapper;

    /**
     * Saves multiple {@link User} entities into MongoDB.
     *
     * @param entities iterable collection of {@link User} entities to be persisted
     * @param <S>      the concrete subtype of {@link User}
     * @return a {@link List} of the saved entities
     */
    @Override
    public <S extends User> List<S> saveAll(Iterable<S> entities) {
        List<UserMongoDataModel> dataModels =
                ((List<S>) entities).stream()
                        .map(userMongoMapper::toEntity)
                        .collect(Collectors.toList());

        List<UserMongoDataModel> saved = mongoRepository.saveAll(dataModels);

        return (List<S>) saved.stream()
                .map(userMongoMapper::toModel)
                .collect(Collectors.toList());
    }

    /**
     * Saves a single {@link User} entity into MongoDB.
     *
     * @param entity the {@link User} entity to be persisted
     * @param <S>    the concrete subtype of {@link User}
     * @return the persisted entity
     */
    @Override
    public <S extends User> S save(S entity) {
        UserMongoDataModel saved = mongoRepository.save(userMongoMapper.toEntity(entity));
        return (S) userMongoMapper.toModel(saved);
    }

    /**
     * Finds a user by its numeric identifier.
     * <p>
     * MongoDB uses string-based IDs; therefore, the provided {@code Long} ID
     * is converted to a string for querying.
     * </p>
     *
     * @param objectId the numeric user ID
     * @return an {@link Optional} containing the found user, or empty if none was found
     */
    //@Override
    public Optional<User> findById(String objectId) {
        return mongoRepository.findById(objectId)
                .map(userMongoMapper::toModel);
    }

    /**
     * Retrieves a user by ID or throws a {@link pt.psoft.g1.psoftg1.exceptions.NotFoundException} if not found or disabled.
     *
     * @param id the user ID
     * @return the found and enabled {@link User}
     * @throws pt.psoft.g1.psoftg1.exceptions.NotFoundException if no enabled user exists with the given ID
     */
    @Override
    public User getById(String id) {
        UserMongoDataModel entity = mongoRepository.getById(id);
        return userMongoMapper.toModel(entity);
    }

    /**
     * Finds a user by its unique username.
     *
     * @param username the username to search for
     * @return an {@link Optional} containing the found user, or empty otherwise
     */
    @Override
    public Optional<User> findByUsername(String username) {
        return mongoRepository.findByUsername(username)
                .map(userMongoMapper::toModel);
    }

    /**
     * Finds users whose full name matches the specified value.
     *
     * @param name the full name to search for
     * @return a list of {@link User} entities matching the provided name
     */
    @Override
    public List<User> findByNameName(String name) {
        return mongoRepository.findByNameName(name)
                .stream()
                .map(userMongoMapper::toModel)
                .collect(Collectors.toList());
    }

    /**
     * Finds users whose name contains the given substring.
     * <p>
     * This implementation performs in-memory filtering.
     * For better performance, consider using a MongoDB regex query instead.
     * </p>
     *
     * @param name the substring to look for within user names
     * @return a list of users whose names contain the given substring
     */
    @Override
    public List<User> findByNameNameContains(String name) {
        return mongoRepository.findAll().stream()
                .filter(u -> u.getName() != null && u.getName().getName().contains(name))
                .map(userMongoMapper::toModel)
                .collect(Collectors.toList());
    }

    /**
     * Deletes a given {@link User} entity from MongoDB.
     *
     * @param user the {@link User} entity to delete
     */
    @Override
    public void delete(User user) {
        mongoRepository.delete(userMongoMapper.toEntity(user));
    }

    /**
     * Searches for users matching the given {@link SearchUsersQuery}.
     * <p>
     * This method performs a paginated in-memory search.
     * For large datasets, consider implementing a Mongo query-based filter.
     * </p>
     *
     * @param page  pagination information
     * @param query the search criteria
     * @return a list of users matching the query and pagination settings
     */

    @Override
    public List<User> searchUsers(Page page, SearchUsersQuery query) {
        int offset = (page.getNumber() - 1) * page.getLimit();

        return mongoRepository.findAll().stream()
                .map(userMongoMapper::toModel)
                .filter(u -> query.getFullName() == null ||
                        (u.getName() != null && u.getName().getName().contains(query.getFullName())))
                .skip(offset)
                .limit(page.getLimit())
                .collect(Collectors.toList());
    }
}
