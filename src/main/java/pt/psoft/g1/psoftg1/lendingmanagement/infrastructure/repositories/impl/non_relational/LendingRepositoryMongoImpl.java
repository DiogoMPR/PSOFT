package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.repositories.impl.non_relational;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.*;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.LendingMongoDataModel;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.mappers.impl.LendingMongoMapper;
import pt.psoft.g1.psoftg1.lendingmanagement.model.Lending;
import pt.psoft.g1.psoftg1.lendingmanagement.repositories.LendingRepository;
import pt.psoft.g1.psoftg1.shared.services.Page;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.*;


/**
 * MongoDB implementation of the Lending repository.
 * <p>
 * This class provides access to lending records stored in a MongoDB collection.
 * It uses {@link SpringDataLendingMongoRepository} for standard CRUD operations
 * and {@link MongoTemplate} for custom aggregation queries.
 * </p>
 *
 * <p>Active only under the {@code mongo} Spring profile.</p>
 */
@Profile("mongodb")
@Primary
@Component
@RequiredArgsConstructor
public class LendingRepositoryMongoImpl implements LendingRepository {

    private final SpringDataLendingMongoRepository lendingRepo;
    private final LendingMongoMapper lendingMongoMapper;
    private final MongoTemplate mongoTemplate;

    /**
     * Finds a lending by its natural key ({@code lendingNumber}).
     *
     * @param lendingNumber the natural lending identifier
     * @return an {@link Optional} containing the corresponding {@link Lending}, if found
     */
    @Override
    public Optional<Lending> findByLendingNumber(String lendingNumber) {
        return lendingRepo.findByLendingNumber(lendingNumber)
                .map(lendingMongoMapper::toDomainModel);
    }

    /**
     * Lists all lendings for a given reader and book ISBN.
     *
     * @param readerNumber the reader’s unique number
     * @param isbn         the book’s ISBN
     * @return a list of domain {@link Lending} objects
     */
    @Override
    public List<Lending> listByReaderNumberAndIsbn(String readerNumber, String isbn) {
        return lendingRepo.listByReaderNumberAndIsbn(readerNumber, isbn)
                .stream()
                .map(lendingMongoMapper::toDomainModel)
                .toList();
    }

    /**
     * Counts the number of lendings registered in the current year.
     *
     * @return the count of lendings started in the current year
     */
    @Override
    public int getCountFromCurrentYear() {
        int currentYear = LocalDate.now().getYear();

        MatchOperation matchByYear = match(
                Criteria.where("startDate").gte(LocalDate.of(currentYear, 1, 1))
                        .lt(LocalDate.of(currentYear + 1, 1, 1))
        );

        GroupOperation count = group().count().as("total");

        Aggregation agg = newAggregation(matchByYear, count);
        AggregationResults<CountResult> results = mongoTemplate.aggregate(agg, "lending", CountResult.class);

        return results.getUniqueMappedResult() != null ? results.getUniqueMappedResult().getTotal() : 0;
    }

    /**
     * Calculates the average duration (in days) of all completed lendings.
     *
     * @return the average lending duration, or {@code null} if no records are found
     */
    @Override
    public Double getAverageDuration() {
        ProjectionOperation projectDuration = project()
                .andExpression("{$dateDiff: { startDate: '$startDate', endDate: '$returnedDate', unit: 'day' }}")
                .as("duration");

        GroupOperation average = group().avg("duration").as("avgDuration");

        Aggregation agg = newAggregation(projectDuration, average);
        AggregationResults<AverageResult> results = mongoTemplate.aggregate(agg, "lending", AverageResult.class);

        return results.getUniqueMappedResult() != null ? results.getUniqueMappedResult().getAvgDuration() : null;
    }

    /**
     * Calculates the average lending duration (in days) for a specific book ISBN.
     *
     * @param isbn the book’s ISBN
     * @return the average lending duration for that ISBN, or {@code null} if no records are found
     */
    @Override
    public Double getAvgLendingDurationByIsbn(String isbn) {
        MatchOperation matchByIsbn = match(Criteria.where("book.isbn").is(isbn));

        ProjectionOperation projectDuration = project()
                .andExpression("{$dateDiff: { startDate: '$startDate', endDate: '$returnedDate', unit: 'day' }}")
                .as("duration");

        GroupOperation average = group().avg("duration").as("avgDuration");

        Aggregation agg = newAggregation(matchByIsbn, projectDuration, average);
        AggregationResults<AverageResult> results = mongoTemplate.aggregate(agg, "lending", AverageResult.class);

        return results.getUniqueMappedResult() != null ? results.getUniqueMappedResult().getAvgDuration() : null;
    }

