package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.repositories.impl.relational;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.util.StringUtils;
import org.springframework.stereotype.Repository;

import jakarta.persistence.criteria.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import lombok.RequiredArgsConstructor;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.mappers.impl.LendingSQLMapper;
import pt.psoft.g1.psoftg1.lendingmanagement.model.Lending;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.LendingSQLDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookSQLDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infraestructure.datamodels.impl.ReaderDetailsSQLDataModel;
import pt.psoft.g1.psoftg1.lendingmanagement.repositories.LendingRepository;
import pt.psoft.g1.psoftg1.shared.services.Page;

@Profile("jpa")
@Primary
@RequiredArgsConstructor
@Repository
public class LendingRepositoryRelationalImpl implements LendingRepository
{
    private final SpringDataLendingRepository lendingRepo;
    private final LendingSQLMapper lendingSQLMapper;
    private final EntityManager em;

    @Override
    public Optional<Lending> findByLendingNumber(String lendingNumber)
    {
        Optional<LendingSQLDataModel> dmOpt = lendingRepo.findByLendingNumber(lendingNumber);
        if (dmOpt.isPresent())
        {
            return Optional.ofNullable(lendingSQLMapper.toDomain(dmOpt.get()));
        }
        else
        {
            return Optional.empty();
        }
    }

    @Override
    public List<Lending> listByReaderNumberAndIsbn(String readerNumber, String isbn)
    {
        List<Lending> lendings = new ArrayList<>();
        for (LendingSQLDataModel dm: lendingRepo.listByReaderNumberAndIsbn(readerNumber, isbn))
        {
            lendings.add(lendingSQLMapper.toDomain(dm));
        }

        return lendings;
    }

    @Override
    public int getCountFromCurrentYear()
    {
        return lendingRepo.getCountFromCurrentYear();
    }

    @Override
    public List<Lending> listOutstandingByReaderNumber(String readerNumber)
    {
        List<Lending> lendings = new ArrayList<>();
        for (LendingSQLDataModel dm: lendingRepo.listOutstandingByReaderNumber(readerNumber))
        {
            lendings.add(lendingSQLMapper.toDomain(dm));
        }

        return lendings;
    }

    @Override
    public Double getAverageDuration()
    {
        return lendingRepo.getAverageDuration();
    }

    @Override
    public Double getAvgLendingDurationByIsbn(String isbn)
    {
        return lendingRepo.getAvgLendingDurationByIsbn(isbn);
    }

    @Override
    public List<Lending> getOverdue(Page page)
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

        List<Lending> lendings = new ArrayList<>();

        for (LendingSQLDataModel lendingDm : q.getResultList()) {
            lendings.add(lendingSQLMapper.toDomain(lendingDm));
        }

        return lendings;
    }

    @Override
    public List<Lending> searchLendings(Page page, String readerNumber, String isbn, Boolean returned, LocalDate startDate, LocalDate endDate)
    {
        final CriteriaBuilder cb = em.getCriteriaBuilder();
        final CriteriaQuery<LendingSQLDataModel> cq = cb.createQuery(LendingSQLDataModel.class);
        final Root<LendingSQLDataModel> lendingRoot = cq.from(LendingSQLDataModel.class);
        cq.select(lendingRoot);

        final List<Predicate> where = new ArrayList<>();

        // If filtering by readerNumber, add a root for ReaderDetailsSQLDataModel and relate via PK
        Root<ReaderDetailsSQLDataModel> readerRoot = null;
        if (StringUtils.hasText(readerNumber))
        {
            readerRoot = cq.from(ReaderDetailsSQLDataModel.class);
            where.add(cb.equal(lendingRoot.get("readerPk"), readerRoot.get("pk")));
            // readerNumber is an embeddable inside ReaderDetailsSQLDataModel: readerNumber.readerNumber
            where.add(cb.equal(readerRoot.get("readerNumber").get("readerNumber"), readerNumber));
        }

        // If filtering by isbn, add a root for BookSQLDataModel and relate via PK
        Root<BookSQLDataModel> bookRoot = null;
        if (StringUtils.hasText(isbn))
        {
            bookRoot = cq.from(BookSQLDataModel.class);
            where.add(cb.equal(lendingRoot.get("bookPk"), bookRoot.get("pk")));
            where.add(cb.equal(bookRoot.get("isbn"), isbn));
        }

        if (returned != null)
        {
            if(returned)
            {
                where.add(cb.isNotNull(lendingRoot.get("returnedDate")));
            }
            else
            {
                where.add(cb.isNull(lendingRoot.get("returnedDate")));
            }
        }
        if(startDate!=null)
        {
            where.add(cb.greaterThanOrEqualTo(lendingRoot.get("startDate"), startDate));
        }
        if(endDate!=null)
        {
            where.add(cb.lessThanOrEqualTo(lendingRoot.get("startDate"), endDate));
        }

        cq.where(where.toArray(new Predicate[0]));
        cq.orderBy(cb.asc(lendingRoot.get("lendingNumber")));

        final TypedQuery<LendingSQLDataModel> q = em.createQuery(cq);
        q.setFirstResult((page.getNumber() - 1) * page.getLimit());
        q.setMaxResults(page.getLimit());

        List<Lending> lendings = new ArrayList<>();

        for (LendingSQLDataModel lendingDm : q.getResultList())
        {
            lendings.add(lendingSQLMapper.toDomain(lendingDm));
        }

        return lendings;
    }

    @Override
    public Lending save(Lending lending)
    {
        // map to data model, save, map back via mapper
        pt.psoft.g1.psoftg1.lendingmanagement.repositories.LendingDataModel dm = lendingSQLMapper.toDataModel(lending);
        LendingSQLDataModel saved = lendingRepo.save((LendingSQLDataModel) dm);
        return lendingSQLMapper.toDomain(saved);
    }

    @Override
    public void delete(Lending lending)
    {
        pt.psoft.g1.psoftg1.lendingmanagement.repositories.LendingDataModel dm = lendingSQLMapper.toDataModel(lending);
        try {
            Long pk = dm.getPk();
            if (pk != null) lendingRepo.deleteById(pk);
        } catch (Exception ignored) {}
    }

}
