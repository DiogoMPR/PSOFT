package pt.psoft.g1.psoftg1.genremanagement.infrastructure.repositories.impl.non_relational;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.*;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.bookmanagement.services.GenreBookCountDTO;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreMongoDataModel;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.mappers.impl.GenreMongoMapper;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;
import pt.psoft.g1.psoftg1.genremanagement.repositories.GenreRepository;
import pt.psoft.g1.psoftg1.genremanagement.services.GenreLendingsDTO;
import pt.psoft.g1.psoftg1.genremanagement.services.GenreLendingsPerMonthDTO;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * MongoDB implementation of the {@link GenreRepository}.
 * <p>
 * This class provides CRUD operations and aggregation-based queries
 * for managing {@link Genre} domain objects stored in MongoDB.
 * </p>
 *
 * <p>Active under the "mongo" Spring profile.</p>
 */
@Profile("mongodb")
@Primary
@Component
@RequiredArgsConstructor
public class GenreRepositoryMongoImpl implements GenreRepository {

    private final SpringDataGenreMongoRepository springDataRepository;
    private final GenreMongoMapper mapper;
    private final MongoTemplate mongoTemplate;

    /**
     * Saves a {@link Genre} domain object to MongoDB.
     *
     * @param genre the domain object to be saved
     * @return the persisted {@link Genre}
     */
    @Override
    public Genre save(Genre genre) {
        GenreMongoDataModel saved = springDataRepository.save(mapper.toDataModel(genre));
        return mapper.toDomain(saved);
    }

    /**
     * Retrieves all genres from MongoDB.
     *
     * @return an {@link Iterable} of all {@link Genre} domain objects
     */
    @Override
    public Iterable<Genre> findAll() {
        return springDataRepository.findAll()
                .stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    /**
     * Finds a genre by its name.
     *
     * @param genreName the genre name
     * @return an {@link Optional} containing the found {@link Genre}, or empty if not found
     */
    @Override
    public Optional<Genre> findByString(String genreName) {
        return springDataRepository.findByString(genreName)
                .map(mapper::toDomain);
    }

    /**
     * Finds the top 5 genres by book count.
     *
     * @param pageable pagination information
     * @return a {@link Page} of {@link GenreBookCountDTO}
     */
    @Override
    public Page<GenreBookCountDTO> findTop5GenreByBookCount(Pageable pageable) {
        List<GenreBookCountDTO> results = springDataRepository.findTop5GenreByBookCount(pageable);
        return new org.springframework.data.domain.PageImpl<>(results, pageable, results.size());
    }

    /**
     * Calculates the average number of lendings per genre in the given month.
     * It aggregates all lendings whose startDate falls within the given month.
     */
    @Override
    public List<GenreLendingsDTO> getAverageLendingsInMonth(LocalDate month, pt.psoft.g1.psoftg1.shared.services.Page page) {
        LocalDate startOfMonth = month.withDayOfMonth(1);
        LocalDate endOfMonth = month.withDayOfMonth(month.lengthOfMonth());

        MatchOperation matchOperation = Aggregation.match(Criteria.where("startDate")
                .gte(startOfMonth)
                .lte(endOfMonth));

        LookupOperation lookupGenre = Aggregation.lookup("genre", "book.genreId", "_id", "genre");

        GroupOperation groupByGenre = Aggregation.group("genre.name")
                .count().as("lendingsCount")
                .avg("lendingsCount").as("averageLendings");

        ProjectionOperation project = Aggregation.project()
                .and("_id").as("genre")
                .andInclude("averageLendings");

        Aggregation aggregation = Aggregation.newAggregation(
                matchOperation, lookupGenre, groupByGenre, project
        );

        return mongoTemplate.aggregate(aggregation, "lending", GenreLendingsDTO.class)
                .getMappedResults();
    }

    /**
     * Calculates the total number of lendings per month for the last 12 months, grouped by genre.
     */
    @Override
    public List<GenreLendingsPerMonthDTO> getLendingsPerMonthLastYearByGenre() {
        LocalDate oneYearAgo = LocalDate.now().minusYears(1);

        MatchOperation matchOperation = Aggregation.match(Criteria.where("startDate").gte(oneYearAgo));

        LookupOperation lookupGenre = Aggregation.lookup("genre", "book.genreId", "_id", "genre");

        ProjectionOperation projectToMonth = Aggregation.project()
                .andExpression("month(startDate)").as("month")
                .and("genre.name").as("genre");

        GroupOperation groupByGenreAndMonth = Aggregation.group("genre", "month")
                .count().as("totalLendings");

        ProjectionOperation project = Aggregation.project()
                .and("_id.genre").as("genre")
                .and("_id.month").as("month")
                .and("totalLendings").as("lendingsCount");

        Aggregation aggregation = Aggregation.newAggregation(
                matchOperation, lookupGenre, projectToMonth, groupByGenreAndMonth, project
        );

        return mongoTemplate.aggregate(aggregation, "lending", GenreLendingsPerMonthDTO.class)
                .getMappedResults();
    }

    /**
     * Calculates the average duration of lendings per month within the given date range.
     * Duration = days between startDate and returnedDate.
     */
    @Override
    public List<GenreLendingsPerMonthDTO> getLendingsAverageDurationPerMonth(LocalDate startDate, LocalDate endDate) {
        MatchOperation matchOperation = Aggregation.match(Criteria.where("startDate")
                .gte(startDate)
                .lte(endDate)
                .and("returnedDate").ne(null));

        LookupOperation lookupGenre = Aggregation.lookup("genre", "book.genreId", "_id", "genre");

        ProjectionOperation projectDuration = Aggregation.project()
                .andExpression("month(startDate)").as("month")
                .and("genre.name").as("genre")
                .andExpression("subtract(returnedDate, startDate)").as("durationDays");

        GroupOperation groupByGenreAndMonth = Aggregation.group("genre", "month")
                .avg("durationDays").as("averageDuration");

        ProjectionOperation project = Aggregation.project()
                .and("_id.genre").as("genre")
                .and("_id.month").as("month")
                .and("averageDuration").as("averageDurationDays");

        Aggregation aggregation = Aggregation.newAggregation(
                matchOperation, lookupGenre, projectDuration, groupByGenreAndMonth, project
        );

        return mongoTemplate.aggregate(aggregation, "lending", GenreLendingsPerMonthDTO.class)
                .getMappedResults();
    }

    /**
     * Deletes a {@link Genre} from the MongoDB collection.
     *
     * @param genre the genre to delete
     */
    @Override
    public void delete(Genre genre) {
        springDataRepository.delete(mapper.toDataModel(genre));
    }
}
