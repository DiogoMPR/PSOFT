package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.repositories.impl.non_relational;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.FineMongoDataModel;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.mappers.impl.FineMongoMapper;
import pt.psoft.g1.psoftg1.lendingmanagement.model.Fine;
import pt.psoft.g1.psoftg1.lendingmanagement.model.Lending;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FineRepositoryMongoImplTest {

    @Mock
    private SpringDataFineMongoRepository fineRepo;

    @Mock
    private FineMongoMapper fineMongoMapper;

    @InjectMocks
    private FineRepositoryMongoImpl fineRepositoryMongoImpl;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Nested
    class OpaqueBoxTests {

        @Test
        void testFindByLendingNumber_ReturnsMappedFine() {
            // Arrange
            FineMongoDataModel dataModel = new FineMongoDataModel(100, 5, "LEND001");
            Fine fine = mock(Fine.class);
            when(fineRepo.findByLendingId("LEND001")).thenReturn(Optional.of(dataModel));
            when(fineMongoMapper.toDomain(dataModel, null)).thenReturn(fine);

            // Act
            Optional<Fine> result = fineRepositoryMongoImpl.findByLendingNumber("LEND001");

            // Assert
            assertTrue(result.isPresent());
            assertEquals(fine, result.get());
            verify(fineRepo).findByLendingId("LEND001");
            verify(fineMongoMapper).toDomain(dataModel, null);
        }

        @Test
        void testFindByLendingNumber_NotFound_ReturnsEmpty() {
            when(fineRepo.findByLendingId("NOT_FOUND")).thenReturn(Optional.empty());

            Optional<Fine> result = fineRepositoryMongoImpl.findByLendingNumber("NOT_FOUND");

            assertTrue(result.isEmpty());
            verify(fineRepo).findByLendingId("NOT_FOUND");
            verify(fineMongoMapper, never()).toDomain(any(), any());
        }

        @Test
        void testFindAll_ReturnsMappedList() {
            // Arrange
            FineMongoDataModel dm1 = new FineMongoDataModel(50, 2, "LEND001");
            FineMongoDataModel dm2 = new FineMongoDataModel(80, 3, "LEND002");
            Fine fine1 = mock(Fine.class);
            Fine fine2 = mock(Fine.class);

            when(fineRepo.findAll()).thenReturn(List.of(dm1, dm2));
            when(fineMongoMapper.toDomain(dm1, null)).thenReturn(fine1);
            when(fineMongoMapper.toDomain(dm2, null)).thenReturn(fine2);

            // Act
            Iterable<Fine> result = fineRepositoryMongoImpl.findAll();

            // Assert
            assertNotNull(result);
            List<Fine> list = (List<Fine>) result;
            assertEquals(2, list.size());
            assertTrue(list.contains(fine1));
            assertTrue(list.contains(fine2));
        }

        @Test
        void testFindAll_SkipsNullMappings() {
            // Arrange
            FineMongoDataModel dm1 = new FineMongoDataModel(40, 1, "LEND001");
            FineMongoDataModel dm2 = new FineMongoDataModel(70, 4, "LEND002");
            Fine fine1 = mock(Fine.class);

            when(fineRepo.findAll()).thenReturn(List.of(dm1, dm2));
            when(fineMongoMapper.toDomain(dm1, null)).thenReturn(fine1);
            when(fineMongoMapper.toDomain(dm2, null)).thenReturn(null);

            // Act
            Iterable<Fine> result = fineRepositoryMongoImpl.findAll();

            // Assert
            List<Fine> list = (List<Fine>) result;
            assertEquals(1, list.size());
            assertEquals(fine1, list.get(0));
        }

        @Test
        void testSave_MapsAndSavesFine() {
            // Arrange
            Fine fine = mock(Fine.class);
            Lending lending = mock(Lending.class);
            when(fine.getLending()).thenReturn(lending);

            FineMongoDataModel dataModel = new FineMongoDataModel(10, 3, "LEND001");
            FineMongoDataModel savedModel = new FineMongoDataModel(20, 5, "LEND001");
            Fine mappedFine = mock(Fine.class);

            when(fineMongoMapper.toDataModel(fine)).thenReturn(dataModel);
            when(fineRepo.save(dataModel)).thenReturn(savedModel);
            when(fineMongoMapper.toDomain(savedModel, lending)).thenReturn(mappedFine);

            // Act
            Fine result = fineRepositoryMongoImpl.save(fine);

            // Assert
            assertEquals(mappedFine, result);
            verify(fineMongoMapper).toDataModel(fine);
            verify(fineRepo).save(dataModel);
            verify(fineMongoMapper).toDomain(savedModel, lending);
        }

        @Test
        void testDelete_RemovesFineFromRepo() {
            // Arrange
            Fine fine = mock(Fine.class);
            FineMongoDataModel dataModel = new FineMongoDataModel(30, 6, "LEND003");

            when(fineMongoMapper.toDataModel(fine)).thenReturn(dataModel);

            // Act
            fineRepositoryMongoImpl.delete(fine);

            // Assert
            verify(fineMongoMapper).toDataModel(fine);
            verify(fineRepo).delete(dataModel);
        }
    }
}