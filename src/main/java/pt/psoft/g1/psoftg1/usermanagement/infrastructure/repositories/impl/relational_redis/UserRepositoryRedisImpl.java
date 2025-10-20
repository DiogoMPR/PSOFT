package pt.psoft.g1.psoftg1.usermanagement.infrastructure.repositories.impl.relational_redis;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pt.psoft.g1.psoftg1.shared.services.Page;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.UserRedisDataModel;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.mappers.impl.UserRedisMapper;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.mappers.impl.UserSQLMapper;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.UserSQLDataModel;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.repositories.impl.relational.SpringDataUserRepository;
import pt.psoft.g1.psoftg1.usermanagement.model.User;
import pt.psoft.g1.psoftg1.usermanagement.repositories.UserRepository;
import pt.psoft.g1.psoftg1.usermanagement.services.SearchUsersQuery;

@Slf4j
@Profile("jpa_redis")
@Primary
@Component
@RequiredArgsConstructor
public class UserRepositoryRedisImpl implements UserRepository {

    private final SpringDataUserRepository sqlRepo;
    private final RedisUserSpringRepo redisRepo;
    private final UserSQLMapper sqlMapper;
    private final UserRedisMapper redisMapper;

    @Override
    public <S extends User> List<S> saveAll(Iterable<S> entities) {
        List<UserSQLDataModel> toSave = new ArrayList<>();
        for (S e : entities) {
            toSave.add(sqlMapper.toEntity(e));
        }

        List<S> saved = new ArrayList<>();
        try {
            for (UserSQLDataModel savedEntity : sqlRepo.saveAll(toSave)) {
                User model = sqlMapper.toModel(savedEntity);
                // update cache
                try {
                    UserRedisDataModel r = redisMapper.toDataModel(model);
                    if (r != null && r.getId() != null) redisRepo.save(r);
                } catch (Exception ex) {
                    log.warn("Redis write failed in saveAll: {}", ex.getMessage());
                }
                saved.add((S) model);
            }
        } catch (Exception e) {
            log.error("SQL saveAll failed: {}", e.getMessage());
            throw e;
        }

        return saved;
    }

    @Override
    public <S extends User> S save(S entity) {
        UserSQLDataModel sqlData = sqlMapper.toEntity(entity);
        UserSQLDataModel savedSql = sqlRepo.save(sqlData);
        User saved = sqlMapper.toModel(savedSql);

        try {
            UserRedisDataModel r = redisMapper.toDataModel(saved);
            if (r != null && r.getId() != null) {
                redisRepo.save(r);
            }
        } catch (Exception e) {
            log.warn("Redis write failed in save: {}", e.getMessage());
        }

        return (S) saved;
    }

    @Override
    public Optional<User> findById(Long objectId) {
        // Try Redis first
        try {
            Optional<UserRedisDataModel> cached = redisRepo.findById(objectId);
            if (cached.isPresent()) {
                return Optional.of(redisMapper.toDomain(cached.get()));
            }
        } catch (Exception e) {
            log.warn("Redis read failed for id {}: {}", objectId, e.getMessage());
        }

        // Fallback to SQL
        Optional<UserSQLDataModel> fromSql = sqlRepo.findById(objectId);
        if (fromSql.isPresent()) {
            User u = sqlMapper.toModel(fromSql.get());
            // populate cache
            try {
                UserRedisDataModel r = redisMapper.toDataModel(u);
                if (r != null && r.getId() != null) redisRepo.save(r);
            } catch (Exception e) {
                log.warn("Redis write failed after SQL read for id {}: {}", objectId, e.getMessage());
            }
            return Optional.of(u);
        }

        return Optional.empty();
    }

    @Override
    public Optional<User> findByUsername(String username) {
        // username lookup via SQL (index); update cache if found
        Optional<UserSQLDataModel> fromSql = sqlRepo.findByUsername(username);
        if (fromSql.isPresent()) {
            User u = sqlMapper.toModel(fromSql.get());
            try {
                UserRedisDataModel r = redisMapper.toDataModel(u);
                if (r != null && r.getId() != null) redisRepo.save(r);
            } catch (Exception e) {
                log.warn("Redis write failed after findByUsername: {}", e.getMessage());
            }
            return Optional.of(u);
        }
        return Optional.empty();
    }

    @Override
    public List<User> searchUsers(Page page, SearchUsersQuery query) {
        // Delegar ao SQL (não há método JPA específico aqui) — ler tudo e filtrar em memória
        List<User> all = new ArrayList<>();
        Iterable<UserSQLDataModel> allSql = sqlRepo.findAll();
        for (UserSQLDataModel s : allSql) {
            all.add(sqlMapper.toModel(s));
        }

        // aplicar filtros simples (username exact, fullName contains) e paginação
        List<User> filtered = all.stream().filter(u -> {
            boolean ok = true;
            if (query.getUsername() != null && !query.getUsername().isBlank()) {
                ok = ok && query.getUsername().equals(u.getUsername());
            }
            if (query.getFullName() != null && !query.getFullName().isBlank()) {
                String full = u.getName() != null ? u.getName().toString() : "";
                ok = ok && full.contains(query.getFullName());
            }
            return ok;
        }).collect(Collectors.toList());

        int start = Math.max(0, (page.getNumber() - 1) * page.getLimit());
        int end = Math.min(filtered.size(), start + page.getLimit());
        if (start >= filtered.size()) return new ArrayList<>();
        return filtered.subList(start, end);
    }

    @Override
    public List<User> findByNameName(String name) {
        List<User> users = new ArrayList<>();
        try {
            for (UserSQLDataModel s : sqlRepo.findByNameName(name)) {
                users.add(sqlMapper.toModel(s));
            }
        } catch (Exception e) {
            log.warn("SQL findByNameName failed: {}", e.getMessage());
        }
        return users;
    }

    @Override
    public List<User> findByNameNameContains(String name) {
        List<User> users = new ArrayList<>();
        Iterable<UserSQLDataModel> all = sqlRepo.findAll();
        for (UserSQLDataModel u : all) {
            if (u.getName() != null && u.getName().getName() != null && u.getName().getName().contains(name)) {
                users.add(sqlMapper.toModel(u));
            }
        }
        return users;
    }

    @Override
    public void delete(User user) {
        // delete SQL
        UserSQLDataModel sqlData = sqlMapper.toEntity(user);
        sqlRepo.delete(sqlData);

        // delete cache
        try {
            if (user.getId() != null) {
                redisRepo.deleteById(user.getId());
            }
        } catch (Exception e) {
            log.warn("Redis delete failed for id {}: {}", user.getId(), e.getMessage());
        }
    }
}
