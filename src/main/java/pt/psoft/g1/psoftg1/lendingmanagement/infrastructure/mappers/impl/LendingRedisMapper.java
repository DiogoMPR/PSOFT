package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.mappers.impl;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.lendingmanagement.model.Lending;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.mappers.impl.ReaderDetailsRedisMapper;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.LendingRedisDataModel;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.LendingNumberRedisDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.mappers.impl.BookRedisMapper;

@Component
@Profile({"redis", "jpa_redis", "mongodb_redis"})
public class LendingRedisMapper {

    private final BookRedisMapper bookRedisMapper;
    private final ReaderDetailsRedisMapper readerRedisMapper;

    public LendingRedisMapper(BookRedisMapper bookRedisMapper, ReaderDetailsRedisMapper readerRedisMapper) {
        this.bookRedisMapper = bookRedisMapper;
        this.readerRedisMapper = readerRedisMapper;
    }

    public LendingRedisDataModel toDataModel(Lending lending) {
        return new LendingRedisDataModel(
                getField(lending, "pk", String.class),
                new LendingNumberRedisDataModel(lending.getLendingNumber()),
                lending.getStartDate(),
                lending.getLimitDate(),
                lending.getReturnedDate(),
                lending.getFineValuePerDayInCents(),
                getField(lending, "commentary", String.class),
                bookRedisMapper.toDataModel(lending.getBook()),
                readerRedisMapper.toDataModel(lending.getReaderDetails()),
                getField(lending, "version", Long.class) != null ? getField(lending, "version", Long.class) : 0L
        );
    }

    public Lending toDomain(LendingRedisDataModel dataModel) {
        // Os campos book e reader devem ser resolvidos externamente!
        throw new UnsupportedOperationException("Não é possível mapear Lending completo sem Book e Reader. Usa este método apenas se já tiveres estas entidades.");
    }

    private <T> T getField(Object obj, String field, Class<T> type) {
        try {
            var f = obj.getClass().getDeclaredField(field);
            f.setAccessible(true);
            return type.cast(f.get(obj));
        } catch (Exception e) {
            return null;
        }
    }
}