package pt.psoft.g1.psoftg1.readermanagement.infrastructure.repositories.impl.relational_redis;

import org.springframework.context.annotation.Profile;
import org.springframework.data.repository.CrudRepository;

import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Redis.ReaderDetailsRedisDataModel;

@Profile({"redis", "jpa_redis", "mongodb_redis"})
public interface RedisReaderSpringRepo extends CrudRepository<ReaderDetailsRedisDataModel, String> {
    // Redis spring repo for reader snapshots
}
