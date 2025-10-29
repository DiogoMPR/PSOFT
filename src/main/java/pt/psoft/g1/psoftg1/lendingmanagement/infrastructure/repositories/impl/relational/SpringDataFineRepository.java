package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.repositories.impl.relational;

import org.springframework.context.annotation.Profile;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.FineSQLDataModel;

import java.util.Optional;

@Profile({"jpa", "jpa_redis"})
@Repository
public interface SpringDataFineRepository extends CrudRepository<FineSQLDataModel, String>
{
    // use cross-from and PK equality between data models to locate the fine by lendingNumber
    @Query("SELECT f FROM FineSQLDataModel f, LendingSQLDataModel l " +
           "WHERE f.lendingPk = l.pk AND l.lendingNumber = :lendingNumber")
    Optional<FineSQLDataModel> findByLendingNumber(@Param("lendingNumber") String lendingNumber);
}