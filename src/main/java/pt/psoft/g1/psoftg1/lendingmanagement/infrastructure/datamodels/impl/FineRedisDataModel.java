package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import pt.psoft.g1.psoftg1.lendingmanagement.repositories.FineDataModel;

@RedisHash(value = "fine", timeToLive = 3600)
@NoArgsConstructor
@Getter
@Setter
public class FineRedisDataModel implements FineDataModel {

    @Id
    private String pk;

    private int fineValuePerDayInCents;
    private int centsValue;
    private String lendingPk;
    private String lendingNumber;

    public FineRedisDataModel(String pk, int fineValuePerDayInCents, int centsValue, String lendingPk, String lendingNumber) {
        this.pk = pk;
        this.fineValuePerDayInCents = fineValuePerDayInCents;
        this.centsValue = centsValue;
        this.lendingPk = lendingPk;
        this.lendingNumber = lendingNumber;
    }
}
