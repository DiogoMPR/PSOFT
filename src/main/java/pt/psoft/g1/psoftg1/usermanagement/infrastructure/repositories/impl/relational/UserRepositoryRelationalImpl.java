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
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Relational.LibrarianSQLDataModel;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Relational.ReaderSQLDataModel;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Relational.UserSQLDataModel;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.mappers.impl.UserSQLMapper;
import pt.psoft.g1.psoftg1.usermanagement.model.Librarian;
import pt.psoft.g1.psoftg1.usermanagement.model.Reader;
import pt.psoft.g1.psoftg1.usermanagement.model.User;
import pt.psoft.g1.psoftg1.usermanagement.repositories.UserRepository;
import pt.psoft.g1.psoftg1.usermanagement.services.SearchUsersQuery;

@Profile("jpa")
@Primary
@Repository
@RequiredArgsConstructor
public class UserRepositoryRelationalImpl implements UserRepository {
    private final SpringDataUserRepository userRepo;
    private final UserSQLMapper userSQLMapper;
    private final EntityManager em;

    @Override
    public <S extends User> List<S> saveAll(Iterable<S> entities) {
        List<S> savedEntities = new ArrayList<>();
        List<UserSQLDataModel> userEntitiesToSave = new ArrayList<>();

        for (S entity : entities) {
            userEntitiesToSave.add(userSQLMapper.toDataModel(entity));
        }

        for (UserSQLDataModel userEntity : userRepo.saveAll(userEntitiesToSave)) {
            savedEntities.add((S) userSQLMapper.toDomain(userEntity));
        }
        return savedEntities;
    }

    @Override
    public <S extends User> S save(S entity) {
        UserSQLDataModel userEntity = userSQLMapper.toDataModel(entity);
        UserSQLDataModel savedEntity = userRepo.save(userEntity);
        return (S) userSQLMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<User> findById(String objectId) {
        Optional<UserSQLDataModel> entityOpt = userRepo.findById(objectId);
        return entityOpt.map(userSQLMapper::toDomain);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        Optional<UserSQLDataModel> entityOpt = userRepo.findByUsername(username);
        return entityOpt.map(userSQLMapper::toDomain);
    }

    @Override
    public List<User> searchUsers(Page page, SearchUsersQuery query) {
        final CriteriaBuilder cb = em.getCriteriaBuilder();
        final CriteriaQuery<UserSQLDataModel> cq = cb.createQuery(UserSQLDataModel.class);
        final Root<UserSQLDataModel> root = cq.from(UserSQLDataModel.class);
        cq.select(root);

        final List<Predicate> where = new ArrayList<>();
        if (StringUtils.hasText(query.getUsername())) {
            where.add(cb.equal(root.get("username"), query.getUsername()));
        }
        if (StringUtils.hasText(query.getFullName())) {
            where.add(cb.like(root.get("name").get("name"), "%" + query.getFullName() + "%"));
        }

        if (!where.isEmpty()) {
            cq.where(cb.or(where.toArray(new Predicate[0])));
        }

        cq.orderBy(cb.desc(root.get("createdAt")));

        final TypedQuery<UserSQLDataModel> q = em.createQuery(cq);
        q.setFirstResult((page.getNumber() - 1) * page.getLimit());
        q.setMaxResults(page.getLimit());

        List<User> users = new ArrayList<>();
        for (UserSQLDataModel userEntity : q.getResultList()) {
            users.add(userSQLMapper.toDomain(userEntity));
        }
        return users;
    }

    @Override
    public List<User> findByNameName(String name) {
        List<User> users = new ArrayList<>();
        for (UserSQLDataModel r : userRepo.findByNameName(name)) {
            users.add(userSQLMapper.toDomain(r));
        }
        return users;
    }

    @Override
    public List<User> findByNameNameContains(String name) {
        List<User> users = new ArrayList<>();
        Iterable<UserSQLDataModel> all = userRepo.findAll();
        for (UserSQLDataModel u : all) {
            if (u.getName() != null && u.getName().getName() != null && u.getName().getName().contains(name)) {
                users.add(userSQLMapper.toDomain(u));
            }
        }
        return users;
    }

    @Override
    public void delete(User user) {
        UserSQLDataModel entity = userSQLMapper.toDataModel(user);
        userRepo.delete(entity);
    }
}