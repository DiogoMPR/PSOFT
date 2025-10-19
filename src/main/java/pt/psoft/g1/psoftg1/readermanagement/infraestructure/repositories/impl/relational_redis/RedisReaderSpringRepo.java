package pt.psoft.g1.psoftg1.readermanagement.infraestructure.repositories.impl.relational_redis;

import org.springframework.context.annotation.Profile;
import org.springframework.data.repository.CrudRepository;
import pt.psoft.g1.psoftg1.readermanagement.infraestructure.datamodels.impl.ReaderRedisDataModel;

@Profile({"redis", "jpa_redis", "mongodb_redis"})
public interface RedisReaderSpringRepo extends CrudRepository<ReaderRedisDataModel, Long> {
    // Redis spring repo for reader snapshots
}
