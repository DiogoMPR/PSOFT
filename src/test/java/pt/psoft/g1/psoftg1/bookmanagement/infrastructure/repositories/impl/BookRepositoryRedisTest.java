package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.repositories.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookRedisDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookSQLDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.mappers.impl.BookRedisMapper;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.mappers.impl.BookSQLMapper;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.repositories.impl.relational.SpringDataBookRepository;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.repositories.impl.relational_redis.BookRepositoryRedisImpl;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.repositories.impl.relational_redis.RedisBookSpringRepo;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.bookmanagement.services.BookCountDTO;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Functional Opaque-Box Tests
 * SUT: BookRepositoryRedisImpl (Cache-aside pattern)
 */
/*@ExtendWith(MockitoExtension.class)
@DisplayName("BookRepositoryRedis - Opaque-Box Tests")
class BookRepositoryRedisTest {

    @Mock
    private SpringDataBookRepository sqlRepo;

    @Mock
    private RedisBookSpringRepo redisRepo;

    @Mock
    private BookSQLMapper sqlMapper;

    @Mock
    private BookRedisMapper redisMapper;

    @InjectMocks
    private BookRepositoryRedisImpl repository;

    private Book sampleBook;
    private BookSQLDataModel sqlDataModel;
    private BookRedisDataModel redisDataModel;
    private Genre testGenre;
    private Author testAuthor;

    @BeforeEach
    void setUp() {
        testGenre = new Genre("Fiction");
        testAuthor = new Author("John Doe", "Bio", null);
        testAuthor.setAuthorNumber(1L);

        sampleBook = new Book("9782826012092", "Clean Code", "Description",
                             testGenre, List.of(testAuthor), null);
        sampleBook.setPk(1L);
        sampleBook.setVersion(1L);

        sqlDataModel = new BookSQLDataModel(
            1L, "9782826012092", "Clean Code", "Description",
            null, List.of(1L), null, 1L
        );

        redisDataModel = new BookRedisDataModel(
            1L, "9782826012092", "Clean Code", "Description",
            "Fiction", List.of(1L), null, 1L
        );
    }

    @Test
    @DisplayName("Should return from cache when book exists in Redis")
    void testFindByIsbn_CacheHit() {
        // Arrange
        when(redisRepo.findByIsbn("9782826012092")).thenReturn(Optional.of(redisDataModel));
        when(sqlRepo.findById(1L)).thenReturn(Optional.of(sqlDataModel));
        when(sqlMapper.toDomain(sqlDataModel)).thenReturn(sampleBook);

        // Act
        Optional<Book> result = repository.findByIsbn("9782826012092");

        // Assert
        assertTrue(result.isPresent());
        assertEquals("Clean Code", result.get().getTitle().toString());
        verify(redisRepo, times(1)).findByIsbn("9782826012092");
        verify(sqlRepo, times(1)).findById(1L);
        verify(sqlRepo, never()).findByIsbn(any());
    }

    @Test
    @DisplayName("Should fetch from SQL and update cache on cache miss")
    void testFindByIsbn_CacheMiss() {
        // Arrange
        when(redisRepo.findByIsbn("9782826012092")).thenReturn(Optional.empty());
        when(sqlRepo.findByIsbn("9782826012092")).thenReturn(Optional.of(sqlDataModel));
        when(sqlMapper.toDomain(sqlDataModel)).thenReturn(sampleBook);
        when(redisMapper.toDataModel(sampleBook)).thenReturn(redisDataModel);
        when(redisRepo.save(redisDataModel)).thenReturn(redisDataModel);

        // Act
        Optional<Book> result = repository.findByIsbn("9782826012092");

        // Assert
        assertTrue(result.isPresent());
        assertEquals("Clean Code", result.get().getTitle().toString());
        verify(redisRepo, times(1)).findByIsbn("9782826012092");
        verify(sqlRepo, times(1)).findByIsbn("9782826012092");
        verify(redisRepo, times(1)).save(any(BookRedisDataModel.class));
    }

    @Test
    @DisplayName("Should handle cache failure gracefully and fetch from SQL")
    void testFindByIsbn_CacheFailure() {
        // Arrange
        when(redisRepo.findByIsbn("9782826012092")).thenThrow(new RuntimeException("Cache error"));
        when(sqlRepo.findByIsbn("9782826012092")).thenReturn(Optional.of(sqlDataModel));
        when(sqlMapper.toDomain(sqlDataModel)).thenReturn(sampleBook);

        // Act
        Optional<Book> result = repository.findByIsbn("9782826012092");

        // Assert
        assertTrue(result.isPresent());
        assertEquals("Clean Code", result.get().getTitle().toString());
        verify(sqlRepo, times(1)).findByIsbn("9782826012092");
    }

    @Test
    @DisplayName("Should save to SQL and update cache")
    void testSave_UpdatesBothStores() {
        // Arrange
        when(sqlMapper.toDataModel(sampleBook)).thenReturn(sqlDataModel);
        when(sqlRepo.save(sqlDataModel)).thenReturn(sqlDataModel);
        when(sqlMapper.toDomain(sqlDataModel)).thenReturn(sampleBook);
        when(redisMapper.toDataModel(sampleBook)).thenReturn(redisDataModel);
        when(redisRepo.save(redisDataModel)).thenReturn(redisDataModel);

        // Act
        Book result = repository.save(sampleBook);

        // Assert
        assertNotNull(result);
        assertEquals("Clean Code", result.getTitle().toString());
        verify(sqlRepo, times(1)).save(any(BookSQLDataModel.class));
        verify(redisRepo, times(1)).save(any(BookRedisDataModel.class));
    }

    @Test
    @DisplayName("Should save to SQL even if cache update fails")
    void testSave_CacheUpdateFailure() {
        // Arrange
        when(sqlMapper.toDataModel(sampleBook)).thenReturn(sqlDataModel);
        when(sqlRepo.save(sqlDataModel)).thenReturn(sqlDataModel);
        when(sqlMapper.toDomain(sqlDataModel)).thenReturn(sampleBook);
        when(redisMapper.toDataModel(sampleBook)).thenReturn(redisDataModel);
        when(redisRepo.save(any())).thenThrow(new RuntimeException("Cache write error"));

        // Act
        Book result = repository.save(sampleBook);

        // Assert
        assertNotNull(result);
        assertEquals("Clean Code", result.getTitle().toString());
        verify(sqlRepo, times(1)).save(any(BookSQLDataModel.class));
    }

    @Test
    @DisplayName("Should delete from both SQL and cache")
    void testDelete_RemovesFromBothStores() {
        // Arrange
        when(sqlMapper.toDataModel(sampleBook)).thenReturn(sqlDataModel);
        doNothing().when(sqlRepo).delete(any(BookSQLDataModel.class));
        doNothing().when(redisRepo).deleteById(1L);

        // Act
        repository.delete(sampleBook);

        // Assert
        verify(sqlRepo, times(1)).delete(any(BookSQLDataModel.class));
        verify(redisRepo, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should delete from SQL even if cache delete fails")
    void testDelete_CacheDeleteFailure() {
        // Arrange
        when(sqlMapper.toDataModel(sampleBook)).thenReturn(sqlDataModel);
        doNothing().when(sqlRepo).delete(any(BookSQLDataModel.class));
        doThrow(new RuntimeException("Cache delete error")).when(redisRepo).deleteById(1L);

        // Act & Assert
        assertDoesNotThrow(() -> repository.delete(sampleBook));
        verify(sqlRepo, times(1)).delete(any(BookSQLDataModel.class));
    }

    @Test
    @DisplayName("Should return empty when book not found in both stores")
    void testFindByIsbn_NotFoundAnywhere() {
        // Arrange
        when(redisRepo.findByIsbn("0000000000000")).thenReturn(Optional.empty());
        when(sqlRepo.findByIsbn("0000000000000")).thenReturn(Optional.empty());

        // Act
        Optional<Book> result = repository.findByIsbn("0000000000000");

        // Assert
        assertFalse(result.isPresent());
        verify(redisRepo, times(1)).findByIsbn("0000000000000");
        verify(sqlRepo, times(1)).findByIsbn("0000000000000");
    }

    @Test
    @DisplayName("Should bypass cache for genre search")
    void testFindByGenre_BypassesCache() {
        // Arrange
        when(sqlRepo.findByGenre("Fiction")).thenReturn(Collections.singletonList(sqlDataModel));
        when(sqlMapper.toDomain(sqlDataModel)).thenReturn(sampleBook);

        // Act
        List<Book> result = repository.findByGenre("Fiction");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(sqlRepo, times(1)).findByGenre("Fiction");
        verify(redisRepo, never()).findByIsbn(any());
    }

    @Test
    @DisplayName("Should bypass cache for title search")
    void testFindByTitle_BypassesCache() {
        // Arrange
        when(sqlRepo.findByTitle("Clean Code")).thenReturn(Collections.singletonList(sqlDataModel));
        when(sqlMapper.toDomain(sqlDataModel)).thenReturn(sampleBook);

        // Act
        List<Book> result = repository.findByTitle("Clean Code");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(sqlRepo, times(1)).findByTitle("Clean Code");
        verify(redisRepo, never()).findByIsbn(any());
    }

    @Test
    @DisplayName("Should bypass cache for author name search")
    void testFindByAuthorName_BypassesCache() {
        // Arrange
        when(sqlRepo.findByAuthorName("John Doe")).thenReturn(Collections.singletonList(sqlDataModel));
        when(sqlMapper.toDomain(sqlDataModel)).thenReturn(sampleBook);

        // Act
        List<Book> result = repository.findByAuthorName("John Doe");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(sqlRepo, times(1)).findByAuthorName("John Doe");
    }

    @Test
    @DisplayName("Should bypass cache for author number search")
    void testFindBooksByAuthorNumber_BypassesCache() {
        // Arrange
        when(sqlRepo.findBooksByAuthorNumber(1L)).thenReturn(Collections.singletonList(sqlDataModel));
        when(sqlMapper.toDomain(sqlDataModel)).thenReturn(sampleBook);

        // Act
        List<Book> result = repository.findBooksByAuthorNumber(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(sqlRepo, times(1)).findBooksByAuthorNumber(1L);
    }

    @Test
    @DisplayName("Should bypass cache for top books lent query")
    void testFindTop5BooksLent_BypassesCache() {
        // Arrange
        LocalDate oneYearAgo = LocalDate.now().minusYears(1);
        Pageable pageable = PageRequest.of(0, 5);
        BookCountDTO countDTO = mock(BookCountDTO.class);
        Page<BookCountDTO> page = new PageImpl<>(Arrays.asList(countDTO));
        
        when(sqlRepo.findTop5BooksLent(oneYearAgo, pageable)).thenReturn(page);

        // Act
        Page<BookCountDTO> result = repository.findTop5BooksLent(oneYearAgo, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(sqlRepo, times(1)).findTop5BooksLent(oneYearAgo, pageable);
    }

    @Test
    @DisplayName("Should handle cache entry exists but SQL by pk not found")
    void testFindByIsbn_CacheHitButSqlByPkMissing() {
        // Arrange
        when(redisRepo.findByIsbn("9782826012092")).thenReturn(Optional.of(redisDataModel));
        when(sqlRepo.findById(1L)).thenReturn(Optional.empty());
        when(sqlRepo.findByIsbn("9782826012092")).thenReturn(Optional.of(sqlDataModel));
        when(sqlMapper.toDomain(sqlDataModel)).thenReturn(sampleBook);

        // Act
        Optional<Book> result = repository.findByIsbn("9782826012092");

        // Assert
        assertTrue(result.isPresent());
        verify(sqlRepo, times(1)).findById(1L);
        verify(sqlRepo, times(1)).findByIsbn("9782826012092");
    }

    @Test
    @DisplayName("Should throw UnsupportedOperationException for searchBooks")
    void testSearchBooks_ThrowsException() {
        // Act & Assert
        assertThrows(UnsupportedOperationException.class,
            () -> repository.searchBooks(null, null));
    }
}*/
