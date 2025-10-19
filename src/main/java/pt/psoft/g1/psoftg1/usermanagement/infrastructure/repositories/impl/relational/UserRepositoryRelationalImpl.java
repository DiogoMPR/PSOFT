package pt.psoft.g1.psoftg1.usermanagement.infrastructure.repositories.impl.relational;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import jakarta.persistence.criteria.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import lombok.RequiredArgsConstructor;
import pt.psoft.g1.psoftg1.shared.services.Page;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.mappers.impl.UserSQLMapper;
import pt.psoft.g1.psoftg1.usermanagement.model.Librarian;
import pt.psoft.g1.psoftg1.usermanagement.model.Reader;
import pt.psoft.g1.psoftg1.usermanagement.model.User;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.LibrarianSQLDataModel;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.ReaderSQLDataModel;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.UserSQLDataModel;
import pt.psoft.g1.psoftg1.usermanagement.repositories.UserRepository;
import pt.psoft.g1.psoftg1.usermanagement.services.SearchUsersQuery;

@Profile("jpa")
@Primary
@Repository
@RequiredArgsConstructor
public class UserRepositoryRelationalImpl implements UserRepository
{
    private final SpringDataUserRepository userRepo;
    private final UserSQLMapper userSQLMapper;
    private final EntityManager em;

    @Override
    public <S extends User> List<S> saveAll(Iterable<S> entities)
    {
        List<S> savedEntities = new ArrayList<>();

        List<UserSQLDataModel> userEntitiesToSave = new ArrayList<>();

        for (S entity : entities) {
            userEntitiesToSave.add(userSQLMapper.toEntity(entity));
        }

        for (UserSQLDataModel userEntity : userRepo.saveAll(userEntitiesToSave)) {
            savedEntities.add((S) userSQLMapper.toModel(userEntity));
        }


        return savedEntities;
    }

    @Override
    public <S extends User> S save(S entity)
    {
        if (entity instanceof Reader) {
            ReaderSQLDataModel readerEntity = userSQLMapper.toEntity((Reader) entity);
            ReaderSQLDataModel savedEntity = userRepo.save(readerEntity);
            return (S) userSQLMapper.toModel(savedEntity);

        } else if (entity instanceof Librarian) {
            LibrarianSQLDataModel librarianEntity = userSQLMapper.toEntity((Librarian) entity);
            LibrarianSQLDataModel savedEntity = userRepo.save(librarianEntity);
            return (S) userSQLMapper.toModel(savedEntity);

        } else if (entity instanceof User) {
            UserSQLDataModel userEntity = userSQLMapper.toEntity(entity);
            UserSQLDataModel savedEntity = userRepo.save(userEntity);
            return (S) userSQLMapper.toModel(savedEntity);
        }

        throw new IllegalArgumentException("Unsupported entity type: " + entity.getClass().getName());
    }

    @Override
    public Optional<User> findById(Long objectId)
    {
        Optional<UserSQLDataModel> entityOpt = userRepo.findById(objectId);
        if (entityOpt.isPresent())
        {
            return Optional.of(userSQLMapper.toModel(entityOpt.get()));
        }
        else
        {
            return Optional.empty();
        }
    }

    @Override
    public Optional<User> findByUsername(String username)
    {
        Optional<UserSQLDataModel> entityOpt = userRepo.findByUsername(username);
        if (entityOpt.isPresent())
        {
            return Optional.of(userSQLMapper.toModel(entityOpt.get()));
        }
        else
        {
            return Optional.empty();
        }
    }

    @Override
    public List<User> searchUsers(Page page, SearchUsersQuery query)
    {
        final CriteriaBuilder cb = em.getCriteriaBuilder();
        final CriteriaQuery<UserSQLDataModel> cq = cb.createQuery(UserSQLDataModel.class);
        final Root<UserSQLDataModel> root = cq.from(UserSQLDataModel.class);
        cq.select(root);

        final List<Predicate> where = new ArrayList<>();
        if (StringUtils.hasText(query.getUsername())) {
            where.add(cb.equal(root.get("username"), query.getUsername()));
        }
        if (StringUtils.hasText(query.getFullName())) {
            where.add(cb.like(root.get("fullName"), "%" + query.getFullName() + "%"));
        }

        // search using OR
        if (!where.isEmpty()) {
            cq.where(cb.or(where.toArray(new Predicate[0])));
        }

        cq.orderBy(cb.desc(root.get("createdAt")));

        final TypedQuery<UserSQLDataModel> q = em.createQuery(cq);
        q.setFirstResult((page.getNumber() - 1) * page.getLimit());
        q.setMaxResults(page.getLimit());

        List<User> users = new ArrayList<>();

        for (UserSQLDataModel userEntity : q.getResultList()) {
            users.add(userSQLMapper.toModel(userEntity));
        }

        return users;
    }

    @Override
    public List<User> findByNameName(String name)
    {
        List<User> users = new ArrayList<>();
        for (UserSQLDataModel r: userRepo.findByNameName(name))
        {
            users.add(userSQLMapper.toModel(r));
        }

        return users;
    }

    @Override
    public List<User> findByNameNameContains(String name)
    {
        List<User> users = new ArrayList<>();
        Iterable<UserSQLDataModel> all = userRepo.findAll();
        for (UserSQLDataModel u : all) {
            if (u.getName() != null && u.getName().getName() != null && u.getName().getName().contains(name)) {
                users.add(userSQLMapper.toModel(u));
            }
        }
        return users;
    }

    @Override
    public void delete(User user)
    {
        UserSQLDataModel entity = userSQLMapper.toEntity(user);
        userRepo.delete(entity);
    }
}