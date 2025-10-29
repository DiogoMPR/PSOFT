package pt.psoft.g1.psoftg1.genremanagement.infrastructure.repositories.impl.non_relational;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import pt.psoft.g1.psoftg1.bookmanagement.services.GenreBookCountDTO;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreMongoDataModel;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.mappers.impl.GenreMongoMapper;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;
import pt.psoft.g1.psoftg1.genremanagement.services.GenreLendingsDTO;
import pt.psoft.g1.psoftg1.genremanagement.services.GenreLendingsPerMonthDTO;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link GenreRepositoryMongoImpl}.
 *
 * <p>These opaque-box tests verify the external behavior of the repository
 * without inspecting its internal implementation logic.</p>
 */
class GenreRepositoryMongoImplTest {

    private SpringDataGenreMongoRepository springDataRepository;
    private GenreMongoMapper mapper;
    private MongoTemplate mongoTemplate;
    private GenreRepositoryMongoImpl repository;

    @BeforeEach
    void setUp() {
        springDataRepository = mock(SpringDataGenreMongoRepository.class);
        mapper = mock(GenreMongoMapper.class);
        mongoTemplate = mock(MongoTemplate.class);
        repository = new GenreRepositoryMongoImpl(springDataRepository, mapper, mongoTemplate);
    }

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void save_ShouldPersistAndReturnMappedGenre() {
            Genre domainGenre = new Genre("Fantasy");
            GenreMongoDataModel dataModel = new GenreMongoDataModel("Fantasy");
            GenreMongoDataModel savedDataModel = new GenreMongoDataModel("Fantasy");
            Genre expectedDomain = new Genre("Fantasy");

            when(mapper.toDataModel(domainGenre)).thenReturn(dataModel);
            when(springDataRepository.save(dataModel)).thenReturn(savedDataModel);
            when(mapper.toDomain(savedDataModel)).thenReturn(expectedDomain);

            Genre result = repository.save(domainGenre);

            assertNotNull(result);
            assertEquals(expectedDomain.getGenre(), result.getGenre());
            verify(springDataRepository).save(dataModel);
        }

        @Test
        void findAll_ShouldReturnAllGenresMapped() {
            GenreMongoDataModel dataModel1 = new GenreMongoDataModel("Horror");
            GenreMongoDataModel dataModel2 = new GenreMongoDataModel("Comedy");
            when(springDataRepository.findAll()).thenReturn(List.of(dataModel1, dataModel2));
            when(mapper.toDomain(dataModel1)).thenReturn(new Genre("Horror"));
            when(mapper.toDomain(dataModel2)).thenReturn(new Genre("Comedy"));

            List<Genre> genres = (List<Genre>) repository.findAll();

            assertEquals(2, genres.size());
            assertTrue(genres.stream().anyMatch(g -> g.getGenre().equals("Horror")));
            assertTrue(genres.stream().anyMatch(g -> g.getGenre().equals("Comedy")));
        }

        @Test
        void findByString_ShouldReturnOptionalGenre() {
            String genreName = "Sci-Fi";
            GenreMongoDataModel dataModel = new GenreMongoDataModel(genreName);
            Genre domain = new Genre(genreName);

            when(springDataRepository.findByString(genreName)).thenReturn(Optional.of(dataModel));
            when(mapper.toDomain(dataModel)).thenReturn(domain);

            Optional<Genre> result = repository.findByString(genreName);

            assertTrue(result.isPresent());
            assertEquals("Sci-Fi", result.get().getGenre());
        }

        @Test
        void findByString_ShouldReturnEmptyWhenNotFound() {
            when(springDataRepository.findByString("Unknown")).thenReturn(Optional.empty());

            Optional<Genre> result = repository.findByString("Unknown");

            assertTrue(result.isEmpty());
        }

