package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import pt.psoft.g1.psoftg1.lendingmanagement.repositories.LendingDataModel;

import java.time.LocalDate;

@RedisHash(value = "lending", timeToLive = 3600)
@NoArgsConstructor
@Getter
@Setter
public class LendingRedisDataModel implements LendingDataModel {

    @Id
    private Long pk;

    private long version;
    private String lendingNumber;
    private LocalDate startDate;
    private LocalDate limitDate;
    private LocalDate returnedDate;
    private int fineValuePerDayInCents;
    private String commentary;
    private Long bookPk;
    private Long readerPk;

    public LendingRedisDataModel(Long pk, String lendingNumber, LocalDate startDate, LocalDate limitDate,
                                 LocalDate returnedDate, int fineValuePerDayInCents, String commentary,
                                 Long bookPk, Long readerPk, long version) {
        this.pk = pk;
        this.lendingNumber = lendingNumber;
        this.startDate = startDate;
        this.limitDate = limitDate;
        this.returnedDate = returnedDate;
        this.fineValuePerDayInCents = fineValuePerDayInCents;
        this.commentary = commentary;
        this.bookPk = bookPk;
        this.readerPk = readerPk;
        this.version = version;
    }
}
