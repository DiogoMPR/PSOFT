package pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Redis;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.redis.core.RedisHash;

@Getter
@Setter
@RedisHash("phoneNumber")
public class PhoneNumberRedisDataModel {
    private String phoneNumber;

    protected PhoneNumberRedisDataModel() {}

    public PhoneNumberRedisDataModel(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    @Override
    public String toString() {
        return this.phoneNumber;
    }
}
