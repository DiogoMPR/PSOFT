package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.repositories.impl.relational_redis;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.FineRedisDataModel;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.FineSQLDataModel;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.mappers.impl.FineRedisMapper;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.mappers.impl.FineSQLMapper;
import pt.psoft.g1.psoftg1.lendingmanagement.model.Fine;
import pt.psoft.g1.psoftg1.lendingmanagement.repositories.FineRepository;
import pt.psoft.g1.psoftg1.lendingmanagement.repositories.LendingRepository;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.repositories.impl.relational.SpringDataFineRepository;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Optional;

@Slf4j
@Profile("jpa_redis")
@Primary
@Component
@RequiredArgsConstructor
public class FineRepositoryRedisImpl implements FineRepository {

    private final SpringDataFineRepository sqlRepo;
    private final RedisFineSpringRepo redisRepo;
    private final FineSQLMapper sqlMapper;
    private final FineRedisMapper redisMapper;
    private final LendingRepository lendingRepository;

    @Override
    public Optional<Fine> findByLendingNumber(String lendingNumber) {
        // 1) try cache
        try {
            for (FineRedisDataModel r : redisRepo.findAll()) {
                if (r.getLendingNumber() != null && r.getLendingNumber().equals(lendingNumber)) {
                    // reconstruct domain using lending repository (existing logic)
                    Optional<pt.psoft.g1.psoftg1.lendingmanagement.model.Lending> lendingOpt = lendingRepository.findByLendingNumber(lendingNumber);
                    if (lendingOpt.isEmpty()) return Optional.empty();
                    pt.psoft.g1.psoftg1.lendingmanagement.model.Lending lending = lendingOpt.get();

                    try {
                        Constructor<Fine> c = Fine.class.getDeclaredConstructor();
                        c.setAccessible(true);
                        Fine fine = c.newInstance();

                        Field pkField = Fine.class.getDeclaredField("pk");
                        pkField.setAccessible(true);
                        pkField.set(fine, r.getPk());

                        Field fineValueField = Fine.class.getDeclaredField("fineValuePerDayInCents");
                        fineValueField.setAccessible(true);
                        fineValueField.setInt(fine, r.getFineValuePerDayInCents());

                        Field centsField = Fine.class.getDeclaredField("centsValue");
                        centsField.setAccessible(true);
                        centsField.setInt(fine, r.getCentsValue());

                        Field lendingField = Fine.class.getDeclaredField("lending");
                        lendingField.setAccessible(true);
                        lendingField.set(fine, lending);

                        return Optional.of(fine);
                    } catch (Exception e) {
                        log.warn("Failed to reconstruct fine from redis model: {}", e.getMessage());
                        return Optional.empty();
                    }
                }
            }
        } catch (Exception ignored) {
            // fall through to SQL
        }

        // 2) fallback to SQL
        Optional<FineSQLDataModel> dmOpt = sqlRepo.findByLendingNumber(lendingNumber);
        if (dmOpt.isEmpty()) return Optional.empty();
        FineSQLDataModel dm = dmOpt.get();

        // reconstruct domain same as relational impl
        Optional<pt.psoft.g1.psoftg1.lendingmanagement.model.Lending> lendingOpt = lendingRepository.findByLendingNumber(lendingNumber);
        if (lendingOpt.isEmpty()) return Optional.empty();
        pt.psoft.g1.psoftg1.lendingmanagement.model.Lending lending = lendingOpt.get();

        try {
            Constructor<Fine> c = Fine.class.getDeclaredConstructor();
            c.setAccessible(true);
            Fine fine = c.newInstance();

            Field pkField = Fine.class.getDeclaredField("pk");
            pkField.setAccessible(true);
            pkField.set(fine, dm.getPk());

            Field fineValueField = Fine.class.getDeclaredField("fineValuePerDayInCents");
            fineValueField.setAccessible(true);
            fineValueField.setInt(fine, dm.getFineValuePerDayInCents());

            Field centsField = Fine.class.getDeclaredField("centsValue");
            centsField.setAccessible(true);
            centsField.setInt(fine, dm.getCentsValue());

            Field lendingField = Fine.class.getDeclaredField("lending");
            lendingField.setAccessible(true);
            lendingField.set(fine, lending);

            // update cache (best-effort)
            try {
                FineRedisDataModel rd = (FineRedisDataModel) redisMapper.toDataModel(fine);
                if (rd != null) redisRepo.save(rd);
            } catch (Exception e) {
                log.warn("Failed to update fine cache: {}", e.getMessage());
            }

            return Optional.of(fine);
        } catch (Exception e) {
            log.warn("Failed to reconstruct fine from sql model: {}", e.getMessage());
            return Optional.empty();
        }
    }

    @Override
    public Iterable<Fine> findAll() {
        java.util.List<Fine> out = new java.util.ArrayList<>();
        for (FineSQLDataModel dm : sqlRepo.findAll()) {
            findByLendingNumber(dm.getLendingNumber()).ifPresent(out::add);
        }
        return out;
    }

    @Override
    public Fine save(Fine fine) {
        // persist to SQL then update Redis
        pt.psoft.g1.psoftg1.lendingmanagement.repositories.FineDataModel dm = sqlMapper.toDataModel(fine);
        FineSQLDataModel saved = sqlRepo.save((FineSQLDataModel) dm);
        try {
            Field pkField = Fine.class.getDeclaredField("pk");
            pkField.setAccessible(true);
            pkField.set(fine, saved.getPk());
        } catch (Exception ignored) {}

        try {
            FineRedisDataModel rdm = (FineRedisDataModel) redisMapper.toDataModel(fine);
            if (rdm != null) redisRepo.save(rdm);
        } catch (Exception e) {
            log.warn("Failed to update redis after saving fine: {}", e.getMessage());
        }

        return fine;
    }
}
