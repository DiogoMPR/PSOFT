package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.repositories.impl.relational_redis;

import org.springframework.context.annotation.Profile;
import org.springframework.data.repository.CrudRepository;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookRedisDataModel;

import java.util.Optional;

@Profile({"redis", "jpa_redis", "mongodb_redis"})
public interface RedisBookSpringRepo extends CrudRepository<BookRedisDataModel, String> {
    // allow lookup by ISBN on Redis store
    Optional<BookRedisDataModel> findByIsbn(String isbn);
}
