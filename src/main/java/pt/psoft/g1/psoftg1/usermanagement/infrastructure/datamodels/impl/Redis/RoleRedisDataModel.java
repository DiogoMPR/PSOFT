package pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Redis;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.redis.core.RedisHash;

import java.io.Serializable;

@RedisHash("role")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RoleRedisDataModel implements Serializable {
    private String authority;

    @Override
    public String toString() {
        return authority;
    }
}
