package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.repositories.impl.relational_redis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.LendingRedisDataModel;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.LendingSQLDataModel;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.LendingNumberRedisDataModel;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.mappers.impl.LendingRedisMapper;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.mappers.impl.LendingSQLMapper;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.repositories.impl.relational.SpringDataLendingRepository;
import pt.psoft.g1.psoftg1.lendingmanagement.model.Lending;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class LendingRepositoryRedisImplTest {

    @Mock private SpringDataLendingRepository sqlRepo;
    @Mock private RedisLendingSpringRepo redisRepo;
    @Mock private LendingSQLMapper sqlMapper;
    @Mock private LendingRedisMapper redisMapper;

    @InjectMocks
    private LendingRepositoryRedisImpl repository;

    private Lending lending;
    private LendingSQLDataModel sqlModel;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        lending = mock(Lending.class);
        sqlModel = mock(LendingSQLDataModel.class);
    }

    // -------------------------------------------
    // findByLendingNumber() - cache hit
    // -------------------------------------------
    @Test
    void findByLendingNumber_shouldReturnFromCache_whenCacheHit() {
        // given
        LendingRedisDataModel redisModel = new LendingRedisDataModel();
        redisModel.setPk("pk1");

        // Criar e associar o número de lending que será procurado
        LendingNumberRedisDataModel lendingNumber = mock(LendingNumberRedisDataModel.class);
        when(lendingNumber.toString()).thenReturn("L1");
        redisModel.setLendingNumber(lendingNumber);

        // Configurar mocks para simular cache hit
        when(redisRepo.findAll()).thenReturn(List.of(redisModel));
        when(sqlRepo.findById("pk1")).thenReturn(Optional.of(sqlModel));
        when(sqlMapper.toDomain(sqlModel)).thenReturn(lending);

        // when
        Optional<Lending> result = repository.findByLendingNumber("L1");

        // then
        assertTrue(result.isPresent(), "Esperava encontrar o lending na cache ou SQL");
        assertEquals(lending, result.get());
        verify(sqlRepo, times(1)).findById("pk1");
        verify(redisRepo, times(1)).findAll();
    }

    // -------------------------------------------
    // findByLendingNumber() - cache miss, fallback SQL
    // -------------------------------------------
    @Test
    void findByLendingNumber_shouldFallbackToSQL_whenCacheMiss() {
        when(redisRepo.findAll()).thenReturn(Collections.emptyList());
        when(sqlRepo.findByLendingNumber("L2")).thenReturn(Optional.of(sqlModel));
        when(sqlMapper.toDomain(sqlModel)).thenReturn(lending);

        // montar Redis data model para ser retornado pelo redisMapper.toDataModel(...)
        LendingRedisDataModel redisData = new LendingRedisDataModel();
        redisData.setPk("pk2");
        LendingNumberRedisDataModel lendingNumberObj2 = mock(LendingNumberRedisDataModel.class);
        when(lendingNumberObj2.toString()).thenReturn("L2");
        redisData.setLendingNumber(lendingNumberObj2);

        when(redisMapper.toDataModel(lending)).thenReturn(redisData);

        Optional<Lending> result = repository.findByLendingNumber("L2");

        assertTrue(result.isPresent());
        verify(sqlRepo, times(1)).findByLendingNumber("L2");
        verify(redisRepo, times(1)).save(redisData);
    }

    // -------------------------------------------
    // findByLendingNumber() - not found
    // -------------------------------------------
    @Test
    void findByLendingNumber_shouldReturnEmpty_whenNotFoundAnywhere() {
        when(redisRepo.findAll()).thenReturn(Collections.emptyList());
        when(sqlRepo.findByLendingNumber("L3")).thenReturn(Optional.empty());

        Optional<Lending> result = repository.findByLendingNumber("L3");

        assertTrue(result.isEmpty());
        verify(sqlRepo, times(1)).findByLendingNumber("L3");
    }

    // -------------------------------------------
    // save()
    // -------------------------------------------
    @Test
    void save_shouldPersistToSQLAndUpdateCache() {
        LendingSQLDataModel sqlData = mock(LendingSQLDataModel.class);
        LendingSQLDataModel savedSQL = mock(LendingSQLDataModel.class);

        when(sqlMapper.toDataModel(lending)).thenReturn(sqlData);
        when(sqlRepo.save(sqlData)).thenReturn(savedSQL);
        when(sqlMapper.toDomain(savedSQL)).thenReturn(lending);

        LendingRedisDataModel redisData = new LendingRedisDataModel();
        redisData.setPk("pkX");
        LendingNumberRedisDataModel ln = mock(LendingNumberRedisDataModel.class);
        when(ln.toString()).thenReturn("Lx");
        redisData.setLendingNumber(ln);

        when(redisMapper.toDataModel(lending)).thenReturn(redisData);

        Lending result = repository.save(lending);

        assertEquals(lending, result);
        verify(sqlRepo, times(1)).save(sqlData);
        verify(redisRepo, times(1)).save(redisData);
    }

    @Test
    void save_shouldSkipCacheUpdate_whenRedisDataNull() {
        when(sqlMapper.toDataModel(lending)).thenReturn(sqlModel);
        when(sqlRepo.save(sqlModel)).thenReturn(sqlModel);
        when(sqlMapper.toDomain(sqlModel)).thenReturn(lending);

        when(redisMapper.toDataModel(lending)).thenReturn(null);

        repository.save(lending);

        verify(redisRepo, never()).save(any());
    }

    // -------------------------------------------
    // delete()
    // -------------------------------------------
    @Test
    void delete_shouldRemoveFromSQLAndHandleMissingPkGracefully() {
        when(sqlMapper.toDataModel(lending)).thenReturn(sqlModel);

        repository.delete(lending);

        verify(sqlRepo, times(1)).delete(sqlModel);
        verify(redisRepo, never()).deleteById(any());
    }

    // -------------------------------------------
    // listByReaderNumberAndIsbn()
    // -------------------------------------------
    @Test
    void listByReaderNumberAndIsbn_shouldMapAllResults() {
        LendingSQLDataModel sql1 = mock(LendingSQLDataModel.class);
        LendingSQLDataModel sql2 = mock(LendingSQLDataModel.class);
        when(sqlRepo.listByReaderNumberAndIsbn("R1", "ISBN1"))
                .thenReturn(List.of(sql1, sql2));
        when(sqlMapper.toDomain(sql1)).thenReturn(mock(Lending.class));
        when(sqlMapper.toDomain(sql2)).thenReturn(mock(Lending.class));

        var list = repository.listByReaderNumberAndIsbn("R1", "ISBN1");

        assertEquals(2, list.size());
        verify(sqlRepo).listByReaderNumberAndIsbn("R1", "ISBN1");
    }

    // -------------------------------------------
    // getOverdue()
    // -------------------------------------------
    @Test
    void getOverdue_shouldReturnOnlyExpiredUnreturnedLendings() {
        LendingSQLDataModel expired = mock(LendingSQLDataModel.class);
        LendingSQLDataModel active = mock(LendingSQLDataModel.class);

        when(expired.getReturnedDate()).thenReturn(null);
        when(expired.getLimitDate()).thenReturn(LocalDate.now().minusDays(2));

        when(active.getReturnedDate()).thenReturn(null);
        when(active.getLimitDate()).thenReturn(LocalDate.now().plusDays(3));

        when(sqlRepo.findAll()).thenReturn(List.of(expired, active));

        Lending lendingExpired = mock(Lending.class);
        when(sqlMapper.toDomain(expired)).thenReturn(lendingExpired);
        when(sqlMapper.toDomain(active)).thenReturn(mock(Lending.class));

        var result = repository.getOverdue(null);

        assertEquals(1, result.size());
        assertTrue(result.contains(lendingExpired));
    }

    // -------------------------------------------
    // simple delegations
    // -------------------------------------------
    @Test
    void getCountFromCurrentYear_shouldDelegateToSQLRepo() {
        when(sqlRepo.getCountFromCurrentYear()).thenReturn(5);
        assertEquals(5, repository.getCountFromCurrentYear());
        verify(sqlRepo).getCountFromCurrentYear();
    }

    @Test
    void getAverageDuration_shouldDelegateToSQLRepo() {
        when(sqlRepo.getAverageDuration()).thenReturn(10.5);
        assertEquals(10.5, repository.getAverageDuration());
        verify(sqlRepo).getAverageDuration();
    }

    @Test
    void getAvgLendingDurationByIsbn_shouldDelegateToSQLRepo() {
        when(sqlRepo.getAvgLendingDurationByIsbn("123")).thenReturn(3.5);
        assertEquals(3.5, repository.getAvgLendingDurationByIsbn("123"));
        verify(sqlRepo).getAvgLendingDurationByIsbn("123");
    }
}
