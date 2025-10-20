package pt.psoft.g1.psoftg1.readermanagement.infraestructure.repositories.impl.relational_redis;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.readermanagement.infraestructure.datamodels.impl.ReaderRedisDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infraestructure.mappers.impl.ReaderRedisMapper;
import pt.psoft.g1.psoftg1.readermanagement.infraestructure.datamodels.impl.ReaderDetailsSQLDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infraestructure.repositories.impl.relational.SpringDataReaderRepository;
import pt.psoft.g1.psoftg1.readermanagement.model.ReaderDetails;
import pt.psoft.g1.psoftg1.readermanagement.repositories.ReaderRepository;
import pt.psoft.g1.psoftg1.readermanagement.repositories.ReaderDataModel;
import pt.psoft.g1.psoftg1.readermanagement.repositories.ReaderDetailsDataModelMapper;
import pt.psoft.g1.psoftg1.readermanagement.services.ReaderBookCountDTO;
import pt.psoft.g1.psoftg1.readermanagement.services.SearchReadersQuery;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Profile("jpa_redis")
@Primary
@RequiredArgsConstructor
@Component
@Slf4j
public class ReaderRepositoryRedisImpl implements ReaderRepository {

    private final SpringDataReaderRepository sqlRepo;
    private final pt.psoft.g1.psoftg1.readermanagement.infraestructure.repositories.impl.relational_redis.RedisReaderSpringRepo redisRepo;
    private final ReaderDetailsDataModelMapper sqlMapper;
    private final ReaderRedisMapper redisMapper;

    @Override
    public Optional<ReaderDetails> findByReaderNumber(String readerNumber) {
        Optional<ReaderDetailsSQLDataModel> fromSqlData = sqlRepo.findByReaderNumber(readerNumber);
        if (fromSqlData.isPresent()) {
            // diagnostic logs
            log.debug("ReaderRepositoryRedisImpl.findByReaderNumber: found SQL DM pk={}, sqlDM.class={}, sqlMapper.class={}",
                    fromSqlData.get().getPk(),
                    fromSqlData.get().getClass().getName(),
                    sqlMapper == null ? "null" : sqlMapper.getClass().getName());

            ReaderDetails rd = null;
            try {
                rd = sqlMapper.toDomain(fromSqlData.get());
            } catch (Throwable t) {
                log.warn("Exception while mapping ReaderDetailsSQLDataModel -> domain for readerNumber {} (pk={}): {}",
                        readerNumber, fromSqlData.get().getPk(), t.toString());
                log.debug("Full stack:", t);
                return Optional.empty();
            }

            if (rd == null) {
                log.warn("Failed to map ReaderDetailsSQLDataModel -> domain for readerNumber {} (pk={}) — mapper returned null. DM content: {}",
                        readerNumber, fromSqlData.get().getPk(), fromSqlData.get().toString());
                return Optional.empty();
            }

            // update redis cache as before (kept unchanged)
            try {
                ReaderDataModel dm = redisMapper.toDataModel(rd);
                if (dm != null) {
                    redisRepo.save((ReaderRedisDataModel) dm);
                } else {
                    log.warn("ReaderRedisMapper returned null for readerNumber {}, skipping cache update", readerNumber);
                }
            } catch (Exception e) {
                log.warn("Failed to update reader cache for readerNumber {}: {}", readerNumber, e.getMessage());
            }
            return Optional.of(rd);
        }
        return Optional.empty();
    }

    @Override
    public List<ReaderDetails> findByPhoneNumber(String phoneNumber) {
        List<ReaderDetails> out = new ArrayList<>();
        for (ReaderDetailsSQLDataModel d : sqlRepo.findByPhoneNumber(phoneNumber)) {
            out.add(sqlMapper.toDomain(d));
        }
        return out;
    }

    @Override
    public Optional<ReaderDetails> findByUsername(String username) {
        return sqlRepo.findByUsername(username).map(sqlMapper::toDomain);
    }

    @Override
    public Optional<ReaderDetails> findByUserId(Long userId) {
        return sqlRepo.findByUserId(userId).map(sqlMapper::toDomain);
    }

    @Override
    public int getCountFromCurrentYear() {
        return sqlRepo.getCountFromCurrentYear();
    }

    @Override
    public ReaderDetails save(ReaderDetails readerDetails) {
        ReaderDetailsSQLDataModel dm = sqlMapper.toDataModel(readerDetails);
        ReaderDetailsSQLDataModel saved = sqlRepo.save(dm);
        ReaderDetails savedDomain = sqlMapper.toDomain(saved);

        // update cache
        try {
            ReaderDataModel rdDm = redisMapper.toDataModel(savedDomain);
            if (rdDm != null) redisRepo.save((ReaderRedisDataModel) rdDm);
        } catch (Exception e) {
            log.warn("Failed to write reader snapshot to redis: {}", e.getMessage());
        }

        return savedDomain;
    }

    @Override
    public Iterable<ReaderDetails> findAll() {
        List<ReaderDetails> out = new ArrayList<>();
        for (ReaderDetailsSQLDataModel d : sqlRepo.findAll()) out.add(sqlMapper.toDomain(d));
        return out;
    }

    @Override
    public Page<ReaderDetails> findTopReaders(Pageable pageable) {
        Page<ReaderDetailsSQLDataModel> page = sqlRepo.findTopReaders(pageable);
        List<ReaderDetails> content = page.getContent().stream().map(sqlMapper::toDomain).collect(Collectors.toList());
        return new PageImpl<>(content, pageable, page.getTotalElements());
    }

    @Override
    public Page<ReaderBookCountDTO> findTopByGenre(Pageable pageable, String genre, LocalDate startDate, LocalDate endDate) {
        return sqlRepo.findTopByGenre(pageable, genre, startDate, endDate);
    }

    @Override
    public void delete(ReaderDetails readerDetails) {
        ReaderDetailsSQLDataModel dm = sqlMapper.toDataModel(readerDetails);
        if (dm != null && dm.getPk() != null) {
            sqlRepo.deleteById(dm.getPk());
            try {
                redisRepo.deleteById(dm.getPk());
            } catch (Exception ignored) {}
        }
    }

    @Override
    public List<ReaderDetails> searchReaderDetails(pt.psoft.g1.psoftg1.shared.services.Page page, SearchReadersQuery query) {
        List<ReaderDetails> out = new ArrayList<>();
        for (ReaderDetailsSQLDataModel d : sqlRepo.searchReaderDetails(page, query)) {
            out.add(sqlMapper.toDomain(d));
        }
        return out;
    }
}