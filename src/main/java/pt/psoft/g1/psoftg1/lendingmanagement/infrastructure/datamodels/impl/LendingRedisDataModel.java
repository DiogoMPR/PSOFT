package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookRedisDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Redis.ReaderDetailsRedisDataModel;

import java.time.LocalDate;

@RedisHash(value = "lending", timeToLive = 3600)
@NoArgsConstructor
@Getter
@Setter
public class LendingRedisDataModel {

    @Id
    private String pk;

    private long version;
    private LendingNumberRedisDataModel lendingNumber;
    private LocalDate startDate;
    private LocalDate limitDate;
    private LocalDate returnedDate;
    private int fineValuePerDayInCents;
    private String commentary;
    private BookRedisDataModel book;
    private ReaderDetailsRedisDataModel reader;

    public LendingRedisDataModel(String pk, LendingNumberRedisDataModel lendingNumber, LocalDate startDate, LocalDate limitDate,
                                 LocalDate returnedDate, int fineValuePerDayInCents, String commentary,
                                 BookRedisDataModel book, ReaderDetailsRedisDataModel reader, long version) {
        this.pk = pk;
        this.lendingNumber = lendingNumber;
        this.startDate = startDate;
        this.limitDate = limitDate;
        this.returnedDate = returnedDate;
        this.fineValuePerDayInCents = fineValuePerDayInCents;
        this.commentary = commentary;
        this.book = book;
        this.reader = reader;
        this.version = version;
    }

    public String getLendingNumberString() {
        return lendingNumber != null ? lendingNumber.toString() : null;
    }
}