        @Test
        void delete_ShouldDelegateToSpringRepository() {
            Genre genre = new Genre("Fantasy");
            GenreMongoDataModel dataModel = new GenreMongoDataModel("Fantasy");

            when(mapper.toDataModel(genre)).thenReturn(dataModel);

            repository.delete(genre);

            verify(springDataRepository).delete(dataModel);
        }

        @Test
        void findTop5GenreByBookCount_ShouldReturnPagedResults() {
            Pageable pageable = mock(Pageable.class);
            GenreBookCountDTO dto = new GenreBookCountDTO("Fantasy", 10L);
            when(springDataRepository.findTop5GenreByBookCount(pageable)).thenReturn(List.of(dto));

            Page<GenreBookCountDTO> result = repository.findTop5GenreByBookCount(pageable);

            assertNotNull(result);
            assertEquals(1, result.getContent().size());
            assertEquals("Fantasy", result.getContent().get(0).getGenre());
            verify(springDataRepository).findTop5GenreByBookCount(pageable);
        }

        @Test
        void getAverageLendingsInMonth_ShouldReturnAggregatedResults() {
            var month = java.time.LocalDate.of(2025, 1, 1);
            var page = new pt.psoft.g1.psoftg1.shared.services.Page(1, 10);
            var expected = List.of(new GenreLendingsDTO("Fantasy", 5.0));

            var aggregationResults = mock(org.springframework.data.mongodb.core.aggregation.AggregationResults.class);
            when(aggregationResults.getMappedResults()).thenReturn(expected);
            when(mongoTemplate.aggregate(any(Aggregation.class), eq("lending"), eq(pt.psoft.g1.psoftg1.genremanagement.services.GenreLendingsDTO.class)))
                    .thenReturn(aggregationResults);

            var result = repository.getAverageLendingsInMonth(month, page);

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals("Fantasy", result.get(0).getGenre());
        }

        @Test
        void getLendingsPerMonthLastYearByGenre_ShouldReturnResults() {
            // Arrange
            var values = List.of(new GenreLendingsDTO("Fantasy", 5.0));
            var expected = List.of(new GenreLendingsPerMonthDTO(2024, 10, values));

            var aggregationResults = mock(org.springframework.data.mongodb.core.aggregation.AggregationResults.class);
            when(aggregationResults.getMappedResults()).thenReturn(expected);

            when(mongoTemplate.aggregate(
                    any(Aggregation.class),
                    eq("lending"),
                    eq(pt.psoft.g1.psoftg1.genremanagement.services.GenreLendingsPerMonthDTO.class)
            )).thenReturn(aggregationResults);

            // Act
            var result = repository.getLendingsPerMonthLastYearByGenre();

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(2024, result.get(0).getYear());
            assertEquals(10, result.get(0).getMonth());
            assertEquals("Fantasy", result.get(0).getValues().get(0).getGenre());
        }
        @Test
        void getLendingsAverageDurationPerMonth_ShouldReturnResults() {
            // Arrange
            var startDate = java.time.LocalDate.of(2024, 1, 1);
            var endDate = java.time.LocalDate.of(2024, 12, 31);

            // Lista interna de valores (género + média)
            var values = List.of(new GenreLendingsDTO("Sci-Fi", 12.5));

            // DTO externo com ano/mês e lista de valores
            var expected = List.of(new GenreLendingsPerMonthDTO(2024, 10, values));

            var aggregationResults = mock(org.springframework.data.mongodb.core.aggregation.AggregationResults.class);
            when(aggregationResults.getMappedResults()).thenReturn(expected);

            when(mongoTemplate.aggregate(
                    any(Aggregation.class),
                    eq("lending"),
                    eq(pt.psoft.g1.psoftg1.genremanagement.services.GenreLendingsPerMonthDTO.class)
            )).thenReturn(aggregationResults);

            // Act
            var result = repository.getLendingsAverageDurationPerMonth(startDate, endDate);

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(2024, result.get(0).getYear());
            assertEquals("Sci-Fi", result.get(0).getValues().get(0).getGenre());
        }
    }
}