    @Override
    public List<Lending> getOverdue(Page page) {
        MatchOperation matchOverdue = match(
                Criteria.where("returnedDate").is(null)
                        .and("limitDate").lt(LocalDate.now())
        );

        SortOperation sort = sort(org.springframework.data.domain.Sort.by("limitDate").ascending());
        SkipOperation skip = skip((long) (page.getNumber() - 1) * page.getLimit());
        LimitOperation limit = limit(page.getLimit());

        Aggregation agg = newAggregation(matchOverdue, sort, skip, limit);

        AggregationResults<LendingMongoDataModel> results =
                mongoTemplate.aggregate(agg, "lending", LendingMongoDataModel.class);

        return results.getMappedResults().stream()
                .map(lendingMongoMapper::toDomainModel)
                .toList();
    }

    @Override
    public List<Lending> searchLendings(Page page, String readerNumber, String isbn, Boolean returned, LocalDate startDate, LocalDate endDate) {
        Criteria criteria = new Criteria();

        if (readerNumber != null && !readerNumber.isEmpty()) {
            criteria = criteria.and("readerDetails.readerNumber").is(readerNumber);
        }

        if (isbn != null && !isbn.isEmpty()) {
            criteria = criteria.and("book.isbn").is(isbn);
        }

        if (returned != null) {
            if (returned) {
                criteria = criteria.and("returnedDate").ne(null);
            } else {
                criteria = criteria.and("returnedDate").is(null);
            }
        }

        if (startDate != null) {
            criteria = criteria.and("startDate").gte(startDate);
        }

        if (endDate != null) {
            criteria = criteria.and("limitDate").lte(endDate);
        }

        MatchOperation match = match(criteria);
        SortOperation sort = sort(org.springframework.data.domain.Sort.by("startDate").descending());
        SkipOperation skip = skip((long) (page.getNumber() - 1) * page.getLimit());
        LimitOperation limit = limit(page.getLimit());

        Aggregation agg = newAggregation(match, sort, skip, limit);

        AggregationResults<LendingMongoDataModel> results =
                mongoTemplate.aggregate(agg, "lending", LendingMongoDataModel.class);

        return results.getMappedResults().stream()
                .map(lendingMongoMapper::toDomainModel)
                .toList();
    }

    @Override
    public Lending save(Lending lending) {
        LendingMongoDataModel lendingMongo = lendingMongoMapper.toDataModel(lending);
        LendingMongoDataModel saved = lendingRepo.save(lendingMongo);
        return lendingMongoMapper.toDomainModel(saved);
    }

    @Override
    public void delete(Lending lending) {
        if (lending == null || lending.getLendingNumber() == null) {
            throw new IllegalArgumentException("Lending or Lending number cannot be null");
        }

        LendingMongoDataModel dataModel = lendingMongoMapper.toDataModel(lending);

        lendingRepo.deleteById(dataModel.getId());
    }

    /**
     * Lists all outstanding lendings (not yet returned) for a given reader.
     *
     * @param readerNumber the reader’s unique number
     * @return a list of lendings not yet returned
     */
    @Override
    public List<Lending> listOutstandingByReaderNumber(String readerNumber) {
        return lendingRepo.listOutstandingByReaderNumber(readerNumber)
                .stream()
                .map(lendingMongoMapper::toDomainModel)
                .toList();
    }

    // --- Helper Classes for Aggregation Results ---

    public static class CountResult {
        private int total;
        public int getTotal() { return total; }
        public void setTotal(int total) { this.total = total; }
    }

    public static class AverageResult {
        private Double avgDuration;
        public Double getAvgDuration() { return avgDuration; }
        public void setAvgDuration(Double avgDuration) { this.avgDuration = avgDuration; }
    }
}
