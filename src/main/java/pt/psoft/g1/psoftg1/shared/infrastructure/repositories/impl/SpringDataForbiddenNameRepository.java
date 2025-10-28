package pt.psoft.g1.psoftg1.shared.infrastructure.repositories.impl;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.ForbiddenNameDataModel;
import java.util.List;
import java.util.Optional;

@Repository
public interface SpringDataForbiddenNameRepository extends CrudRepository<ForbiddenNameDataModel, String> {
    @Query("SELECT fn FROM ForbiddenNameDataModel fn" +
            " WHERE :pat LIKE CONCAT('%', fn.forbiddenName, '%') ")
    List<ForbiddenNameDataModel> findByForbiddenNameIsContained(String pat);

    @Query("SELECT fn " +
            "FROM ForbiddenNameDataModel fn " +
            "WHERE fn.forbiddenName = :forbiddenName")
    Optional<ForbiddenNameDataModel> findByForbiddenName(String forbiddenName);

    @Modifying
    @Query("DELETE FROM ForbiddenNameDataModel fn WHERE fn.forbiddenName = :forbiddenName")
    int deleteForbiddenName(String forbiddenName);

    @Query("SELECT fn FROM ForbiddenNameDataModel fn")
    Iterable<ForbiddenNameDataModel> findAll();
}
