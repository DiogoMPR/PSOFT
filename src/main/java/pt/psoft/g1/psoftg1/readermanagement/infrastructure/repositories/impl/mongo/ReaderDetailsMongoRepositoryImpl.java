package pt.psoft.g1.psoftg1.readermanagement.infrastructure.repositories.impl.mongo;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Mongo.ReaderDetailsMongoDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.mappers.impl.ReaderDetailsMongoMapper;
import pt.psoft.g1.psoftg1.readermanagement.model.ReaderDetails;
import pt.psoft.g1.psoftg1.readermanagement.repositories.ReaderRepository;
import pt.psoft.g1.psoftg1.readermanagement.services.ReaderBookCountDTO;
import pt.psoft.g1.psoftg1.readermanagement.services.SearchReadersQuery;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


/**
 * MongoDB's implementation of the {@link ReaderRepository} interface.
 * <p>
 * Provides MongoDB-based persistence operations for {@link ReaderDetails},
 * including aggregation-based queries to retrieve top readers filtered by
 * genre and date range.
 * </p>
 */
@Profile("mongodb")
@Primary
@RequiredArgsConstructor
@Component
public class ReaderDetailsMongoRepositoryImpl implements ReaderRepository {


    private final SpringDataMongoReaderRepository springDataRepository;
    private final ReaderDetailsMongoMapper mapper;
    private final MongoTemplate mongoTemplate;

    @Override
    public Optional<ReaderDetails> findByReaderNumber(String readerNumber) {
        return springDataRepository.findByReaderNumber(readerNumber)
                .map(mapper::toDomain);
    }

    @Override
    public List<ReaderDetails> findByPhoneNumber(String phoneNumber) {
        return springDataRepository.findByPhoneNumber(phoneNumber).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<ReaderDetails> findByUsername(String username) {
        return springDataRepository.findByReaderUsername(username)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<ReaderDetails> findByUserId(String userId) {
        return springDataRepository.findByReaderId(userId)
                .map(mapper::toDomain);
    }

    @Override
    public int getCountFromCurrentYear() {
        LocalDate now = LocalDate.now();
        LocalDate startOfYear = LocalDate.of(now.getYear(), 1, 1);
        LocalDate endOfYear = LocalDate.of(now.getYear(), 12, 31);
        return (int) springDataRepository.countReadersCreatedBetween(startOfYear, endOfYear);
    }

    @Override
    public ReaderDetails save(ReaderDetails readerDetails) {
        ReaderDetailsMongoDataModel dataModel = mapper.toDataModel(readerDetails);
        ReaderDetailsMongoDataModel saved = springDataRepository.save(dataModel);
        return mapper.toDomain(saved);
    }

    @Override
    public Iterable<ReaderDetails> findAll() {
        return springDataRepository.findAll().stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Page<ReaderDetails> findTopReaders(Pageable pageable) {
        return springDataRepository.findAll(pageable)
                .map(mapper::toDomain);
    }

    @Override
    public Page<ReaderBookCountDTO> findTopByGenre(Pageable pageable, String genre, LocalDate startDate, LocalDate endDate) {
        return springDataRepository.findTopByGenre(pageable, genre, startDate, endDate);
    }

    @Override
    public void delete(ReaderDetails readerDetails) {
        springDataRepository.findByReaderId(readerDetails.getPk())
                .ifPresent(springDataRepository::delete);
    }

    @Override
    public List<ReaderDetails> searchReaderDetails(pt.psoft.g1.psoftg1.shared.services.Page page, SearchReadersQuery query) {
        Query mongoQuery = new Query();

        List<Criteria> criteriaList = new ArrayList<>();

        if (query.getName() != null && !query.getName().isBlank()) {
            criteriaList.add(Criteria.where("reader.name").regex(".*" + query.getName() + ".*", "i"));
        }

        if (query.getEmail() != null && !query.getEmail().isBlank()) {
            criteriaList.add(Criteria.where("reader.username").is(query.getEmail()));
        }

        if (query.getPhoneNumber() != null && !query.getPhoneNumber().isBlank()) {
            criteriaList.add(Criteria.where("phoneNumber.phoneNumber").is(query.getPhoneNumber()));
        }

        if (!criteriaList.isEmpty()) {
            mongoQuery.addCriteria(new Criteria().orOperator(criteriaList.toArray(new Criteria[0])));
        }

        int skip = (page.getNumber() - 1) * page.getLimit();
        mongoQuery.skip(skip).limit(page.getLimit());

        if (query.getName() != null && !query.getName().isBlank()) {
            mongoQuery.with(Sort.by(Sort.Direction.ASC, "reader.name"));
        } else if (query.getEmail() != null && !query.getEmail().isBlank()) {
            mongoQuery.with(Sort.by(Sort.Direction.ASC, "reader.username"));
        } else if (query.getPhoneNumber() != null && !query.getPhoneNumber().isBlank()) {
            mongoQuery.with(Sort.by(Sort.Direction.ASC, "phoneNumber.phoneNumber"));
        }

        List<ReaderDetailsMongoDataModel> results = mongoTemplate.find(mongoQuery, ReaderDetailsMongoDataModel.class);

        return results.stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }
}
