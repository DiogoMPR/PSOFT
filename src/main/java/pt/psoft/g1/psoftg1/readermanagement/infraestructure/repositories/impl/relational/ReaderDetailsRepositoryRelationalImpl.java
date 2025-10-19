package pt.psoft.g1.psoftg1.readermanagement.infraestructure.repositories.impl.relational;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;

import pt.psoft.g1.psoftg1.readermanagement.model.ReaderDetails;
import pt.psoft.g1.psoftg1.readermanagement.infraestructure.datamodels.impl.ReaderDetailsSQLDataModel;
import pt.psoft.g1.psoftg1.readermanagement.repositories.ReaderRepository;
import pt.psoft.g1.psoftg1.readermanagement.repositories.ReaderDetailsDataModelMapper;
import pt.psoft.g1.psoftg1.readermanagement.services.ReaderBookCountDTO;
import pt.psoft.g1.psoftg1.readermanagement.services.SearchReadersQuery;

@Profile("jpa")
@Primary
@RequiredArgsConstructor
@Component
public class ReaderDetailsRepositoryRelationalImpl implements ReaderRepository {

    private final SpringDataReaderRepository sqlRepo;
    private final ReaderDetailsDataModelMapper sqlMapper;

    @Override
    public Optional<ReaderDetails> findByReaderNumber(@NotNull String readerNumber) {
        return sqlRepo.findByReaderNumber(readerNumber)
                .map(sqlMapper::toDomain);
    }

    @Override
    public List<ReaderDetails> findByPhoneNumber(@NotNull String phoneNumber) {
        List<ReaderDetails> result = new ArrayList<>();
        for (var d : sqlRepo.findByPhoneNumber(phoneNumber)) {
            result.add(sqlMapper.toDomain(d));
        }
        return result;
    }

    @Override
    public Optional<ReaderDetails> findByUsername(@NotNull String username) {
        return sqlRepo.findByUsername(username).map(sqlMapper::toDomain);
    }

    @Override
    public Optional<ReaderDetails> findByUserId(@NotNull Long userId) {
        return sqlRepo.findByUserId(userId).map(sqlMapper::toDomain);
    }

    @Override
    public int getCountFromCurrentYear() {
        return sqlRepo.getCountFromCurrentYear();
    }

    @Override
    public ReaderDetails save(ReaderDetails readerDetails) {
        ReaderDetailsSQLDataModel dm = sqlMapper.toDataModel(readerDetails);
        ReaderDetailsSQLDataModel saved = sqlRepo.save(dm);
        return sqlMapper.toDomain(saved);
    }

    @Override
    public Iterable<ReaderDetails> findAll() {
        List<ReaderDetails> out = new ArrayList<>();
        for (var d : sqlRepo.findAll()) out.add(sqlMapper.toDomain(d));
        return out;
    }

    @Override
    public Page<ReaderDetails> findTopReaders(Pageable pageable) {
        Page<ReaderDetailsSQLDataModel> page = sqlRepo.findTopReaders(pageable);
        List<ReaderDetails> content = page.getContent().stream().map(sqlMapper::toDomain).collect(Collectors.toList());
        return new PageImpl<>(content, pageable, page.getTotalElements());
    }

    @Override
    public Page<ReaderBookCountDTO> findTopByGenre(Pageable pageable, String genre, LocalDate startDate, LocalDate endDate) {
        return sqlRepo.findTopByGenre(pageable, genre, startDate, endDate);
    }

    @Override
    public void delete(ReaderDetails readerDetails) {
        ReaderDetailsSQLDataModel dm = sqlMapper.toDataModel(readerDetails);
        if (dm != null && dm.getPk() != null) {
            sqlRepo.deleteById(dm.getPk());
        }
    }

    @Override
    public List<ReaderDetails> searchReaderDetails(pt.psoft.g1.psoftg1.shared.services.Page page, SearchReadersQuery query) {
        List<ReaderDetails> out = new ArrayList<>();
        List<ReaderDetailsSQLDataModel> found = sqlRepo.searchReaderDetails(page, query);
        for (var d : found) {
            out.add(sqlMapper.toDomain(d));
        }
        return out;
    }
}