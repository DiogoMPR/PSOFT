package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.repositories.impl.relational;

import jakarta.persistence.TypedQuery;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.LendingSQLDataModel;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.*;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.readermanagement.model.ReaderDetails;
import pt.psoft.g1.psoftg1.shared.services.Page;

import java.time.LocalDate;
import java.util.*;

@Profile({"jpa", "jpa_redis"})
@Repository
public interface SpringDataLendingRepository extends LendingRepoCustom, CrudRepository<LendingSQLDataModel, String>
{

    @Query("SELECT l FROM LendingSQLDataModel l WHERE l.lendingNumber.lendingNumber = :lendingNumber")
    Optional<LendingSQLDataModel> findByLendingNumber(String lendingNumber);

    //http://www.h2database.com/html/commands.html

    @Query("SELECT l FROM LendingSQLDataModel l JOIN BookSQLDataModel b ON l.book.pk = b.pk JOIN ReaderDetailsSQLDataModel r ON l.readerDetails.pk = r.pk WHERE b.isbn.isbn = :isbn AND r.readerNumber.readerNumber = :readerNumber ")
    List<LendingSQLDataModel> listByReaderNumberAndIsbn(String readerNumber, String isbn);

    @Query("SELECT COUNT (l) FROM LendingSQLDataModel l WHERE YEAR(l.startDate) = YEAR(CURRENT_DATE)")
    int getCountFromCurrentYear();

    @Query("SELECT l FROM LendingSQLDataModel l JOIN ReaderDetailsSQLDataModel r ON l.readerDetails.pk = r.pk WHERE r.readerNumber.readerNumber = :readerNumber AND l.returnedDate IS NULL")
    List<LendingSQLDataModel> listOutstandingByReaderNumber(@Param("readerNumber") String readerNumber);

    @Query(value =
            "SELECT AVG(DATEDIFF(l.start_date, l.returned_date)) " +
            "FROM lendingsqldata_model l"
            , nativeQuery = true)
    Double getAverageDuration();

    @Query(value =
            "SELECT AVG(DATEDIFF(l.start_date, l.returned_date)) " +
                    "FROM lendingsqldata_model l " +
                    "JOIN book b ON l.BOOK_PK = b.PK " +
                    "WHERE b.ISBN = :isbn"
            , nativeQuery = true)
    Double getAvgLendingDurationByIsbn(@Param("isbn") String isbn);
}


interface LendingRepoCustom {
    List<LendingSQLDataModel> getOverdue(Page page);
    List<LendingSQLDataModel> searchLendings(Page page, String readerNumber, String isbn, Boolean returned, LocalDate startDate, LocalDate endDate);
//    List<ReaderAverageDto> getAverageMonthlyPerReader(LocalDate startDate, LocalDate endDate);

}

@RequiredArgsConstructor
class LendingRepoCustomImpl implements LendingRepoCustom {
    // get the underlying JPA Entity Manager via spring thru constructor dependency
    // injection
    private final EntityManager em;

    @Override
    public List<LendingSQLDataModel> getOverdue(Page page)
    {

        final CriteriaBuilder cb = em.getCriteriaBuilder();
        final CriteriaQuery<LendingSQLDataModel> cq = cb.createQuery(LendingSQLDataModel.class);
        final Root<LendingSQLDataModel> root = cq.from(LendingSQLDataModel.class);
        cq.select(root);

        final List<Predicate> where = new ArrayList<>();

        // Select overdue lendings where returnedDate is null and limitDate is before the current date
        where.add(cb.isNull(root.get("returnedDate")));
        where.add(cb.lessThan(root.get("limitDate"), LocalDate.now()));

        cq.where(where.toArray(new Predicate[0]));
        cq.orderBy(cb.asc(root.get("limitDate"))); // Order by limitDate, oldest first

        final TypedQuery<LendingSQLDataModel> q = em.createQuery(cq);
        q.setFirstResult((page.getNumber() - 1) * page.getLimit());
        q.setMaxResults(page.getLimit());

        return q.getResultList();
    }

    public List<LendingSQLDataModel> searchLendings(Page page, String readerNumber, String isbn, Boolean returned, LocalDate startDate, LocalDate endDate){
        final CriteriaBuilder cb = em.getCriteriaBuilder();
        final CriteriaQuery<LendingSQLDataModel> cq = cb.createQuery(LendingSQLDataModel.class);
        final Root<LendingSQLDataModel> lendingRoot = cq.from(LendingSQLDataModel.class);
        final Join<LendingSQLDataModel, Book> bookJoin = lendingRoot.join("book");
        final Join<LendingSQLDataModel, ReaderDetails> readerDetailsJoin = lendingRoot.join("readerDetails");
        cq.select(lendingRoot);

        final List<Predicate> where = new ArrayList<>();

        if (StringUtils.hasText(readerNumber))
            where.add(cb.like(readerDetailsJoin.get("readerNumber").get("readerNumber"), readerNumber));
        if (StringUtils.hasText(isbn))
            where.add(cb.like(bookJoin.get("isbn").get("isbn"), isbn));
        if (returned != null){
            if(returned){
                where.add(cb.isNotNull(lendingRoot.get("returnedDate")));
            }else{
                where.add(cb.isNull(lendingRoot.get("returnedDate")));
            }
        }
        if(startDate!=null)
            where.add(cb.greaterThanOrEqualTo(lendingRoot.get("startDate"), startDate));
        if(endDate!=null)
            where.add(cb.lessThanOrEqualTo(lendingRoot.get("startDate"), endDate));

        cq.where(where.toArray(new Predicate[0]));
        cq.orderBy(cb.asc(lendingRoot.get("lendingNumber")));

        final TypedQuery<LendingSQLDataModel> q = em.createQuery(cq);
        q.setFirstResult((page.getNumber() - 1) * page.getLimit());
        q.setMaxResults(page.getLimit());

        return q.getResultList();
    }
}
