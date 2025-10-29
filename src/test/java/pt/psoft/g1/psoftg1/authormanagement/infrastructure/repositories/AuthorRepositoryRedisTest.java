package pt.psoft.g1.psoftg1.authormanagement.infrastructure.repositories;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.Redis.AuthorRedisDataModel;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.Relational.AuthorSQLDataModel;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.mappers.impl.AuthorRedisMapper;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.mappers.impl.AuthorSQLMapper;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.repositories.impl.relational.SpringDataAuthorRepository;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.repositories.impl.relational_redis.AuthorRepositoryRedisImpl;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.repositories.impl.relational_redis.RedisAuthorSpringRepo;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Functional Opaque-Box Tests
 * SUT: AuthorRepositoryRedisImpl (Cache-aside pattern)
 * Testa comportamento de cache sem conhecer detalhes internos
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AuthorRepositoryRedis - Opaque-Box Tests")
class AuthorRepositoryRedisTest {

    @Mock
    private SpringDataAuthorRepository sqlRepo;

    @Mock
    private RedisAuthorSpringRepo redisRepo;

    @Mock
    private AuthorSQLMapper sqlMapper;

    @Mock
    private AuthorRedisMapper redisMapper;

    @InjectMocks
    private AuthorRepositoryRedisImpl repository;

    private Author sampleAuthor;
    private AuthorSQLDataModel sqlDataModel;
    private AuthorRedisDataModel redisDataModel;

    @BeforeEach
    void setUp() {
        sampleAuthor = new Author("John Doe", "Biography", "photo.jpg");
        sampleAuthor.setAuthorNumber("FGHJKFSDF");
        sampleAuthor.setVersion(1L);

        sqlDataModel = new AuthorSQLDataModel(
                "FGHJKFSDF", "John Doe", "Biography", "photo.jpg", 1L
        );

        redisDataModel = new AuthorRedisDataModel(
                "FGHJKFSDF", "John Doe", "Biography", "photo.jpg", 1L
        );
    }

