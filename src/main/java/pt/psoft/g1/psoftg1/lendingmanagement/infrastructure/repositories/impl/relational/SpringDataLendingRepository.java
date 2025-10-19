package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.repositories.impl.relational;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.LendingSQLDataModel;

import java.util.List;
import java.util.Optional;

@Repository
public interface SpringDataLendingRepository extends CrudRepository<LendingSQLDataModel, Long>
{

    @Query("SELECT l " +
            "FROM LendingSQLDataModel l " +
            "WHERE l.lendingNumber = :lendingNumber")
    Optional<LendingSQLDataModel> findByLendingNumber(@Param("lendingNumber") String lendingNumber);

    @Query("SELECT l " +
            "FROM LendingSQLDataModel l, pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookSQLDataModel b, " +
            "     pt.psoft.g1.psoftg1.readermanagement.infraestructure.datamodels.impl.ReaderDetailsSQLDataModel r " +
            "WHERE l.bookPk = b.pk " +
            "AND l.readerPk = r.pk " +
            "AND b.isbn = :isbn " +
            "AND r.readerNumber.readerNumber = :readerNumber")
    List<LendingSQLDataModel> listByReaderNumberAndIsbn(@Param("readerNumber") String readerNumber, @Param("isbn") String isbn);

    @Query("SELECT COUNT(l) " +
            "FROM LendingSQLDataModel l " +
            "WHERE FUNCTION('YEAR', l.startDate) = FUNCTION('YEAR', CURRENT_DATE)")
    int getCountFromCurrentYear();

    @Query("SELECT l " +
            "FROM LendingSQLDataModel l, pt.psoft.g1.psoftg1.readermanagement.infraestructure.datamodels.impl.ReaderDetailsSQLDataModel r " +
            "WHERE l.readerPk = r.pk " +
            "AND r.readerNumber.readerNumber = :readerNumber " +
            "AND l.returnedDate IS NULL")
    List<LendingSQLDataModel> listOutstandingByReaderNumber(@Param("readerNumber") String readerNumber);

    @Query(value =
            "SELECT AVG(DATEDIFF(day, l.start_date, l.returned_date)) " +
                    "FROM lending l"
            , nativeQuery = true)
    Double getAverageDuration();

    @Query(value =
            "SELECT AVG(DATEDIFF(day, l.start_date, l.returned_date)) " +
                    "FROM lending l " +
                    "JOIN BOOK b ON l.BOOK_PK = b.PK " +
                    "WHERE b.ISBN = :isbn"
            , nativeQuery = true)
    Double getAvgLendingDurationByIsbn(@Param("isbn") String isbn);
}