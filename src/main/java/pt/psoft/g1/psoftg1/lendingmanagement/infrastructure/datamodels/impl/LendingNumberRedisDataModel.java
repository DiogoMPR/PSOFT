package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.redis.core.RedisHash;

@Getter
@Setter
@RedisHash("lendingNumber")
public class LendingNumberRedisDataModel {
    private String lendingNumber;

    protected LendingNumberRedisDataModel() {}

    public LendingNumberRedisDataModel(String lendingNumber) {
        if (lendingNumber == null || lendingNumber.isBlank())
            throw new IllegalArgumentException("Lending number cannot be null or blank");
        this.lendingNumber = lendingNumber;
    }

    @Override
    public String toString() {
        return lendingNumber;
    }
}
