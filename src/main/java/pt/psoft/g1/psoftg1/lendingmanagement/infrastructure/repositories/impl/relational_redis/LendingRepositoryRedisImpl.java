package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.repositories.impl.relational_redis;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.LendingRedisDataModel;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.LendingSQLDataModel;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.mappers.impl.LendingRedisMapper;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.mappers.impl.LendingSQLMapper;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.repositories.impl.relational.SpringDataLendingRepository;
import pt.psoft.g1.psoftg1.lendingmanagement.model.Lending;
import pt.psoft.g1.psoftg1.lendingmanagement.repositories.LendingRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Profile("jpa_redis")
@Primary
@Component
@RequiredArgsConstructor
public class LendingRepositoryRedisImpl implements LendingRepository {

    private final SpringDataLendingRepository sqlRepo;
    private final RedisLendingSpringRepo redisRepo;
    private final LendingSQLMapper sqlMapper;
    private final LendingRedisMapper redisMapper;

    @Override
    public Optional<Lending> findByLendingNumber(String lendingNumber) {
        log.debug("Finding lending by lendingNumber: {}", lendingNumber);

        // 1) Try cache: iterate Redis entries to find matching lendingNumber (Redis keyed by pk)
        try {
            for (LendingRedisDataModel rdm : redisRepo.findAll()) {
                if (rdm != null && lendingNumber != null && lendingNumber.equals(
                        rdm.getLendingNumber() != null ? rdm.getLendingNumber().toString() : null)) {
                    // we have the pk in cache -> fetch authoritative SQL record and map to domain
                    try {
                        Optional<LendingSQLDataModel> byId = sqlRepo.findById(rdm.getPk());
                        if (byId.isPresent()) {
                            Lending lending = sqlMapper.toDomain(byId.get());
                            log.debug("Cache hit for lendingNumber {}, pk {}", lendingNumber, rdm.getPk());
                            return Optional.ofNullable(lending);
                        }
                        // if SQL doesn't have it, continue to SQL lookup below (will return empty)
                    } catch (Exception e) {
                        log.warn("Failed to read SQL after cache hit for lending {}: {}", lendingNumber, e.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Cache read failed while searching lendingNumber {}: {}", lendingNumber, e.getMessage());
        }

        // 2) Cache miss or cache error - go to SQL
        Optional<LendingSQLDataModel> fromSql = sqlRepo.findByLendingNumber(lendingNumber);
        if (fromSql.isPresent()) {
            Lending lending = sqlMapper.toDomain(fromSql.get());

            // 3) Update cache with pk-based entry
            try {
                LendingRedisDataModel redisData = (LendingRedisDataModel) redisMapper.toDataModel(lending);
                if (redisData != null && redisData.getPk() != null) {
                    redisRepo.save(redisData);
                    log.debug("Cache updated for lending pk: {}", redisData.getPk());
                }
            } catch (Exception e) {
                log.warn("Cache write failed for lending {}: {}", lendingNumber, e.getMessage());
            }

            return Optional.ofNullable(lending);
        }

        return Optional.empty();
    }

    @Override
    public List<Lending> listByReaderNumberAndIsbn(String readerNumber, String isbn) {
        log.debug("Listing lendings by readerNumber {} and isbn {}", readerNumber, isbn);
        List<Lending> res = new ArrayList<>();
        for (LendingSQLDataModel sqlData : sqlRepo.listByReaderNumberAndIsbn(readerNumber, isbn)) {
            res.add(sqlMapper.toDomain(sqlData));
        }
        return res;
    }

    @Override
    public int getCountFromCurrentYear() {
        return sqlRepo.getCountFromCurrentYear();
    }

    @Override
    public List<Lending> listOutstandingByReaderNumber(String readerNumber) {
        log.debug("Listing outstanding lendings for readerNumber {}", readerNumber);
        List<Lending> res = new ArrayList<>();
        for (LendingSQLDataModel sqlData : sqlRepo.listOutstandingByReaderNumber(readerNumber)) {
            res.add(sqlMapper.toDomain(sqlData));
        }
        return res;
    }

    @Override
    public Double getAverageDuration() {
        return sqlRepo.getAverageDuration();
    }

    @Override
    public Double getAvgLendingDurationByIsbn(String isbn) {
        return sqlRepo.getAvgLendingDurationByIsbn(isbn);
    }

    @Override
    public Lending save(Lending lending) {
        log.debug("Saving lending");
        LendingSQLDataModel sqlData = sqlMapper.toDataModel(lending);
        LendingSQLDataModel saved = sqlRepo.save(sqlData);
        Lending savedLending = sqlMapper.toDomain(saved);

        try {
            LendingRedisDataModel redisData = redisMapper.toDataModel(savedLending);
            if (redisData == null) {
                log.warn("LendingRedisMapper returned null for lending pk={}, skipping cache write",
                        tryGetPk(savedLending));
            } else if (redisData.getPk() == null) {
                log.warn("LendingRedisMapper returned Redis DM with null pk for lending pk={}, skipping cache write",
                        tryGetPk(savedLending));
            } else {
                redisRepo.save(redisData);
                log.debug("Cache updated after save for lending pk: {}", redisData.getPk());
            }
        } catch (Exception e) {
            log.warn("Cache write failed for lending: {}", e.getMessage());
        }
        return savedLending;
    }

    @Override
    public void delete(Lending lending) {
        log.debug("Deleting lending");
        LendingSQLDataModel sqlData = sqlMapper.toDataModel(lending);
        sqlRepo.delete(sqlData);

        try {
            String pk = null;
            try { pk = (String) lending.getClass().getMethod("getPk").invoke(lending); } catch (Exception ignored) {}
            if (pk != null) {
                redisRepo.deleteById(pk);
                log.debug("Cache deleted for lending pk: {}", pk);
            }
        } catch (Exception e) {
            log.warn("Cache delete failed for lending: {}", e.getMessage());
        }
    }

    @Override
    public List<Lending> searchLendings(pt.psoft.g1.psoftg1.shared.services.Page page,
                                        String isbn,
                                        String readerNumber,
                                        Boolean outstandingOnly,
                                        LocalDate from,
                                        LocalDate to) {
        log.debug("Searching lendings (basic implementation, filters ignored) - page: {}", page);
        List<Lending> res = new ArrayList<>();
        for (LendingSQLDataModel sqlData : sqlRepo.findAll()) {
            res.add(sqlMapper.toDomain(sqlData));
        }
        return res;
    }

    // Implementação do método exigido pela interface para obter lendings em atraso.
    @Override
    public List<Lending> getOverdue(pt.psoft.g1.psoftg1.shared.services.Page page) {
        log.debug("Getting overdue lendings (page param ignored): {}", page);
        List<Lending> res = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (LendingSQLDataModel sqlData : sqlRepo.findAll()) {
            if (sqlData.getReturnedDate() == null && sqlData.getLimitDate() != null && sqlData.getLimitDate().isBefore(today)) {
                res.add(sqlMapper.toDomain(sqlData));
            }
        }
        return res;
    }

    public Iterable<Lending> findAll() {
        List<Lending> lendings = new ArrayList<>();
        for (LendingSQLDataModel sqlData : sqlRepo.findAll()) {
            lendings.add(sqlMapper.toDomain(sqlData));
        }
        return lendings;
    }

    // helper para logging/segurança
    private Object tryGetPk(Object obj) {
        if (obj == null) return null;
        try { return obj.getClass().getMethod("getPk").invoke(obj); } catch (Exception ignored) {}
        try { java.lang.reflect.Field f = obj.getClass().getDeclaredField("pk"); f.setAccessible(true); return f.get(obj); } catch (Exception ignored) {}
        return null;
    }
}
