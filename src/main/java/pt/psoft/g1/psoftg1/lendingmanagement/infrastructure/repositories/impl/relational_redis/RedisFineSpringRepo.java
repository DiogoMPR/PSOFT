package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.repositories.impl.relational_redis;

import org.springframework.context.annotation.Profile;
import org.springframework.data.repository.CrudRepository;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.FineRedisDataModel;

@Profile({"redis", "jpa_redis", "mongodb_redis"})
public interface RedisFineSpringRepo extends CrudRepository<FineRedisDataModel, String> {
    // busca por lendingNumber não disponível por default — usaremos findAll() e filtragem no cache-first impl.
}
