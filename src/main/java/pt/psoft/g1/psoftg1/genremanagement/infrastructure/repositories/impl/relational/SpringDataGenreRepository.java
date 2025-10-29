package pt.psoft.g1.psoftg1.genremanagement.infrastructure.repositories.impl.relational;

import jakarta.validation.constraints.NotNull;

import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import pt.psoft.g1.psoftg1.bookmanagement.services.GenreBookCountDTO;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreSQLDataModel;

import java.util.List;
import java.util.Optional;

@Profile({"jpa", "jpa_redis"})
@Repository
public interface SpringDataGenreRepository extends CrudRepository<GenreSQLDataModel, String> {

    @Query("SELECT g FROM GenreSQLDataModel g")
    List<GenreSQLDataModel> findAllGenres();

    @Query("SELECT g FROM GenreSQLDataModel g WHERE g.genre = :genreName" )
    Optional<GenreSQLDataModel> findByString(@Param("genreName") @NotNull String genre);

    @Query("SELECT new pt.psoft.g1.psoftg1.bookmanagement.services.GenreBookCountDTO(b.genre, COUNT(b)) " +
           "FROM BookSQLDataModel b " +
           "GROUP BY b.genre " +
           "ORDER BY COUNT(b) DESC")
    Page<GenreBookCountDTO> findTop5GenreByBookCount(Pageable pageable);
}