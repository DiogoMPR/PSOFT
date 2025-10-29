package pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Redis;

import org.springframework.data.redis.core.RedisHash;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.NameRedisDataModel;
import java.time.LocalDateTime;
import java.util.Set;

@RedisHash(value = "reader", timeToLive = 3600)
public class ReaderRedisDataModel extends UserRedisDataModel {
    public ReaderRedisDataModel() {
        super();
    }

    public ReaderRedisDataModel(String id, String username, PasswordRedisDataModel password, NameRedisDataModel name, Set<RoleRedisDataModel> roles, boolean enabled, LocalDateTime createdAt, Long version, String photoURI) {
        super(id, username, password, name, roles, enabled, createdAt, version, photoURI);
    }
}
