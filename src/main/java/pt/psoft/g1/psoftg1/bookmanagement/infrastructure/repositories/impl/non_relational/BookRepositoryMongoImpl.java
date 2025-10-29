package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.repositories.impl.non_relational;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookMongoDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.mappers.impl.BookMongoMapper;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.bookmanagement.repositories.BookRepository;
import pt.psoft.g1.psoftg1.bookmanagement.services.BookCountDTO;
import pt.psoft.g1.psoftg1.bookmanagement.services.SearchBooksQuery;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * MongoDB implementation of {@link BookRepository}.
 *
 * <p>This class acts as the main repository bridge between the domain layer
 * ({@link Book}) and the MongoDB persistence layer ({@link BookMongoDataModel}).</p>
 *
 * <p>It uses {@link SpringDataBookMongoRepository} for data access and
 * {@link BookMongoMapper} for model conversion.</p>
 */
@Profile("mongodb")
@Primary
@Component
@RequiredArgsConstructor
public class BookRepositoryMongoImpl implements BookRepository {

    private final SpringDataBookMongoRepository mongoRepo;
    private final BookMongoMapper mapper;

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        return mongoRepo.findByIsbn(isbn)
                .map(mapper::toDomain);
    }

    @Override
    public Page<BookCountDTO> findTop5BooksLent(LocalDate oneYearAgo, Pageable pageable) {
        return null;
    }

    @Override
    public List<Book> findBooksByAuthorNumber(String authorNumber) {
        return null;
    }

    @Override
    public List<Book> searchBooks(pt.psoft.g1.psoftg1.shared.services.Page page, SearchBooksQuery query) {
        return null;
    }

    public List<Book> findAll() {
        return mongoRepo.findAll().stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Book save(Book book) {
        BookMongoDataModel dataModel = mapper.toDataModel(book);
        BookMongoDataModel saved = mongoRepo.save(dataModel);
        return mapper.toDomain(saved);
    }

    @Override
    public void delete(Book book) {

    }

    public void deleteById(String id) {
        mongoRepo.deleteById(id);
    }

    public Optional<Book> findById(String id) {
        return mongoRepo.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public List<Book> findByGenre(String genre) {
        return mongoRepo.findByGenre(genre).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Book> findByTitle(String title) {
        return null;
    }

    @Override
    public List<Book> findByAuthorName(String authorName) {
        return null;
    }

    public List<Book> findByAuthorNumber(String authorNumber) {
        return mongoRepo.findByAuthorNumber(authorNumber).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }
}
