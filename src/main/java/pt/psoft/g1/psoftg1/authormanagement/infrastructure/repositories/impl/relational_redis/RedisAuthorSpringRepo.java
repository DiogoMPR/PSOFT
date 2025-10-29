package pt.psoft.g1.psoftg1.authormanagement.infrastructure.repositories.impl.relational_redis;

import org.springframework.context.annotation.Profile;
import org.springframework.data.repository.CrudRepository;

import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.Redis.AuthorRedisDataModel;

@Profile({"redis", "jpa_redis", "mongodb_redis"})
public interface RedisAuthorSpringRepo extends CrudRepository<AuthorRedisDataModel, String> {
    // Spring Data Redis auto-implementa os métodos básicos
}
