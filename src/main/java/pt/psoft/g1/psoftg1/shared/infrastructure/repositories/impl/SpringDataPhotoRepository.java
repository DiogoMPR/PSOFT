package pt.psoft.g1.psoftg1.shared.infrastructure.repositories.impl;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.PhotoDataModel;

@Repository
public interface SpringDataPhotoRepository extends CrudRepository<PhotoDataModel, String> {

    @Modifying
    @Transactional
    @Query("DELETE " +
            "FROM PhotoDataModel p " +
            "WHERE p.photoFile = :photoFile")
    void deleteByPhotoFile(String photoFile);
}
