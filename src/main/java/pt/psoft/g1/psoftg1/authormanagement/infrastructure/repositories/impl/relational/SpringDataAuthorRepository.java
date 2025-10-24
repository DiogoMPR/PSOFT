package pt.psoft.g1.psoftg1.authormanagement.infrastructure.repositories.impl.relational;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import pt.psoft.g1.psoftg1.authormanagement.api.AuthorLendingView;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.Relational.AuthorSQLDataModel;

import java.util.List;
import java.util.Optional;

@Repository
public interface SpringDataAuthorRepository extends CrudRepository<AuthorSQLDataModel, Long> {

    @Query("SELECT a FROM AuthorSQLDataModel a WHERE a.authorNumber = :authorNumber")
    Optional<AuthorSQLDataModel> findByAuthorNumber(Long authorNumber);

    // Native SQL para contagem de empréstimos por autor
    @Query(value =
        "SELECT a.NAME AS name, COUNT(l.PK) AS lendings " +
        "FROM author a " +
        "JOIN BOOK_AUTHORS ba ON a.AUTHOR_NUMBER = ba.AUTHOR_NUMBER " +
        "JOIN lending l ON ba.BOOK_PK = l.BOOK_PK " +
        "GROUP BY a.NAME " +
        "ORDER BY lendings DESC",
        nativeQuery = true)
    Page<AuthorLendingView> findTopAuthorByLendings(Pageable pageable);

    // Co-autores via native SQL
    @Query(value =
        "SELECT a.* FROM author a " +
        "JOIN BOOK_AUTHORS ba ON a.AUTHOR_NUMBER = ba.AUTHOR_NUMBER " +
        "WHERE ba.BOOK_PK IN (SELECT BOOK_PK FROM BOOK_AUTHORS WHERE AUTHOR_NUMBER = :authorNumber) " +
        "AND a.AUTHOR_NUMBER <> :authorNumber",
        nativeQuery = true)
    List<AuthorSQLDataModel> findCoAuthorsByAuthorNumber(Long authorNumber);

    // JPQL: busca por nome usando embedded field
    @Query("SELECT a FROM AuthorSQLDataModel a WHERE a.name.name = :name")
    List<AuthorSQLDataModel> searchByNameName(String name);

    @Query("SELECT a FROM AuthorSQLDataModel a WHERE a.name.name LIKE CONCAT(:name, '%')")
    List<AuthorSQLDataModel> searchByNameNameStartsWith(String name);

    @Query("SELECT a FROM AuthorSQLDataModel a")
    Iterable<AuthorSQLDataModel> findAll();
}

