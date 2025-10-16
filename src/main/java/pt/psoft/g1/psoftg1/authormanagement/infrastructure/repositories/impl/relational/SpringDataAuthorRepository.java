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

    // Atualizar: a.name é agora String, não mais Name.name
    @Query("SELECT new pt.psoft.g1.psoftg1.authormanagement.api.AuthorLendingView(a.name, COUNT(l.pk)) " +
            "FROM Book b " +
            "JOIN b.authors a " +
            "JOIN Lending l ON l.book.pk = b.pk " +
            "GROUP BY a.name " +
            "ORDER BY COUNT(l) DESC")
    Page<AuthorLendingView> findTopAuthorByLendings(Pageable pageable);

    @Query("SELECT DISTINCT coAuthor FROM Book b " +
            "JOIN b.authors coAuthor " +
            "WHERE b IN (SELECT b FROM Book b JOIN b.authors a WHERE a.authorNumber = :authorNumber) " +
            "AND coAuthor.authorNumber <> :authorNumber")
    List<AuthorSQLDataModel> findCoAuthorsByAuthorNumber(Long authorNumber);

    // Atualizar: a.name em vez de a.name.name
    @Query("SELECT a FROM AuthorSQLDataModel a WHERE a.name = :name")
    List<AuthorSQLDataModel> searchByNameName(String name);

    // Atualizar: a.name em vez de a.name.name
    @Query("SELECT a FROM AuthorSQLDataModel a WHERE a.name LIKE :name%")
    List<AuthorSQLDataModel> searchByNameNameStartsWith(String name);

    @Query("SELECT a FROM AuthorSQLDataModel a")
    Iterable<AuthorSQLDataModel> findAll();
}

