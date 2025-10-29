package pt.psoft.g1.psoftg1.shared.infrastructure.repositories.impl.non_relational;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.mongo.ForbiddenNameDataModel;
import pt.psoft.g1.psoftg1.shared.infrastructure.mappers.impl.ForbiddenNameEntityMongoMapper;
import pt.psoft.g1.psoftg1.shared.model.ForbiddenName;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ForbiddenNameMongoRepositoryImplTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void findAll_ShouldReturnMappedDomainObjects() {
            // Arrange
            ForbiddenNameDataModel dataModel = new ForbiddenNameDataModel("BadWord");
            ForbiddenName domainModel = new ForbiddenName("BadWord");

            SpringDataMongoForbiddenNameRepository mockRepo = mock(SpringDataMongoForbiddenNameRepository.class);
            ForbiddenNameEntityMongoMapper mockMapper = mock(ForbiddenNameEntityMongoMapper.class);
            when(mockRepo.findAll()).thenReturn(List.of(dataModel));
            when(mockMapper.toModel(dataModel)).thenReturn(domainModel);

            ForbiddenNameMongoRepositoryImpl repository = new ForbiddenNameMongoRepositoryImpl(mockRepo, mockMapper);

            // Act
            Iterable<ForbiddenName> result = repository.findAll();

            // Assert
            assertTrue(result.iterator().hasNext(), "Result should contain at least one element.");
            assertEquals(domainModel, result.iterator().next(), "Returned object should match mapped model.");
            verify(mockRepo, times(1)).findAll();
            verify(mockMapper, times(1)).toModel(dataModel);
        }

        @Test
        void findByForbiddenNameIsContained_ShouldReturnMatchingNames() {
            // Arrange
            ForbiddenNameDataModel f1 = new ForbiddenNameDataModel("TestName");
            ForbiddenNameDataModel f2 = new ForbiddenNameDataModel("OtherName");
            ForbiddenName domain = new ForbiddenName("TestName");

            SpringDataMongoForbiddenNameRepository mockRepo = mock(SpringDataMongoForbiddenNameRepository.class);
            ForbiddenNameEntityMongoMapper mockMapper = mock(ForbiddenNameEntityMongoMapper.class);
            when(mockRepo.findAll()).thenReturn(List.of(f1, f2));
            when(mockMapper.toModel(f1)).thenReturn(domain);

            ForbiddenNameMongoRepositoryImpl repository = new ForbiddenNameMongoRepositoryImpl(mockRepo, mockMapper);

            // Act
            List<ForbiddenName> result = repository.findByForbiddenNameIsContained("Test");

            // Assert
            assertEquals(1, result.size(), "Should return only matching names.");
            verify(mockRepo, times(1)).findAll();
        }

        @Test
        void save_ShouldConvertAndReturnMappedModel() {
            // Arrange
            ForbiddenName domainToSave = new ForbiddenName("Word");
            ForbiddenNameDataModel dataModel = new ForbiddenNameDataModel("Word");
            ForbiddenNameDataModel savedDataModel = new ForbiddenNameDataModel("Word");
            ForbiddenName savedDomain = new ForbiddenName("Word");

            SpringDataMongoForbiddenNameRepository mockRepo = mock(SpringDataMongoForbiddenNameRepository.class);
            ForbiddenNameEntityMongoMapper mockMapper = mock(ForbiddenNameEntityMongoMapper.class);

            when(mockMapper.toEntity(domainToSave)).thenReturn(dataModel);
            when(mockRepo.save(dataModel)).thenReturn(savedDataModel);
            when(mockMapper.toModel(savedDataModel)).thenReturn(savedDomain);

            ForbiddenNameMongoRepositoryImpl repository = new ForbiddenNameMongoRepositoryImpl(mockRepo, mockMapper);

            // Act
            ForbiddenName result = repository.save(domainToSave);

            // Assert
            assertEquals(savedDomain, result, "Saved domain object should match mapped result.");
            verify(mockRepo, times(1)).save(dataModel);
            verify(mockMapper, times(1)).toEntity(domainToSave);
            verify(mockMapper, times(1)).toModel(savedDataModel);
        }

        @Test
        void findByForbiddenName_ShouldReturnMatchingOptional() {
            // Arrange
            ForbiddenNameDataModel f1 = new ForbiddenNameDataModel("Test");
            ForbiddenName mapped = new ForbiddenName("Test");

            SpringDataMongoForbiddenNameRepository mockRepo = mock(SpringDataMongoForbiddenNameRepository.class);
            ForbiddenNameEntityMongoMapper mockMapper = mock(ForbiddenNameEntityMongoMapper.class);
            when(mockRepo.findAll()).thenReturn(List.of(f1));
            when(mockMapper.toModel(f1)).thenReturn(mapped);

            ForbiddenNameMongoRepositoryImpl repository = new ForbiddenNameMongoRepositoryImpl(mockRepo, mockMapper);

            // Act
            Optional<ForbiddenName> result = repository.findByForbiddenName("test");

            // Assert
            assertTrue(result.isPresent(), "Should find case-insensitive match.");
            assertEquals(mapped, result.get());
            verify(mockRepo, times(1)).findAll();
        }

        @Test
        void deleteForbiddenName_ShouldReturnOneWhenFoundAndDeleted() {
            // Arrange
            ForbiddenNameDataModel f1 = new ForbiddenNameDataModel("Word");

            SpringDataMongoForbiddenNameRepository mockRepo = mock(SpringDataMongoForbiddenNameRepository.class);
            ForbiddenNameEntityMongoMapper mockMapper = mock(ForbiddenNameEntityMongoMapper.class);
            when(mockRepo.findAll()).thenReturn(List.of(f1));

            ForbiddenNameMongoRepositoryImpl repository = new ForbiddenNameMongoRepositoryImpl(mockRepo, mockMapper);

            // Act
            int result = repository.deleteForbiddenName("word");

            // Assert
            assertEquals(1, result, "Should return 1 when a record is deleted.");
            verify(mockRepo, times(1)).delete(f1);
        }

        @Test
        void deleteForbiddenName_ShouldReturnZeroWhenNoMatchFound() {
            // Arrange
            ForbiddenNameDataModel f1 = new ForbiddenNameDataModel("AnotherWord");
            SpringDataMongoForbiddenNameRepository mockRepo = mock(SpringDataMongoForbiddenNameRepository.class);
            ForbiddenNameEntityMongoMapper mockMapper = mock(ForbiddenNameEntityMongoMapper.class);
            when(mockRepo.findAll()).thenReturn(List.of(f1));

            ForbiddenNameMongoRepositoryImpl repository = new ForbiddenNameMongoRepositoryImpl(mockRepo, mockMapper);

            // Act
            int result = repository.deleteForbiddenName("WordNotFound");

            // Assert
            assertEquals(0, result, "Should return 0 when no record matches.");
            verify(mockRepo, never()).delete(any());
        }
    }
}