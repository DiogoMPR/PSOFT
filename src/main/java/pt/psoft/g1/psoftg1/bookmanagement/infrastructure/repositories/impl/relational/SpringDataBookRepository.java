package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.repositories.impl.relational;

import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookSQLDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.services.BookCountDTO;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Profile({"jpa", "jpa_redis"})
@Repository
public interface SpringDataBookRepository extends CrudRepository<BookSQLDataModel, String> {

    @Query("SELECT DISTINCT b FROM BookSQLDataModel b JOIN FETCH b.genre LEFT JOIN FETCH b.authors WHERE b.isbn.isbn = :isbn")
    Optional<BookSQLDataModel> findByIsbn(@Param("isbn") String isbn);

    // Novo: carregar por PK com relações (para uso no Redis impl)
    @Query("SELECT DISTINCT b FROM BookSQLDataModel b JOIN FETCH b.genre LEFT JOIN FETCH b.authors WHERE b.pk = :pk")
    Optional<BookSQLDataModel> findByPkWithRelations(@Param("pk") String pk);

    @Query("SELECT b FROM BookSQLDataModel b WHERE b.genre.genre LIKE CONCAT('%', :genre, '%')")
    List<BookSQLDataModel> findByGenre(@Param("genre") String genre);

    @Query("SELECT b FROM BookSQLDataModel b WHERE b.title.title LIKE CONCAT('%', :title, '%')")
    List<BookSQLDataModel> findByTitle(@Param("title") String title);

    @Query(value = "SELECT b.* FROM book b " +
            "JOIN book_authors ba ON b.PK = ba.BOOK_PK " +
            "JOIN authorsqldata_model a ON ba.AUTHOR_NUMBER = a.AUTHOR_NUMBER " +
            "WHERE a.NAME LIKE :authorName", nativeQuery = true)
    List<BookSQLDataModel> findByAuthorName(@Param("authorName") String authorName);

    @Query(value = "SELECT b.* FROM book b " +
            "JOIN book_authors ba ON b.PK = ba.BOOK_PK " +
            "WHERE ba.AUTHOR_NUMBER = :authorNumber", nativeQuery = true)
    List<BookSQLDataModel> findBooksByAuthorNumber(@Param("authorNumber") String authorNumber);

    @Query("SELECT new pt.psoft.g1.psoftg1.bookmanagement.services.BookCountDTO(b, COUNT(l.pk)) " +
           "FROM LendingSQLDataModel l JOIN l.book b " +
           "WHERE l.startDate > :oneYearAgo " +
           "GROUP BY b " +
           "ORDER BY COUNT(l.pk) DESC")
    Page<BookCountDTO> findTop5BooksLent(@Param("oneYearAgo") LocalDate oneYearAgo, Pageable pageable);
}
