package pt.psoft.g1.psoftg1.readermanagement.infraestructure.repositories.impl.relational;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;
import pt.psoft.g1.psoftg1.readermanagement.infraestructure.datamodels.impl.ReaderDetailsSQLDataModel;
import pt.psoft.g1.psoftg1.readermanagement.services.ReaderBookCountDTO;
import pt.psoft.g1.psoftg1.readermanagement.services.SearchReadersQuery;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data repository for ReaderDetailsSQLDataModel + custom Criteria fragment.
 */
@Repository
public interface SpringDataReaderRepository extends CrudRepository<ReaderDetailsSQLDataModel, Long>, ReaderDetailsRepoCustom {

    @Query("SELECT r FROM ReaderDetailsSQLDataModel r WHERE r.readerNumber.readerNumber = :readerNumber")
    Optional<ReaderDetailsSQLDataModel> findByReaderNumber(@Param("readerNumber") String readerNumber);

    @Query("SELECT r FROM ReaderDetailsSQLDataModel r WHERE r.phoneNumber.phoneNumber = :phoneNumber")
    List<ReaderDetailsSQLDataModel> findByPhoneNumber(@Param("phoneNumber") String phoneNumber);

    @Query("SELECT r FROM ReaderDetailsSQLDataModel r WHERE r.reader.username = :username")
    Optional<ReaderDetailsSQLDataModel> findByUsername(@Param("username") String username);

    @Query("SELECT r FROM ReaderDetailsSQLDataModel r WHERE r.reader.id = :userId")
    Optional<ReaderDetailsSQLDataModel> findByUserId(@Param("userId") Long userId);

    @Query("SELECT COUNT(r) " +
            "FROM ReaderDetailsSQLDataModel r " +
            "JOIN r.reader u " +
            "WHERE FUNCTION('YEAR', u.createdAt) = FUNCTION('YEAR', CURRENT_DATE)")
    int getCountFromCurrentYear();

    @Query("SELECT r " +
           "FROM pt.psoft.g1.psoftg1.readermanagement.infraestructure.datamodels.impl.ReaderDetailsSQLDataModel r, " +
           "     pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.LendingSQLDataModel l " +
           "WHERE l.readerPk = r.pk " +
           "GROUP BY r " +
           "ORDER BY COUNT(l.pk) DESC")
    Page<ReaderDetailsSQLDataModel> findTopReaders(Pageable pageable);

    @Query("SELECT new pt.psoft.g1.psoftg1.readermanagement.services.ReaderBookCountDTO(r.reader.username, COUNT(l.pk)) " +
           "FROM pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.LendingSQLDataModel l, " +
           "     pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookSQLDataModel b, " +
           "     pt.psoft.g1.psoftg1.readermanagement.infraestructure.datamodels.impl.ReaderDetailsSQLDataModel r " +
           "WHERE l.bookPk = b.pk AND l.readerPk = r.pk " +
           "  AND (:genre IS NULL OR b.genre = :genre) " +
           "  AND (:startDate IS NULL OR l.startDate >= :startDate) " +
           "  AND (:endDate IS NULL OR l.startDate <= :endDate) " +
           "GROUP BY r.reader.username " +
           "ORDER BY COUNT(l.pk) DESC")
    Page<ReaderBookCountDTO> findTopByGenre(Pageable pageable,
                                           @Param("genre") String genre,
                                           @Param("startDate") java.time.LocalDate startDate,
                                           @Param("endDate") java.time.LocalDate endDate);
}

/**
 * Custom repository fragment contract (Criteria-based search).
 */
interface ReaderDetailsRepoCustom {
    List<ReaderDetailsSQLDataModel> searchReaderDetails(pt.psoft.g1.psoftg1.shared.services.Page page, SearchReadersQuery query);
}

/**
 * Implementation of the custom fragment using Criteria API.
 * Must be in same package so Spring Data will pick it up.
 */
@RequiredArgsConstructor
@Repository
class ReaderDetailsRepoCustomImpl implements ReaderDetailsRepoCustom {

    private final EntityManager em;

    @Override
    public List<ReaderDetailsSQLDataModel> searchReaderDetails(final pt.psoft.g1.psoftg1.shared.services.Page page, final SearchReadersQuery query) {

        final CriteriaBuilder cb = em.getCriteriaBuilder();
        final CriteriaQuery<ReaderDetailsSQLDataModel> cq = cb.createQuery(ReaderDetailsSQLDataModel.class);
        final Root<ReaderDetailsSQLDataModel> readerDetailsRoot = cq.from(ReaderDetailsSQLDataModel.class);

        // join with reader (ReaderSQLDataModel)
        final Join<?, ?> readerJoin = readerDetailsRoot.join("reader");

        cq.select(readerDetailsRoot);

        final List<Predicate> where = new ArrayList<>();
        if (StringUtils.hasText(query.getName())) {
            // name is an embeddable (NameDataModel) — access inner 'name' string property
            Expression<String> readerNameExpr = readerJoin.get("name").get("name");
            where.add(cb.like(cb.lower(readerNameExpr), "%" + query.getName().toLowerCase() + "%"));
            cq.orderBy(cb.asc(readerNameExpr));
        }
        if (StringUtils.hasText(query.getEmail())) {
            where.add(cb.equal(readerJoin.get("username"), query.getEmail()));
            cq.orderBy(cb.asc(readerJoin.get("username")));
        }
        if (StringUtils.hasText(query.getPhoneNumber())) {
            where.add(cb.equal(readerDetailsRoot.get("phoneNumber").get("phoneNumber"), query.getPhoneNumber()));
            cq.orderBy(cb.asc(readerDetailsRoot.get("phoneNumber").get("phoneNumber")));
        }

        if (!where.isEmpty()) {
            cq.where(cb.or(where.toArray(new Predicate[0])));
        }

        final TypedQuery<ReaderDetailsSQLDataModel> q = em.createQuery(cq);
        int first = Math.max(0, (page.getNumber() - 1) * page.getLimit());
        q.setFirstResult(first);
        q.setMaxResults(page.getLimit());

        return q.getResultList();
    }
}

