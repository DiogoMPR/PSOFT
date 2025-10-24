package pt.psoft.g1.psoftg1.genremanagement.infrastructure.repositories.impl.relational_redis;

import org.springframework.context.annotation.Profile;
import org.springframework.data.repository.CrudRepository;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreRedisDataModel;

@Profile({"redis", "jpa_redis", "mongodb_redis"})
public interface RedisGenreSpringRepo extends CrudRepository<GenreRedisDataModel, String> {
}
