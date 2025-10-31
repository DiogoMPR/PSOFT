package pt.psoft.g1.psoftg1.genremanagement.infrastructure.repositories.impl.relational_redis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import pt.psoft.g1.psoftg1.bookmanagement.services.GenreBookCountDTO;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreRedisDataModel;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreSQLDataModel;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.mappers.impl.GenreRedisMapper;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.mappers.impl.GenreSQLMapper;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.repositories.impl.relational.SpringDataGenreRepository;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GenreRepositoryRedisImplTest {

    @Mock
    private SpringDataGenreRepository sqlRepo;

    @Mock
    private RedisGenreSpringRepo redisRepo;

    @Mock
    private GenreSQLMapper sqlMapper;

    @Mock
    private GenreRedisMapper redisMapper;

    @InjectMocks
    private GenreRepositoryRedisImpl repository;

    private Genre sampleGenre;
    private GenreSQLDataModel sqlDataModel;
    private GenreRedisDataModel redisDataModel;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        sampleGenre = new Genre("Fantasy");
        sampleGenre.setPk("PK10");
        sqlDataModel = new GenreSQLDataModel("PK10", "Fantasy");
        redisDataModel = new GenreRedisDataModel("PK10", "Fantasy");
    }

    @Nested
    class OpaqueBoxTests {

        @Test
        void testFindByString_CacheHit() {
            when(redisRepo.findAll()).thenReturn(List.of(redisDataModel));
            when(redisMapper.toDomain(redisDataModel)).thenReturn(sampleGenre);

            Optional<Genre> result = repository.findByString("Fantasy");

            assertTrue(result.isPresent());
            assertEquals("Fantasy", result.get().getGenre());
            verify(redisRepo, times(1)).findAll();
            verify(sqlRepo, never()).findByString(any());
        }

        @Test
        void testFindByString_CacheMiss_FetchesFromSQLAndCaches() {
            when(redisRepo.findAll()).thenReturn(Collections.emptyList());
            when(sqlRepo.findByString("Fantasy")).thenReturn(Optional.of(sqlDataModel));
            when(sqlMapper.toDomain(sqlDataModel)).thenReturn(sampleGenre);
            when(redisMapper.toDataModel(sampleGenre)).thenReturn(redisDataModel);
            when(redisRepo.save(redisDataModel)).thenReturn(redisDataModel);

            Optional<Genre> result = repository.findByString("Fantasy");

            assertTrue(result.isPresent());
            assertEquals("Fantasy", result.get().getGenre());
            verify(sqlRepo, times(1)).findByString("Fantasy");
            verify(redisRepo, times(1)).save(redisDataModel);
        }

        @Test
        void testFindByString_NotFoundAnywhere() {
            when(redisRepo.findAll()).thenReturn(Collections.emptyList());
            when(sqlRepo.findByString("Unknown")).thenReturn(Optional.empty());

            Optional<Genre> result = repository.findByString("Unknown");

            assertFalse(result.isPresent());
        }

        @Test
        void testSave_UpdatesBothStores() {
            when(sqlMapper.toDataModel(sampleGenre)).thenReturn(sqlDataModel);
            when(sqlRepo.save(sqlDataModel)).thenReturn(sqlDataModel);
            when(sqlMapper.toDomain(sqlDataModel)).thenReturn(sampleGenre);
            when(redisMapper.toDataModel(sampleGenre)).thenReturn(redisDataModel);
            when(redisRepo.save(redisDataModel)).thenReturn(redisDataModel);

            Genre result = repository.save(sampleGenre);

            assertNotNull(result);
            assertEquals("Fantasy", result.getGenre());
            verify(sqlRepo, times(1)).save(sqlDataModel);
            verify(redisRepo, times(1)).save(redisDataModel);
        }

        @Test
        void testSave_CacheUpdateFailure() {
            when(sqlMapper.toDataModel(sampleGenre)).thenReturn(sqlDataModel);
            when(sqlRepo.save(sqlDataModel)).thenReturn(sqlDataModel);
            when(sqlMapper.toDomain(sqlDataModel)).thenReturn(sampleGenre);
            when(redisMapper.toDataModel(sampleGenre)).thenReturn(redisDataModel);
            when(redisRepo.save(redisDataModel)).thenThrow(new RuntimeException("Cache error"));

            Genre result = repository.save(sampleGenre);

            assertNotNull(result);
            assertEquals("Fantasy", result.getGenre());
            verify(sqlRepo, times(1)).save(sqlDataModel);
        }

        @Test
        void testDelete_RemovesFromBothStores() {
            when(sqlMapper.toDataModel(sampleGenre)).thenReturn(sqlDataModel);
            doNothing().when(sqlRepo).delete(sqlDataModel);
            doNothing().when(redisRepo).deleteById("PK10");

            repository.delete(sampleGenre);

            verify(sqlRepo, times(1)).delete(sqlDataModel);
            verify(redisRepo, times(1)).deleteById("PK10");
        }

        @Test
        void testDelete_CacheDeleteFailure() {
            when(sqlMapper.toDataModel(sampleGenre)).thenReturn(sqlDataModel);
            doNothing().when(sqlRepo).delete(sqlDataModel);
            doThrow(new RuntimeException("Cache delete error")).when(redisRepo).deleteById("PK10");

            assertDoesNotThrow(() -> repository.delete(sampleGenre));
            verify(sqlRepo, times(1)).delete(sqlDataModel);
        }

        @Test
        void testFindAll_ReturnsGenres() {
            when(sqlRepo.findAll()).thenReturn(List.of(sqlDataModel));
            when(sqlMapper.toDomain(sqlDataModel)).thenReturn(sampleGenre);

            Iterable<Genre> result = repository.findAll();

            assertNotNull(result);
            assertTrue(result.iterator().hasNext());
            assertEquals("Fantasy", result.iterator().next().getGenre());
        }

        @Test
        void testFindTop5GenreByBookCount() {
            Page<GenreBookCountDTO> page = new PageImpl<>(List.of(mock(GenreBookCountDTO.class)));
            when(sqlRepo.findTop5GenreByBookCount(any(PageRequest.class))).thenReturn(page);

            Page<GenreBookCountDTO> result = repository.findTop5GenreByBookCount(PageRequest.of(0, 5));

            assertNotNull(result);
            assertEquals(1, result.getContent().size());
        }
    }
}
