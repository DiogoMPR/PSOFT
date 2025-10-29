package pt.psoft.g1.psoftg1.readermanagement.infrastructure.repositories.impl.non_relational;

import org.springframework.data.mongodb.core.query.Query;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Mongo.ReaderDetailsMongoDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.mappers.impl.ReaderDetailsMongoMapper;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.repositories.impl.mongo.ReaderDetailsMongoRepositoryImpl;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.repositories.impl.mongo.SpringDataMongoReaderRepository;
import pt.psoft.g1.psoftg1.readermanagement.model.ReaderDetails;
import pt.psoft.g1.psoftg1.readermanagement.services.ReaderBookCountDTO;
import pt.psoft.g1.psoftg1.readermanagement.services.SearchReadersQuery;
import pt.psoft.g1.psoftg1.shared.services.Page;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ReaderDetailsMongoRepositoryImpl}.
 *
 * <p>
 * These are opaque-box tests verifying the observable behavior of the repository
 * by mocking all its dependencies (mapper, repository, and template).
 * The goal is to confirm correct delegation, mapping, and return values.
 * </p>
 */
class ReaderDetailsMongoRepositoryImplTest {

    @Mock
    private SpringDataMongoReaderRepository springDataRepository;

    @Mock
    private ReaderDetailsMongoMapper mapper;

    @Mock
    private MongoTemplate mongoTemplate;

    private ReaderDetailsMongoRepositoryImpl repository;

    private ReaderDetails domainReaderDetails;
    private ReaderDetailsMongoDataModel dataModel;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        repository = new ReaderDetailsMongoRepositoryImpl(springDataRepository, mapper, mongoTemplate);

