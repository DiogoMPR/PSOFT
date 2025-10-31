package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.repositories.impl.relational;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookSQLDataModel;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.LendingSQLDataModel;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.mappers.impl.LendingSQLMapper;
import pt.psoft.g1.psoftg1.lendingmanagement.model.Lending;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Relational.ReaderDetailsSQLDataModel;
import pt.psoft.g1.psoftg1.shared.services.Page;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("LendingRepositoryRelationalImpl - Opaque-Box Tests")
class LendingRepositoryRelationalTest {

    @Mock
    private SpringDataLendingRepository lendingRepo;
    @Mock
    private LendingSQLMapper lendingSQLMapper;
    @Mock
    private EntityManager em;

    @InjectMocks
    private LendingRepositoryRelationalImpl repository;

    private LendingSQLDataModel sampleDataModel;
    private Lending sampleLending;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        BookSQLDataModel bookDm = mock(BookSQLDataModel.class);
        ReaderDetailsSQLDataModel readerDm = mock(ReaderDetailsSQLDataModel.class);

        sampleDataModel = mock(LendingSQLDataModel.class);
        when(sampleDataModel.getBook()).thenReturn(bookDm);
        when(sampleDataModel.getReaderDetails()).thenReturn(readerDm);

        sampleLending = mock(Lending.class);
    }

    @Test
    @DisplayName("Should find lending by number when exists")
    void testFindByLendingNumber_Found() {
        when(lendingRepo.findByLendingNumber("2025/1")).thenReturn(Optional.of(sampleDataModel));
        when(lendingSQLMapper.toDomain(sampleDataModel)).thenReturn(sampleLending);

        Optional<Lending> result = repository.findByLendingNumber("2025/1");

        assertTrue(result.isPresent());
        assertEquals(sampleLending, result.get());
        verify(lendingRepo).findByLendingNumber("2025/1");
        verify(lendingSQLMapper).toDomain(sampleDataModel);
    }

    @Test
    @DisplayName("Should return empty when lending not found by number")
    void testFindByLendingNumber_NotFound() {
        when(lendingRepo.findByLendingNumber("2025/1")).thenReturn(Optional.empty());

        Optional<Lending> result = repository.findByLendingNumber("2025/1");

        assertFalse(result.isPresent());
        verify(lendingRepo).findByLendingNumber("2025/1");
        verify(lendingSQLMapper, never()).toDomain(any());
    }

    @Test
    @DisplayName("Should list lendings by reader number and isbn")
    void testListByReaderNumberAndIsbn() {
        List<LendingSQLDataModel> dataModels = List.of(sampleDataModel);
        when(lendingRepo.listByReaderNumberAndIsbn("reader1", "isbn1")).thenReturn(dataModels);
        when(lendingSQLMapper.toDomain(sampleDataModel)).thenReturn(sampleLending);

        List<Lending> result = repository.listByReaderNumberAndIsbn("reader1", "isbn1");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(sampleLending, result.get(0));
        verify(lendingRepo).listByReaderNumberAndIsbn("reader1", "isbn1");
    }

    @Test
    @DisplayName("Should return count from current year")
    void testGetCountFromCurrentYear() {
        when(lendingRepo.getCountFromCurrentYear()).thenReturn(5);
        int count = repository.getCountFromCurrentYear();
        assertEquals(5, count);
        verify(lendingRepo).getCountFromCurrentYear();
    }

    @Test
    @DisplayName("Should list outstanding lendings by reader number")
    void testListOutstandingByReaderNumber() {
        List<LendingSQLDataModel> dataModels = List.of(sampleDataModel);
        when(lendingRepo.listOutstandingByReaderNumber("reader1")).thenReturn(dataModels);
        when(lendingSQLMapper.toDomain(sampleDataModel)).thenReturn(sampleLending);

        List<Lending> result = repository.listOutstandingByReaderNumber("reader1");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(sampleLending, result.get(0));
        verify(lendingRepo).listOutstandingByReaderNumber("reader1");
    }

    @Test
    @DisplayName("Should get average duration")
    void testGetAverageDuration() {
        when(lendingRepo.getAverageDuration()).thenReturn(7.5);
        Double avg = repository.getAverageDuration();
        assertEquals(7.5, avg);
        verify(lendingRepo).getAverageDuration();
    }

    @Test
    @DisplayName("Should get average lending duration by isbn")
    void testGetAvgLendingDurationByIsbn() {
        when(lendingRepo.getAvgLendingDurationByIsbn("isbn1")).thenReturn(8.0);
        Double avg = repository.getAvgLendingDurationByIsbn("isbn1");
        assertEquals(8.0, avg);
        verify(lendingRepo).getAvgLendingDurationByIsbn("isbn1");
    }

    @Test
    @DisplayName("Should get overdue lendings (custom query)")
    void testGetOverdue() {
        Page page = new Page(1, 10);

        // Mock CriteriaBuilder, CriteriaQuery, Root, TypedQuery
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        CriteriaQuery<LendingSQLDataModel> cq = mock(CriteriaQuery.class);
        Root<LendingSQLDataModel> root = mock(Root.class);
        TypedQuery<LendingSQLDataModel> query = mock(TypedQuery.class);

        when(em.getCriteriaBuilder()).thenReturn(cb);
        when(cb.createQuery(LendingSQLDataModel.class)).thenReturn(cq);
        when(cq.from(LendingSQLDataModel.class)).thenReturn(root);
        when(em.createQuery(cq)).thenReturn(query);
        when(query.setFirstResult(anyInt())).thenReturn(query);
        when(query.setMaxResults(anyInt())).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of(sampleDataModel));
        when(lendingSQLMapper.toDomain(sampleDataModel)).thenReturn(sampleLending);

        List<Lending> result = repository.getOverdue(page);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(sampleLending, result.get(0));
    }

    @Test
    @DisplayName("Should save lending")
    void testSave() {
        when(lendingSQLMapper.toDataModel(sampleLending)).thenReturn(sampleDataModel);
        when(lendingRepo.save(sampleDataModel)).thenReturn(sampleDataModel);
        when(lendingSQLMapper.toDomain(sampleDataModel)).thenReturn(sampleLending);

        Lending result = repository.save(sampleLending);

        assertNotNull(result);
        assertEquals(sampleLending, result);
        verify(lendingRepo).save(sampleDataModel);
    }

    @Test
    @DisplayName("Should delete lending")
    void testDelete() {
        when(lendingSQLMapper.toDataModel(sampleLending)).thenReturn(sampleDataModel);
        when(sampleDataModel.getPk()).thenReturn("PK1");
        doNothing().when(lendingRepo).deleteById("PK1");

        assertDoesNotThrow(() -> repository.delete(sampleLending));
        verify(lendingRepo).deleteById("PK1");
    }
}
