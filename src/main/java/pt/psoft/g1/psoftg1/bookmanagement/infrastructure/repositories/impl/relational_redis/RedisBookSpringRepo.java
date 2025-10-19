package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.repositories.impl.relational_redis;

import org.springframework.context.annotation.Profile;
import org.springframework.data.repository.CrudRepository;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookRedisDataModel;

@Profile({"redis", "jpa_redis", "mongodb_redis"})
public interface RedisBookSpringRepo extends CrudRepository<BookRedisDataModel, Long> {
}
