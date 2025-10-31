package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.repositories.impl.relational_redis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookRedisDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookSQLDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.IsbnRedisDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.mappers.impl.BookRedisMapper;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.mappers.impl.BookSQLMapper;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.repositories.impl.relational.SpringDataBookRepository;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookRepositoryRedisImplTest {

        @Mock
        private SpringDataBookRepository sqlRepo;
        @Mock private RedisBookSpringRepo redisRepo;
        @Mock private BookSQLMapper sqlMapper;
        @Mock private BookRedisMapper redisMapper;

        @InjectMocks
        private BookRepositoryRedisImpl repository;

        @BeforeEach
        void setup() {
            MockitoAnnotations.openMocks(this);
        }

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
        class OpaqueBoxTests {

        @Test
        void shouldReturnBookFromRedisWhenFound() {
            BookRedisDataModel redisData = mock(BookRedisDataModel.class);
            when(redisData.getPk()).thenReturn("1DJBEW");
            when(redisData.getIsbn()).thenReturn(new IsbnRedisDataModel("9780134685991"));

            BookSQLDataModel sqlData = mock(BookSQLDataModel.class);
            Book expectedBook = mock(Book.class);

            when(redisRepo.findByIsbn("9780134685991")).thenReturn(Optional.of(redisData));
            when(sqlRepo.findByPkWithRelations("1DJBEW")).thenReturn(Optional.of(sqlData));
            when(sqlMapper.toDomain(sqlData)).thenReturn(expectedBook);

            Optional<Book> result = repository.findByIsbn("9780134685991");

            assertTrue(result.isPresent());
            assertEquals(expectedBook, result.get());
            verify(sqlRepo).findByPkWithRelations("1DJBEW");
        }

        @Test
        void shouldFallbackToSQLWhenRedisEmpty() {
            BookSQLDataModel sqlData = mock(BookSQLDataModel.class);
            Book domain = mock(Book.class);
            BookRedisDataModel redisData = mock(BookRedisDataModel.class);

            when(redisRepo.findByIsbn("ISBN404")).thenReturn(Optional.empty());
            when(sqlRepo.findByIsbn("ISBN404")).thenReturn(Optional.of(sqlData));
            when(sqlMapper.toDomain(sqlData)).thenReturn(domain);
            when(redisMapper.toDataModel(domain)).thenReturn(redisData);

            Optional<Book> result = repository.findByIsbn("ISBN404");

            assertTrue(result.isPresent());
            verify(redisRepo).save(redisData);
        }

        @Test
        void shouldReturnEmptyWhenBookNotFoundAnywhere() {
            when(redisRepo.findByIsbn("NONE")).thenReturn(Optional.empty());
            when(sqlRepo.findByIsbn("NONE")).thenReturn(Optional.empty());

            Optional<Book> result = repository.findByIsbn("NONE");

            assertTrue(result.isEmpty());
        }

        @Test
        void shouldReturnBooksByGenre() {
            BookSQLDataModel sqlBook = mock(BookSQLDataModel.class);
            Book book = mock(Book.class);
            when(sqlRepo.findByGenre("Fiction")).thenReturn(List.of(sqlBook));
            when(sqlMapper.toDomain(sqlBook)).thenReturn(book);

            List<Book> result = repository.findByGenre("Fiction");

            assertEquals(1, result.size());
            verify(sqlRepo).findByGenre("Fiction");
        }

        @Test
        void shouldReturnBooksByTitle() {
            BookSQLDataModel sqlBook = mock(BookSQLDataModel.class);
            Book book = mock(Book.class);
            when(sqlRepo.findByTitle("Clean Code")).thenReturn(List.of(sqlBook));
            when(sqlMapper.toDomain(sqlBook)).thenReturn(book);

            List<Book> result = repository.findByTitle("Clean Code");

            assertEquals(1, result.size());
        }

        @Test
        void shouldReturnBooksByAuthorName() {
            BookSQLDataModel sqlBook = mock(BookSQLDataModel.class);
            Book book = mock(Book.class);
            when(sqlRepo.findByAuthorName("Martin")).thenReturn(List.of(sqlBook));
            when(sqlMapper.toDomain(sqlBook)).thenReturn(book);

            List<Book> result = repository.findByAuthorName("Martin");

            assertEquals(1, result.size());
        }

        @Test
        void shouldSaveBookAndCacheIt() {
            Book book = mock(Book.class);
            BookSQLDataModel sqlData = mock(BookSQLDataModel.class);
            BookSQLDataModel savedSql = mock(BookSQLDataModel.class);
            Book savedBook = mock(Book.class);
            BookRedisDataModel redisData = mock(BookRedisDataModel.class);

            when(sqlMapper.toDataModel(book)).thenReturn(sqlData);
            when(sqlRepo.save(sqlData)).thenReturn(savedSql);
            when(sqlMapper.toDomain(savedSql)).thenReturn(savedBook);
            when(redisMapper.toDataModel(savedBook)).thenReturn(redisData);

            Book result = repository.save(book);

            assertEquals(savedBook, result);
            verify(redisRepo).save(redisData);
        }

        @Test
        void shouldDeleteBookAndRemoveFromCache() {
            Book book = mock(Book.class);
            BookSQLDataModel sqlData = mock(BookSQLDataModel.class);

            when(sqlMapper.toDataModel(book)).thenReturn(sqlData);
            when(book.getPk()).thenReturn("1DJBEW");
            when(book.getIsbn()).thenReturn("X");

            repository.delete(book);

            verify(sqlRepo).delete(sqlData);
            verify(redisRepo).deleteById("1DJBEW");
        }

        @Test
        void shouldThrowWhenSearchBooksNotImplemented() {
            assertThrows(UnsupportedOperationException.class,
                    () -> repository.searchBooks(null, null));
        }
    }
}