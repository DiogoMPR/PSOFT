package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.repositories.impl.relational_redis;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookRedisDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookSQLDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.mappers.impl.BookRedisMapper;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.mappers.impl.BookSQLMapper;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.repositories.impl.relational.SpringDataBookRepository;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.bookmanagement.repositories.BookRepository;
import pt.psoft.g1.psoftg1.bookmanagement.services.BookCountDTO;
import pt.psoft.g1.psoftg1.bookmanagement.services.SearchBooksQuery;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Profile("jpa_redis")
@Primary
@Component
@RequiredArgsConstructor
public class BookRepositoryRedisImpl implements BookRepository {
    
    private final SpringDataBookRepository sqlRepo;
    private final RedisBookSpringRepo redisRepo;
    private final BookSQLMapper sqlMapper;
    private final BookRedisMapper redisMapper;

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        try {
            // 1) try redis first
            try {
                var redisOpt = redisRepo.findByIsbn(isbn);
                if (redisOpt.isPresent()) {
                    BookRedisDataModel redisDm = redisOpt.get();
                    log.debug("Cache hit for ISBN {} (pk={})", isbn, redisDm.getPk());

                    // load full object from SQL by pk to guarantee complete domain reconstruction
                    try {
                        var sqlById = sqlRepo.findById(redisDm.getPk());
                        if (sqlById.isPresent()) {
                            Book book = sqlMapper.toDomain(sqlById.get());
                            if (book != null) return Optional.of(book);
                        } else {
                            log.debug("Cache entry exists but SQL by pk {} not found, falling back to SQL by ISBN", redisDm.getPk());
                        }
                    } catch (Exception e) {
                        log.debug("Failed to load SQL by pk from cache entry: {}", e.getMessage());
                    }
                    // if we reached here, try SQL by ISBN below (fallback)
                }
            } catch (Exception e) {
                log.debug("Redis lookup failed for ISBN {}: {}", isbn, e.getMessage());
            }

            // 2) fallback: query SQL by ISBN
            var dataModelOpt = sqlRepo.findByIsbn(isbn);
            if (dataModelOpt.isEmpty()) return Optional.empty();

            Book book = sqlMapper.toDomain(dataModelOpt.get());
            if (book == null) return Optional.empty();

            // 3) populate cache (best-effort)
            try {
                BookRedisDataModel redisData = (BookRedisDataModel) redisMapper.toDataModel(book);
                if (redisData != null) {
                    redisRepo.save(redisData);
                    log.debug("Cache populated for ISBN {} (pk={})", isbn, redisData.getPk());
                }
            } catch (Exception e) {
                log.warn("Cache write failed for book {}: {}", isbn, e.getMessage());
            }

            return Optional.of(book);
        } catch (Exception e) {
            log.warn("Failed to map Book for ISBN {}: {}", isbn, e.getMessage());
            return Optional.empty();
        }
    }

    @Override
    public List<Book> findByGenre(String genre) {
        log.debug("Finding books by genre: {}", genre);
        List<Book> books = new ArrayList<>();
        for (BookSQLDataModel sqlData : sqlRepo.findByGenre(genre)) {
            books.add(sqlMapper.toDomain(sqlData));
        }
        return books;
    }

    @Override
    public List<Book> findByTitle(String title) {
        log.debug("Finding books by title: {}", title);
        List<Book> books = new ArrayList<>();
        for (BookSQLDataModel sqlData : sqlRepo.findByTitle(title)) {
            books.add(sqlMapper.toDomain(sqlData));
        }
        return books;
    }

    @Override
    public List<Book> findByAuthorName(String authorName) {
        log.debug("Finding books by author name: {}", authorName);
        List<Book> books = new ArrayList<>();
        for (BookSQLDataModel sqlData : sqlRepo.findByAuthorName(authorName)) {
            books.add(sqlMapper.toDomain(sqlData));
        }
        return books;
    }

    @Override
    public List<Book> findBooksByAuthorNumber(Long authorNumber) {
        log.debug("Finding books by author number: {}", authorNumber);
        List<Book> books = new ArrayList<>();
        for (BookSQLDataModel sqlData : sqlRepo.findBooksByAuthorNumber(authorNumber)) {
            books.add(sqlMapper.toDomain(sqlData));
        }
        return books;
    }

    @Override
    public Book save(Book book) {
        log.debug("Saving book: {}", book.getIsbn());
        BookSQLDataModel sqlData = (BookSQLDataModel) sqlMapper.toDataModel(book);
        BookSQLDataModel saved = sqlRepo.save(sqlData);
        Book savedBook = sqlMapper.toDomain(saved);
        
        try {
            BookRedisDataModel redisData = (BookRedisDataModel) redisMapper.toDataModel(savedBook);
            redisRepo.save(redisData);
            log.debug("Cache updated after save for book pk: {}", savedBook.getPk());
        } catch (Exception e) {
            log.warn("Cache write failed for book {}: {}", book.getIsbn(), e.getMessage());
        }
        return savedBook;
    }

    @Override
    public void delete(Book book) {
        log.debug("Deleting book: {}", book.getIsbn());
        BookSQLDataModel sqlData = (BookSQLDataModel) sqlMapper.toDataModel(book);
        sqlRepo.delete(sqlData);
        
        try {
            if (book.getPk() != null) {
                redisRepo.deleteById(book.getPk());
                log.debug("Cache deleted for book pk: {}", book.getPk());
            }
        } catch (Exception e) {
            log.warn("Cache delete failed for book {}: {}", book.getIsbn(), e.getMessage());
        }
    }

    @Override
    public Page<BookCountDTO> findTop5BooksLent(LocalDate oneYearAgo, Pageable pageable) {
        return sqlRepo.findTop5BooksLent(oneYearAgo, pageable);
    }

    @Override
    public List<Book> searchBooks(pt.psoft.g1.psoftg1.shared.services.Page page, SearchBooksQuery query) {
        throw new UnsupportedOperationException("Search migration pending");
    }
}
