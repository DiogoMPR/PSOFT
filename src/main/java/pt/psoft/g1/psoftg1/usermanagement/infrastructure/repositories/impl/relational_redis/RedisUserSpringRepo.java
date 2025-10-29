package pt.psoft.g1.psoftg1.usermanagement.infrastructure.repositories.impl.relational_redis;

import org.springframework.context.annotation.Profile;
import org.springframework.data.repository.CrudRepository;

import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Redis.UserRedisDataModel;

@Profile({"redis", "jpa_redis", "mongodb_redis"})
public interface RedisUserSpringRepo extends CrudRepository<UserRedisDataModel, String> {
    // Spring Data Redis will auto-implementar os métodos básicos
}
