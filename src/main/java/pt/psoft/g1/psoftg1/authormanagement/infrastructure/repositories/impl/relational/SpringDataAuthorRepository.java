package pt.psoft.g1.psoftg1.authormanagement.infrastructure.repositories.impl.relational;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import pt.psoft.g1.psoftg1.authormanagement.api.AuthorLendingView;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.AuthorSQLDataModel;

import java.util.List;
import java.util.Optional;

@Repository
public interface SpringDataAuthorRepository extends CrudRepository<AuthorSQLDataModel, Long> {

    @Query("SELECT a FROM AuthorSQLDataModel a WHERE a.authorNumber = :authorNumber")
    Optional<AuthorSQLDataModel> findByAuthorNumber(Long authorNumber);

    // native SQL that counts lendings per author by joining BOOK_AUTHORS + LENDING + AUTHOR
    // retorna projection (AuthorLendingView) — AuthorLendingView must be an interface projection
    @Query(value =
        "SELECT a.NAME AS name, COUNT(l.PK) AS lendings " +
        "FROM author a " +
        "JOIN BOOK_AUTHORS ba ON a.AUTHOR_NUMBER = ba.AUTHOR_NUMBER " +
        "JOIN lending l ON ba.BOOK_PK = l.BOOK_PK " +
        "GROUP BY a.NAME " +
        "ORDER BY lendings DESC",
        nativeQuery = true)
    Page<AuthorLendingView> findTopAuthorByLendings(Pageable pageable);

    // co-authors via native SQL (returns AuthorSQLDataModel rows)
    @Query(value =
        "SELECT a.* FROM author a " +
        "JOIN BOOK_AUTHORS ba ON a.AUTHOR_NUMBER = ba.AUTHOR_NUMBER " +
        "WHERE ba.BOOK_PK IN (SELECT BOOK_PK FROM BOOK_AUTHORS WHERE AUTHOR_NUMBER = :authorNumber) " +
        "AND a.AUTHOR_NUMBER <> :authorNumber",
        nativeQuery = true)
    List<AuthorSQLDataModel> findCoAuthorsByAuthorNumber(Long authorNumber);

    // JPQL: equality and prefix search (fixed LIKE syntax)
    @Query("SELECT a FROM AuthorSQLDataModel a WHERE a.name = :name")
    List<AuthorSQLDataModel> searchByNameName(String name);

    @Query("SELECT a FROM AuthorSQLDataModel a WHERE a.name LIKE CONCAT(:name, '%')")
    List<AuthorSQLDataModel> searchByNameNameStartsWith(String name);

    @Query("SELECT a FROM AuthorSQLDataModel a")
    Iterable<AuthorSQLDataModel> findAll();
}

