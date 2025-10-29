package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.repositories.impl.relational_redis;

import org.springframework.context.annotation.Profile;
import org.springframework.data.repository.CrudRepository;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.LendingRedisDataModel;

@Profile({"redis", "jpa_redis", "mongodb_redis"})
public interface RedisLendingSpringRepo extends CrudRepository<LendingRedisDataModel, String> {
    // Spring Data Redis provides basic CRUD. Métodos custom podem ser adicionados aqui se necessário.
}