    /*

    @Test
    @DisplayName("Should return from cache when author exists in Redis")
    void testFindByAuthorNumber_CacheHit() {
        // Arrange
        when(redisRepo.findById("FGHJKFSDF")).thenReturn(Optional.of(redisDataModel));
        when(redisMapper.toDomain(redisDataModel)).thenReturn(sampleAuthor);

        // Act
        Optional<Author> result = repository.findByAuthorNumber("FGHJKFSDF");

        // Assert
        assertTrue(result.isPresent());
        assertEquals("John Doe", result.get().getName());
        verify(redisRepo, times(1)).findById("FGHJKFSDF");
        verify(sqlRepo, never()).findByAuthorNumber(any());
    }

    @Test
    @DisplayName("Should fetch from SQL and update cache on cache miss")
    void testFindByAuthorNumber_CacheMiss() {
        // Arrange
        when(redisRepo.findById("FGHJKFSDF")).thenReturn(Optional.empty());
        when(sqlRepo.findByAuthorNumber("FGHJKFSDF")).thenReturn(Optional.of(sqlDataModel));
        when(sqlMapper.toDomain(sqlDataModel)).thenReturn(sampleAuthor);
        when(redisMapper.toDataModel(sampleAuthor)).thenReturn(redisDataModel);
        when(redisRepo.save(redisDataModel)).thenReturn(redisDataModel);

        // Act
        Optional<Author> result = repository.findByAuthorNumber("FGHJKFSDF");

        // Assert
        assertTrue(result.isPresent());
        assertEquals("John Doe", result.get().getName());
        verify(redisRepo, times(1)).findById("FGHJKFSDF");
        verify(sqlRepo, times(1)).findByAuthorNumber("FGHJKFSDF");
        verify(redisRepo, times(1)).save(any(AuthorRedisDataModel.class));
    }

    @Test
    @DisplayName("Should handle cache failure gracefully and fetch from SQL")
    void testFindByAuthorNumber_CacheFailure() {
        // Arrange
        when(redisRepo.findById("FGHJKFSDF")).thenThrow(new RuntimeException("Cache error"));
        when(sqlRepo.findByAuthorNumber("FGHJKFSDF")).thenReturn(Optional.of(sqlDataModel));
        when(sqlMapper.toDomain(sqlDataModel)).thenReturn(sampleAuthor);

        // Act
        Optional<Author> result = repository.findByAuthorNumber("FGHJKFSDF");

        // Assert
        assertTrue(result.isPresent());
        assertEquals("John Doe", result.get().getName());
        verify(sqlRepo, times(1)).findByAuthorNumber("FGHJKFSDF");
    }

    @Test
    @DisplayName("Should save to SQL and update cache")
    void testSave_UpdatesBothStores() {
        // Arrange
        when(sqlMapper.toDataModel(sampleAuthor)).thenReturn(sqlDataModel);
        when(sqlRepo.save(sqlDataModel)).thenReturn(sqlDataModel);
        when(sqlMapper.toDomain(sqlDataModel)).thenReturn(sampleAuthor);
        when(redisMapper.toDataModel(sampleAuthor)).thenReturn(redisDataModel);
        when(redisRepo.save(redisDataModel)).thenReturn(redisDataModel);

        // Act
        Author result = repository.save(sampleAuthor);

        // Assert
        assertNotNull(result);
        assertEquals("John Doe", result.getName());
        verify(sqlRepo, times(1)).save(any(AuthorSQLDataModel.class));
        verify(redisRepo, times(1)).save(any(AuthorRedisDataModel.class));
    }

    @Test
    @DisplayName("Should save to SQL even if cache update fails")
    void testSave_CacheUpdateFailure() {
        // Arrange
        when(sqlMapper.toDataModel(sampleAuthor)).thenReturn(sqlDataModel);
        when(sqlRepo.save(sqlDataModel)).thenReturn(sqlDataModel);
        when(sqlMapper.toDomain(sqlDataModel)).thenReturn(sampleAuthor);
        when(redisMapper.toDataModel(sampleAuthor)).thenReturn(redisDataModel);
        when(redisRepo.save(any())).thenThrow(new RuntimeException("Cache write error"));

        // Act
        Author result = repository.save(sampleAuthor);

        // Assert - SQL deve ter sucesso mesmo com erro de cache
        assertNotNull(result);
        assertEquals("John Doe", result.getName());
        verify(sqlRepo, times(1)).save(any(AuthorSQLDataModel.class));
    }

    @Test
    @DisplayName("Should delete from both SQL and cache")
    void testDelete_RemovesFromBothStores() {
        // Arrange
        when(sqlMapper.toDataModel(sampleAuthor)).thenReturn(sqlDataModel);
        doNothing().when(sqlRepo).delete(any(AuthorSQLDataModel.class));
        doNothing().when(redisRepo).deleteById("FGHJKFSDF");

        // Act
        repository.delete(sampleAuthor);

        // Assert
        verify(sqlRepo, times(1)).delete(any(AuthorSQLDataModel.class));
        verify(redisRepo, times(1)).deleteById("FGHJKFSDF");
    }

    @Test
    @DisplayName("Should delete from SQL even if cache delete fails")
    void testDelete_CacheDeleteFailure() {
        // Arrange
        when(sqlMapper.toDataModel(sampleAuthor)).thenReturn(sqlDataModel);
        doNothing().when(sqlRepo).delete(any(AuthorSQLDataModel.class));
        doThrow(new RuntimeException("Cache delete error")).when(redisRepo).deleteById("FGHJKFSDF");

        // Act & Assert - não deve lançar exceção
        assertDoesNotThrow(() -> repository.delete(sampleAuthor));
        verify(sqlRepo, times(1)).delete(any(AuthorSQLDataModel.class));
    }

    @Test
    @DisplayName("Should return empty when author not found in both stores")
    void testFindByAuthorNumber_NotFoundAnywhere() {
        // Arrange
        when(redisRepo.findById("FGHJKFSDF")).thenReturn(Optional.empty());
        when(sqlRepo.findByAuthorNumber("FGHJKFSDF")).thenReturn(Optional.empty());

        // Act
        Optional<Author> result = repository.findByAuthorNumber("FGHJKFSDF");

        // Assert
        assertFalse(result.isPresent());
        verify(redisRepo, times(1)).findById("FGHJKFSDF");
        verify(sqlRepo, times(1)).findByAuthorNumber("FGHJKFSDF");
    }

    @Test
    @DisplayName("Should bypass cache for search operations")
    void testSearchByName_BypassesCache() {
        // Arrange
        when(sqlRepo.searchByNameNameStartsWith("John")).thenReturn(java.util.Collections.singletonList(sqlDataModel));
        when(sqlMapper.toDomain(sqlDataModel)).thenReturn(sampleAuthor);

        // Act
        java.util.List<Author> result = repository.searchByNameNameStartsWith("John");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(sqlRepo, times(1)).searchByNameNameStartsWith("John");
        verify(redisRepo, never()).findById(any());
    }

    @Test
    @DisplayName("Should bypass cache for findAll operations")
    void testFindAll_BypassesCache() {
        // Arrange
        when(sqlRepo.findAll()).thenReturn(java.util.Collections.singletonList(sqlDataModel));
        when(sqlMapper.toDomain(sqlDataModel)).thenReturn(sampleAuthor);

        // Act
        Iterable<Author> result = repository.findAll();

        // Assert
        assertNotNull(result);
        assertTrue(result.iterator().hasNext());
        verify(sqlRepo, times(1)).findAll();
        verify(redisRepo, never()).findAll();
    }

     */
}
