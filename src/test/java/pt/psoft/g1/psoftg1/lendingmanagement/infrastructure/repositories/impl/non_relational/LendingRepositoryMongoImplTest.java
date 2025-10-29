package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.repositories.impl.non_relational;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.dao.DataAccessException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.LendingMongoDataModel;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.mappers.impl.LendingMongoMapper;
import pt.psoft.g1.psoftg1.lendingmanagement.model.Lending;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class LendingRepositoryMongoImplTest {

    @Mock
    private SpringDataLendingMongoRepository lendingRepo;

    @Mock
    private LendingMongoMapper lendingMongoMapper;

    @Mock
    private MongoTemplate mongoTemplate;

    @InjectMocks
    private LendingRepositoryMongoImpl lendingRepositoryMongoImpl;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }


    @Nested
    class OpaqueBoxTests {

        @Test
        void testFindByLendingNumber_Found() {
            LendingMongoDataModel dataModel = mock(LendingMongoDataModel.class);
            Lending lending = mock(Lending.class);
            when(lendingRepo.findByLendingNumber("L2025"))
                    .thenReturn(Optional.of(dataModel));
            when(lendingMongoMapper.toDomainModel(dataModel)).thenReturn(lending);

            Optional<Lending> result = lendingRepositoryMongoImpl.findByLendingNumber("L2025");

            assertTrue(result.isPresent());
            assertEquals(lending, result.get());
            verify(lendingRepo).findByLendingNumber("L2025");
            verify(lendingMongoMapper).toDomainModel(dataModel);
        }

        @Test
        void testFindByLendingNumber_NotFound() {
            when(lendingRepo.findByLendingNumber("MISSING")).thenReturn(Optional.empty());

            Optional<Lending> result = lendingRepositoryMongoImpl.findByLendingNumber("MISSING");

            assertTrue(result.isEmpty());
            verify(lendingRepo).findByLendingNumber("MISSING");
            verifyNoInteractions(lendingMongoMapper);
        }

        @Test
        void testListByReaderNumberAndIsbn_ReturnsMappedList() {
            LendingMongoDataModel dataModel = mock(LendingMongoDataModel.class);
            Lending mapped = mock(Lending.class);
            when(lendingRepo.listByReaderNumberAndIsbn("R1", "ISBN1"))
                    .thenReturn(List.of(dataModel));
            when(lendingMongoMapper.toDomainModel(dataModel)).thenReturn(mapped);

            List<Lending> result = lendingRepositoryMongoImpl.listByReaderNumberAndIsbn("R1", "ISBN1");

            assertEquals(1, result.size());
            assertEquals(mapped, result.get(0));
        }

        @Test
        void testListOutstandingByReaderNumber_ReturnsMappedList() {
            LendingMongoDataModel dataModel = mock(LendingMongoDataModel.class);
            Lending mapped = mock(Lending.class);
            when(lendingRepo.listOutstandingByReaderNumber("R9"))
                    .thenReturn(List.of(dataModel));
            when(lendingMongoMapper.toDomainModel(dataModel)).thenReturn(mapped);

            List<Lending> result = lendingRepositoryMongoImpl.listOutstandingByReaderNumber("R9");

            assertEquals(1, result.size());
            assertEquals(mapped, result.get(0));
        }

        @Test
        void testGetCountFromCurrentYear_ReturnsValue() {
            LendingRepositoryMongoImpl.CountResult cr = new LendingRepositoryMongoImpl.CountResult();
            cr.setTotal(8);
            AggregationResults<LendingRepositoryMongoImpl.CountResult> results = mock(AggregationResults.class);
            when(results.getUniqueMappedResult()).thenReturn(cr);
            when(mongoTemplate.aggregate(any(Aggregation.class), eq("lending"),
                    eq(LendingRepositoryMongoImpl.CountResult.class))).thenReturn(results);

            int total = lendingRepositoryMongoImpl.getCountFromCurrentYear();

            assertEquals(8, total);
        }

        @Test
        void testGetCountFromCurrentYear_NoResults_ReturnsZero() {
            AggregationResults<LendingRepositoryMongoImpl.CountResult> results = mock(AggregationResults.class);
            when(results.getUniqueMappedResult()).thenReturn(null);
            when(mongoTemplate.aggregate(any(Aggregation.class), eq("lending"),
                    eq(LendingRepositoryMongoImpl.CountResult.class))).thenReturn(results);

            int total = lendingRepositoryMongoImpl.getCountFromCurrentYear();

            assertEquals(0, total);
        }

        @Test
        void testGetAverageDuration_ReturnsValue() {
            LendingRepositoryMongoImpl.AverageResult ar = new LendingRepositoryMongoImpl.AverageResult();
            ar.setAvgDuration(5.5);
            AggregationResults<LendingRepositoryMongoImpl.AverageResult> results = mock(AggregationResults.class);
            when(results.getUniqueMappedResult()).thenReturn(ar);
            when(mongoTemplate.aggregate(any(Aggregation.class), eq("lending"),
                    eq(LendingRepositoryMongoImpl.AverageResult.class))).thenReturn(results);

            Double avg = lendingRepositoryMongoImpl.getAverageDuration();

            assertEquals(5.5, avg);
        }

        @Test
        void testGetAverageDuration_NoResults_ReturnsNull() {
            AggregationResults<LendingRepositoryMongoImpl.AverageResult> results = mock(AggregationResults.class);
            when(results.getUniqueMappedResult()).thenReturn(null);
            when(mongoTemplate.aggregate(any(Aggregation.class), eq("lending"),
                    eq(LendingRepositoryMongoImpl.AverageResult.class))).thenReturn(results);

            Double avg = lendingRepositoryMongoImpl.getAverageDuration();

            assertNull(avg);
        }

        @Test
        void testGetAvgLendingDurationByIsbn_ReturnsValue() {
            LendingRepositoryMongoImpl.AverageResult ar = new LendingRepositoryMongoImpl.AverageResult();
            ar.setAvgDuration(9.8);
            AggregationResults<LendingRepositoryMongoImpl.AverageResult> results = mock(AggregationResults.class);
            when(results.getUniqueMappedResult()).thenReturn(ar);
            when(mongoTemplate.aggregate(any(Aggregation.class), eq("lending"),
                    eq(LendingRepositoryMongoImpl.AverageResult.class))).thenReturn(results);

            Double avg = lendingRepositoryMongoImpl.getAvgLendingDurationByIsbn("ISBN123");

            assertEquals(9.8, avg);
        }

        @Test
        void testGetAvgLendingDurationByIsbn_NoResults_ReturnsNull() {
            AggregationResults<LendingRepositoryMongoImpl.AverageResult> results = mock(AggregationResults.class);
            when(results.getUniqueMappedResult()).thenReturn(null);
            when(mongoTemplate.aggregate(any(Aggregation.class), eq("lending"),
                    eq(LendingRepositoryMongoImpl.AverageResult.class))).thenReturn(results);

            Double avg = lendingRepositoryMongoImpl.getAvgLendingDurationByIsbn("ISBN123");

            assertNull(avg);
        }
    }
}