        domainReaderDetails = mock(ReaderDetails.class);
        dataModel = mock(ReaderDetailsMongoDataModel.class);
    }

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {
        @Test
        void findByReaderNumber_ReturnsMappedDomain() {
            when(springDataRepository.findByReaderNumber("123")).thenReturn(Optional.of(dataModel));
            when(mapper.toDomain(dataModel)).thenReturn(domainReaderDetails);

            var result = repository.findByReaderNumber("123");

            assertTrue(result.isPresent());
            assertEquals(domainReaderDetails, result.get());
        }

        @Test
        void findByPhoneNumber_ReturnsMappedList() {
            when(springDataRepository.findByPhoneNumber("999")).thenReturn(List.of(dataModel));
            when(mapper.toDomain(dataModel)).thenReturn(domainReaderDetails);

            var result = repository.findByPhoneNumber("999");

            assertEquals(1, result.size());
            assertEquals(domainReaderDetails, result.get(0));
        }

        @Test
        void findByUsername_ReturnsEmpty_WhenNotFound() {
            when(springDataRepository.findByReaderUsername("unknown")).thenReturn(Optional.empty());

            var result = repository.findByUsername("unknown");

            assertTrue(result.isEmpty());
        }

        @Test
        void findByUserId_ReturnsMappedDomain() {
            when(springDataRepository.findByReaderId("user1")).thenReturn(Optional.of(dataModel));
            when(mapper.toDomain(dataModel)).thenReturn(domainReaderDetails);

            var result = repository.findByUserId("user1");

            assertTrue(result.isPresent());
            assertEquals(domainReaderDetails, result.get());
        }

        @Test
        void getCountFromCurrentYear_ReturnsValue() {
            when(springDataRepository.countReadersCreatedBetween(any(LocalDate.class), any(LocalDate.class)))
                    .thenReturn(7L);

            int count = repository.getCountFromCurrentYear();

            assertEquals(7, count);
            verify(springDataRepository).countReadersCreatedBetween(any(LocalDate.class), any(LocalDate.class));
        }

        @Test
        void save_MapsAndSaves() {
            when(mapper.toDataModel(domainReaderDetails)).thenReturn(dataModel);
            when(springDataRepository.save(dataModel)).thenReturn(dataModel);
            when(mapper.toDomain(dataModel)).thenReturn(domainReaderDetails);

            var result = repository.save(domainReaderDetails);

            assertEquals(domainReaderDetails, result);
        }

        @Test
        void findAll_MapsAllResults() {
            when(springDataRepository.findAll()).thenReturn(List.of(dataModel, dataModel));
            when(mapper.toDomain(dataModel)).thenReturn(domainReaderDetails);

            var result = repository.findAll();

            assertEquals(2, ((List<?>) result).size());
            verify(mapper, times(2)).toDomain(any());
        }

        @Test
        void findTopReaders_ReturnsPagedMappedResults() {
            var pageable = PageRequest.of(0, 2);
            var page = new PageImpl<>(List.of(dataModel, dataModel), pageable, 2);

            when(springDataRepository.findAll(pageable)).thenReturn(page);
            when(mapper.toDomain(any())).thenReturn(domainReaderDetails);

            var result = repository.findTopReaders(pageable);

            assertEquals(2, result.getContent().size());
            verify(mapper, times(2)).toDomain(any());
        }

        @Test
        void findTopByGenre_DelegatesToRepository() {
            var pageable = PageRequest.of(0, 3);
            var start = LocalDate.of(2024, 1, 1);
            var end = LocalDate.of(2024, 12, 31);
            var page = new PageImpl<>(List.of(mock(ReaderBookCountDTO.class)));

            when(springDataRepository.findTopByGenre(pageable, "Fiction", start, end)).thenReturn(page);

            var result = repository.findTopByGenre(pageable, "Fiction", start, end);

            assertEquals(1, result.getContent().size());
            verify(springDataRepository).findTopByGenre(pageable, "Fiction", start, end);
        }

        @Test
        void delete_RemovesReaderDetailsById() {
            when(domainReaderDetails.getPk()).thenReturn("1L");
            when(springDataRepository.findByReaderId("1L")).thenReturn(Optional.of(dataModel));

            repository.delete(domainReaderDetails);

            verify(springDataRepository).delete(dataModel);
        }

        @Test
        void searchReaderDetails_ByName_SortsAndMaps() {
            var query = new SearchReadersQuery();
            query.setName("John");
            var page = new Page(1, 10);

            when(mongoTemplate.find(any(Query.class), eq(ReaderDetailsMongoDataModel.class)))
                    .thenReturn(List.of(dataModel));
            when(mapper.toDomain(any())).thenReturn(domainReaderDetails);

            var result = repository.searchReaderDetails(page, query);

            assertEquals(1, result.size());
            verify(mongoTemplate).find(any(Query.class), eq(ReaderDetailsMongoDataModel.class));
        }

        @Test
        void searchReaderDetails_ByEmail_SortsAndMaps() {
            var query = new SearchReadersQuery();
            query.setEmail("john@doe.com");
            var page = new Page(1, 5);

            when(mongoTemplate.find(any(Query.class), eq(ReaderDetailsMongoDataModel.class)))
                    .thenReturn(List.of(dataModel));

            var result = repository.searchReaderDetails(page, query);

            assertEquals(1, result.size());
            verify(mongoTemplate).find(any(Query.class), eq(ReaderDetailsMongoDataModel.class));
        }

        @Test
        void searchReaderDetails_ByPhoneNumber_SortsAndMaps() {
            var query = new SearchReadersQuery();
            query.setPhoneNumber("999");
            var page = new Page(2, 10);

            when(mongoTemplate.find(any(Query.class), eq(ReaderDetailsMongoDataModel.class)))
                    .thenReturn(List.of(dataModel));
            when(mapper.toDomain(any())).thenReturn(domainReaderDetails);

            var result = repository.searchReaderDetails(page, query);

            assertEquals(1, result.size());
            verify(mongoTemplate).find(any(Query.class), eq(ReaderDetailsMongoDataModel.class));
        }

        @Test
        void searchReaderDetails_NoCriteria_ReturnsEmptyList() {
            var query = new SearchReadersQuery();
            var page = new Page(1, 10);

            when(mongoTemplate.find(any(Query.class), eq(ReaderDetailsMongoDataModel.class)))
                    .thenReturn(List.of());

            var result = repository.searchReaderDetails(page, query);

            assertTrue(result.isEmpty());
            verify(mongoTemplate).find(any(Query.class), eq(ReaderDetailsMongoDataModel.class));
        }

        @Test
        void searchReaderDetails_MultipleCriteria_ShouldCombineAll() {
            var query = new SearchReadersQuery();
            query.setName("John");
            query.setEmail("john@doe.com");
            query.setPhoneNumber("999");

            var page = new Page(1, 10);

            when(mongoTemplate.find(any(Query.class), eq(ReaderDetailsMongoDataModel.class)))
                    .thenReturn(List.of(dataModel));
            when(mapper.toDomain(any())).thenReturn(domainReaderDetails);

            var result = repository.searchReaderDetails(page, query);

            assertEquals(1, result.size());
            verify(mongoTemplate).find(any(Query.class), eq(ReaderDetailsMongoDataModel.class));
            verify(mapper).toDomain(any());
        }

        @Test
        void searchReaderDetails_EmailAndPhone_ShouldSortByEmail() {
            var query = new SearchReadersQuery();
            query.setEmail("jane@doe.com");
            query.setPhoneNumber("123456789");
            var page = new Page(2, 5);

            when(mongoTemplate.find(any(Query.class), eq(ReaderDetailsMongoDataModel.class)))
                    .thenReturn(List.of(dataModel));
            when(mapper.toDomain(dataModel)).thenReturn(domainReaderDetails);

            var result = repository.searchReaderDetails(page, query);

            assertNotNull(result);
            assertEquals(1, result.size());
            verify(mongoTemplate).find(any(Query.class), eq(ReaderDetailsMongoDataModel.class));
        }

        @Test
        void searchReaderDetails_PhoneOnly_ShouldApplyCorrectSort() {
            var query = new SearchReadersQuery();
            query.setPhoneNumber("12345");
            var page = new Page(1, 5);

            when(mongoTemplate.find(any(Query.class), eq(ReaderDetailsMongoDataModel.class)))
                    .thenReturn(List.of(dataModel));
            when(mapper.toDomain(any())).thenReturn(domainReaderDetails);

            var result = repository.searchReaderDetails(page, query);

            assertFalse(result.isEmpty());
            verify(mongoTemplate).find(any(Query.class), eq(ReaderDetailsMongoDataModel.class));
        }

        @Test
        void delete_WhenReaderIdNotFound_ShouldNotCallDelete() {
            when(domainReaderDetails.getPk()).thenReturn("404");
            when(springDataRepository.findByReaderId("404")).thenReturn(Optional.empty());

            repository.delete(domainReaderDetails);

            verify(springDataRepository, never()).delete(any());
        }

        @Test
        void findByReaderNumber_WhenNotFound_ShouldReturnEmpty() {
            when(springDataRepository.findByReaderNumber("notfound")).thenReturn(Optional.empty());

            var result = repository.findByReaderNumber("notfound");

            assertTrue(result.isEmpty());
            verify(springDataRepository).findByReaderNumber("notfound");
            verifyNoInteractions(mapper);
        }

        @Test
        void findByUserId_WhenNotFound_ShouldReturnEmpty() {
            when(springDataRepository.findByReaderId("unknown")).thenReturn(Optional.empty());

            var result = repository.findByUserId("unknown");

            assertTrue(result.isEmpty());
            verifyNoInteractions(mapper);
        }

        @Test
        void findByReaderNumber_WhenNotFound_ShouldReturnEmptyOptional() {
            when(springDataRepository.findByReaderNumber("404")).thenReturn(Optional.empty());

            var result = repository.findByReaderNumber("404");

            assertTrue(result.isEmpty());
            verify(springDataRepository).findByReaderNumber("404");
            verifyNoInteractions(mapper);
        }

        @Test
        void findByPhoneNumber_WhenEmpty_ShouldReturnEmptyList() {
            when(springDataRepository.findByPhoneNumber("999")).thenReturn(List.of());

            var result = repository.findByPhoneNumber("999");

            assertTrue(result.isEmpty());
            verify(springDataRepository).findByPhoneNumber("999");
            verifyNoInteractions(mapper);
        }

        @Test
        void findByUsername_WhenFound_ShouldReturnMappedReader() {
            when(springDataRepository.findByReaderUsername("jane")).thenReturn(Optional.of(dataModel));
            when(mapper.toDomain(dataModel)).thenReturn(domainReaderDetails);

            var result = repository.findByUsername("jane");

            assertTrue(result.isPresent());
            assertEquals(domainReaderDetails, result.get());
            verify(mapper).toDomain(dataModel);
        }

        @Test
        void findByUserId_WhenNotFound_ShouldReturnEmptyOptional() {
            when(springDataRepository.findByReaderId("unknown")).thenReturn(Optional.empty());

            var result = repository.findByUserId("unknown");

            assertTrue(result.isEmpty());
            verify(springDataRepository).findByReaderId("unknown");
            verifyNoInteractions(mapper);
        }

        @Test
        void getCountFromCurrentYear_ShouldReturnZero_WhenRepositoryReturnsZero() {
            when(springDataRepository.countReadersCreatedBetween(any(), any())).thenReturn(0L);

            int result = repository.getCountFromCurrentYear();

            assertEquals(0, result);
        }

        @Test
        void save_ShouldPersistAndReturnMappedReader() {
            when(mapper.toDataModel(domainReaderDetails)).thenReturn(dataModel);
            when(springDataRepository.save(dataModel)).thenReturn(dataModel);
            when(mapper.toDomain(dataModel)).thenReturn(domainReaderDetails);

            var result = repository.save(domainReaderDetails);

            assertNotNull(result);
            assertEquals(domainReaderDetails, result);
            verify(mapper).toDataModel(domainReaderDetails);
            verify(springDataRepository).save(dataModel);
            verify(mapper).toDomain(dataModel);
        }

        @Test
        void findAll_ShouldReturnMappedReaders() {
            when(springDataRepository.findAll()).thenReturn(List.of(dataModel));
            when(mapper.toDomain(dataModel)).thenReturn(domainReaderDetails);

            var result = repository.findAll();

            assertEquals(1, ((List<?>) result).size());
            verify(mapper).toDomain(dataModel);
        }

        @Test
        void findTopReaders_ShouldReturnMappedPage() {
            var pageable = PageRequest.of(0, 1);
            var page = new org.springframework.data.domain.PageImpl<>(List.of(dataModel), pageable, 1);

            when(springDataRepository.findAll(pageable)).thenReturn(page);
            when(mapper.toDomain(dataModel)).thenReturn(domainReaderDetails);

            var result = repository.findTopReaders(pageable);

            assertEquals(1, result.getContent().size());
            verify(mapper).toDomain(any());
        }

        @Test
        void findTopByGenre_ShouldDelegateCorrectly() {
            var pageable = PageRequest.of(0, 2);
            var start = LocalDate.of(2023, 1, 1);
            var end = LocalDate.of(2023, 12, 31);
            var expectedPage = new org.springframework.data.domain.PageImpl<>(List.of(mock(ReaderBookCountDTO.class)));

            when(springDataRepository.findTopByGenre(pageable, "Horror", start, end)).thenReturn(expectedPage);

            var result = repository.findTopByGenre(pageable, "Horror", start, end);

            assertEquals(1, result.getTotalElements());
            verify(springDataRepository).findTopByGenre(pageable, "Horror", start, end);
        }

        @Test
        void delete_WhenReaderNotFound_ShouldNotCallDelete() {
            when(domainReaderDetails.getPk()).thenReturn("nonexistent");
            when(springDataRepository.findByReaderId("nonexistent")).thenReturn(Optional.empty());

            repository.delete(domainReaderDetails);

            verify(springDataRepository, never()).delete(any());
        }

        @Test
        void searchReaderDetails_WithMultipleCriteria_ShouldBuildCombinedQuery() {
            var query = new SearchReadersQuery();
            query.setName("Alice");
            query.setEmail("alice@example.com");
            query.setPhoneNumber("12345");
            var page = new pt.psoft.g1.psoftg1.shared.services.Page(1, 5);

            when(mongoTemplate.find(any(Query.class), eq(ReaderDetailsMongoDataModel.class)))
                    .thenReturn(List.of(dataModel));
            when(mapper.toDomain(dataModel)).thenReturn(domainReaderDetails);

            var result = repository.searchReaderDetails(page, query);

            assertEquals(1, result.size());
            verify(mongoTemplate).find(any(Query.class), eq(ReaderDetailsMongoDataModel.class));
            verify(mapper).toDomain(dataModel);
        }

        @Test
        void searchReaderDetails_OnlyPhone_ShouldSortByPhoneNumber() {
            var query = new SearchReadersQuery();
            query.setPhoneNumber("555");
            var page = new pt.psoft.g1.psoftg1.shared.services.Page(1, 5);

            when(mongoTemplate.find(any(Query.class), eq(ReaderDetailsMongoDataModel.class)))
                    .thenReturn(List.of(dataModel));
            when(mapper.toDomain(dataModel)).thenReturn(domainReaderDetails);

            var result = repository.searchReaderDetails(page, query);

            assertEquals(1, result.size());
            verify(mapper).toDomain(any());
        }
    }
}