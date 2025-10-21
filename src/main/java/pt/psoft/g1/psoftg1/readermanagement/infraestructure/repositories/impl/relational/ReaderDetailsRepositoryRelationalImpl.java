package pt.psoft.g1.psoftg1.readermanagement.infraestructure.repositories.impl.relational;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.lang.reflect.Method;
import java.lang.reflect.Field;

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
    
    // helper: cria um Reader domain básico a partir do ReaderSQLDataModel (usado no momento da resposta)
    private pt.psoft.g1.psoftg1.usermanagement.model.Reader buildReaderDomainFromDataModel(pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.ReaderSQLDataModel readerDm) {
        if (readerDm == null) return null;
        try {
            pt.psoft.g1.psoftg1.usermanagement.model.Reader r = pt.psoft.g1.psoftg1.usermanagement.model.Reader.class.getDeclaredConstructor().newInstance();
            try { String uname = readerDm.getUsername(); if (uname != null) r.setUsername(uname); } catch (Exception ignored) {}
            try {
                Object nameObj = readerDm.getName();
                if (nameObj != null) {
                    try { Method m = nameObj.getClass().getMethod("getName"); Object inn = m.invoke(nameObj); if (inn != null) r.setName(inn.toString()); }
                    catch (NoSuchMethodException ns) { r.setName(nameObj.toString()); }
                }
            } catch (Exception ignored) {}
            try { Long id = readerDm.getId(); if (id != null) { try { r.getClass().getMethod("setId", Long.class).invoke(r, id); } catch (NoSuchMethodException ns) { try { Field fid = r.getClass().getDeclaredField("id"); fid.setAccessible(true); fid.set(r, id); } catch (Exception ignored) {} } } } catch (Exception ignored) {}
            return r;
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public Optional<ReaderDetails> findByReaderNumber(@NotNull String readerNumber) {
        return sqlRepo.findByReaderNumber(readerNumber)
                .map(dm -> {
                    ReaderDetails rd = sqlMapper.toDomain(dm);
                    try {
                        var readerDm = dm.getReader();
                        if (readerDm != null) rd.setReader(buildReaderDomainFromDataModel(readerDm));
                    } catch (Exception ignored) {}
                    return rd;
                });
    }

    @Override
    public List<ReaderDetails> findByPhoneNumber(@NotNull String phoneNumber) {
        List<ReaderDetails> result = new ArrayList<>();
        for (var d : sqlRepo.findByPhoneNumber(phoneNumber)) {
            ReaderDetails rd = sqlMapper.toDomain(d);
            try { if (d.getReader() != null) rd.setReader(buildReaderDomainFromDataModel(d.getReader())); } catch (Exception ignored) {}
            result.add(rd);
        }
        return result;
    }

    @Override
    public Optional<ReaderDetails> findByUsername(@NotNull String username) {
        return sqlRepo.findByUsername(username).map(dm -> {
            ReaderDetails rd = sqlMapper.toDomain(dm);
            try { if (dm.getReader() != null) rd.setReader(buildReaderDomainFromDataModel(dm.getReader())); } catch (Exception ignored) {}
            return rd;
        });
    }

    @Override
    public Optional<ReaderDetails> findByUserId(@NotNull Long userId) {
        return sqlRepo.findByUserId(userId).map(dm -> {
            ReaderDetails rd = sqlMapper.toDomain(dm);
            try { if (dm.getReader() != null) rd.setReader(buildReaderDomainFromDataModel(dm.getReader())); } catch (Exception ignored) {}
            return rd;
        });
    }

    @Override
    public int getCountFromCurrentYear() {
        return sqlRepo.getCountFromCurrentYear();
    }

    @Override
    public ReaderDetails save(ReaderDetails readerDetails) {
        ReaderDetailsSQLDataModel dm = sqlMapper.toDataModel(readerDetails);
        ReaderDetailsSQLDataModel saved = sqlRepo.save(dm);
        ReaderDetails rd = sqlMapper.toDomain(saved);
        try { if (saved.getReader() != null) rd.setReader(buildReaderDomainFromDataModel(saved.getReader())); } catch (Exception ignored) {}
        return rd;
    }

    @Override
    public Iterable<ReaderDetails> findAll() {
        List<ReaderDetails> out = new ArrayList<>();
        for (var d : sqlRepo.findAll()) {
            ReaderDetails rd = sqlMapper.toDomain(d);
            try { if (d.getReader() != null) rd.setReader(buildReaderDomainFromDataModel(d.getReader())); } catch (Exception ignored) {}
            out.add(rd);
        }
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
            ReaderDetails rd = sqlMapper.toDomain(d);
            try { if (d.getReader() != null) rd.setReader(buildReaderDomainFromDataModel(d.getReader())); } catch (Exception ignored) {}
            out.add(rd);
        }
        return out;
    }
}