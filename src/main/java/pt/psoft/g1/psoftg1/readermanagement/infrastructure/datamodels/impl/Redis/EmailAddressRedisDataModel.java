package pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Redis;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.redis.core.RedisHash;

@Getter
@Setter
@RedisHash("emailAddress")
public class EmailAddressRedisDataModel {
    private String address;

    protected EmailAddressRedisDataModel() {}

    public EmailAddressRedisDataModel(String address) {
        this.address = address;
    }

    @Override
    public String toString() {
        return this.address;
    }
}
