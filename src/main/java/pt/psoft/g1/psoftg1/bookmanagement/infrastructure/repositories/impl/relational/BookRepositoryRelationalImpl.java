package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.repositories.impl.relational;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookSQLDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.mappers.impl.BookSQLMapper;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.bookmanagement.repositories.BookRepository;
import pt.psoft.g1.psoftg1.bookmanagement.services.BookCountDTO;
import pt.psoft.g1.psoftg1.bookmanagement.services.SearchBooksQuery;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Profile("jpa")
@Primary
@Component
@RequiredArgsConstructor
public class BookRepositoryRelationalImpl implements BookRepository {
    
    private final SpringDataBookRepository repo;
    private final BookSQLMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public Optional<Book> findByIsbn(String isbn) {
        return repo.findByIsbn(isbn).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Book> findByGenre(String genre) {
        return repo.findByGenre(genre).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Book> findByTitle(String title) {
        return repo.findByTitle(title).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Book> findByAuthorName(String authorName) {
        return repo.findByAuthorName(authorName).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Book> findBooksByAuthorNumber(String authorNumber) {
        return repo.findBooksByAuthorNumber(authorNumber).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Book save(Book book) {
        BookSQLDataModel dataModel = (BookSQLDataModel) mapper.toDataModel(book);
        BookSQLDataModel saved = repo.save(dataModel);
        return mapper.toDomain(saved);
    }

    @Override
    public void delete(Book book) {
        BookSQLDataModel dataModel = (BookSQLDataModel) mapper.toDataModel(book);
        repo.delete(dataModel);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookCountDTO> findTop5BooksLent(LocalDate oneYearAgo, Pageable pageable) {
        return repo.findTop5BooksLent(oneYearAgo, pageable);
    }

    @Override
    public List<Book> searchBooks(pt.psoft.g1.psoftg1.shared.services.Page page, SearchBooksQuery query) {
        throw new UnsupportedOperationException("Search migration pending");
    }
}
