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
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookSQLDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.repositories.impl.relational.BookRepositoryRelationalImpl;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.repositories.impl.relational.SpringDataBookRepository;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.bookmanagement.repositories.BookDataModelMapper;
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
 * SUT: BookRepositoryRelationalImpl
 */
/*@ExtendWith(MockitoExtension.class)
@DisplayName("BookRepositoryRelational - Opaque-Box Tests")
class BookRepositoryRelationalTest {

    @Mock
    private SpringDataBookRepository sqlRepo;

    @Mock
    private BookDataModelMapper mapper;

    @InjectMocks
    private BookRepositoryRelationalImpl repository;

    private Book sampleBook;
    private BookSQLDataModel sampleDataModel;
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

        sampleDataModel = new BookSQLDataModel(
            1L, "9782826012092", "Clean Code", "Description",
            null, List.of(1L), null, 1L
        );
    }

    @Test
    @DisplayName("Should find book by ISBN when exists")
    void testFindByIsbn_Found() {
        // Arrange
        when(sqlRepo.findByIsbn("9782826012092")).thenReturn(Optional.of(sampleDataModel));
        when(mapper.toDomain(sampleDataModel)).thenReturn(sampleBook);

        // Act
        Optional<Book> result = repository.findByIsbn("9782826012092");

        // Assert
        assertTrue(result.isPresent());
        assertEquals("Clean Code", result.get().getTitle().toString());
        verify(sqlRepo, times(1)).findByIsbn("9782826012092");
        verify(mapper, times(1)).toDomain(sampleDataModel);
    }

    @Test
    @DisplayName("Should return empty when book not found by ISBN")
    void testFindByIsbn_NotFound() {
        // Arrange
        when(sqlRepo.findByIsbn("0000000000000")).thenReturn(Optional.empty());

        // Act
        Optional<Book> result = repository.findByIsbn("0000000000000");

        // Assert
        assertFalse(result.isPresent());
        verify(sqlRepo, times(1)).findByIsbn("0000000000000");
        verify(mapper, never()).toDomain(any());
    }

    @Test
    @DisplayName("Should find books by genre")
    void testFindByGenre() {
        // Arrange
        List<BookSQLDataModel> dataModels = Arrays.asList(sampleDataModel);
        when(sqlRepo.findByGenre("Fiction")).thenReturn(dataModels);
        when(mapper.toDomain(sampleDataModel)).thenReturn(sampleBook);

        // Act
        List<Book> result = repository.findByGenre("Fiction");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Clean Code", result.get(0).getTitle().toString());
        verify(sqlRepo, times(1)).findByGenre("Fiction");
    }

    @Test
    @DisplayName("Should return empty list when no books match genre")
    void testFindByGenre_NoMatches() {
        // Arrange
        when(sqlRepo.findByGenre("Unknown")).thenReturn(Collections.emptyList());

        // Act
        List<Book> result = repository.findByGenre("Unknown");

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should find books by title")
    void testFindByTitle() {
        // Arrange
        List<BookSQLDataModel> dataModels = Arrays.asList(sampleDataModel);
        when(sqlRepo.findByTitle("Clean Code")).thenReturn(dataModels);
        when(mapper.toDomain(sampleDataModel)).thenReturn(sampleBook);

        // Act
        List<Book> result = repository.findByTitle("Clean Code");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Clean Code", result.get(0).getTitle().toString());
    }

    @Test
    @DisplayName("Should find books by author name")
    void testFindByAuthorName() {
        // Arrange
        List<BookSQLDataModel> dataModels = Arrays.asList(sampleDataModel);
        when(sqlRepo.findByAuthorName("John Doe")).thenReturn(dataModels);
        when(mapper.toDomain(sampleDataModel)).thenReturn(sampleBook);

        // Act
        List<Book> result = repository.findByAuthorName("John Doe");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(sqlRepo, times(1)).findByAuthorName("John Doe");
    }

    @Test
    @DisplayName("Should find books by author number")
    void testFindBooksByAuthorNumber() {
        // Arrange
        List<BookSQLDataModel> dataModels = Arrays.asList(sampleDataModel);
        when(sqlRepo.findBooksByAuthorNumber(1L)).thenReturn(dataModels);
        when(mapper.toDomain(sampleDataModel)).thenReturn(sampleBook);

        // Act
        List<Book> result = repository.findBooksByAuthorNumber(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Clean Code", result.get(0).getTitle().toString());
        verify(sqlRepo, times(1)).findBooksByAuthorNumber(1L);
    }

    @Test
    @DisplayName("Should save book successfully")
    void testSave() {
        // Arrange
        when(mapper.toDataModel(sampleBook)).thenReturn(sampleDataModel);
        when(sqlRepo.save(sampleDataModel)).thenReturn(sampleDataModel);
        when(mapper.toDomain(sampleDataModel)).thenReturn(sampleBook);

        // Act
        Book result = repository.save(sampleBook);

        // Assert
        assertNotNull(result);
        assertEquals("Clean Code", result.getTitle().toString());
        verify(sqlRepo, times(1)).save(any(BookSQLDataModel.class));
    }

    @Test
    @DisplayName("Should delete book")
    void testDelete() {
        // Arrange
        when(mapper.toDataModel(sampleBook)).thenReturn(sampleDataModel);
        doNothing().when(sqlRepo).delete(any(BookSQLDataModel.class));

        // Act
        repository.delete(sampleBook);

        // Assert
        verify(sqlRepo, times(1)).delete(any(BookSQLDataModel.class));
    }

    @Test
    @DisplayName("Should find top 5 books lent")
    void testFindTop5BooksLent() {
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
    @DisplayName("Should handle multiple books in search results")
    void testFindMultipleBooksByGenre() {
        // Arrange
        Book book2 = new Book("0134685997", "Effective Java", "Another book",
                             testGenre, List.of(testAuthor), null);
        book2.setPk(2L);
        book2.setVersion(1L);
        
        BookSQLDataModel dataModel2 = new BookSQLDataModel(
            2L, "0134685997", "Effective Java", "Another book",
            null, List.of(1L), null, 1L
        );
        
        when(sqlRepo.findByGenre("Fiction"))
            .thenReturn(Arrays.asList(sampleDataModel, dataModel2));
        when(mapper.toDomain(sampleDataModel)).thenReturn(sampleBook);
        when(mapper.toDomain(dataModel2)).thenReturn(book2);

        // Act
        List<Book> result = repository.findByGenre("Fiction");

        // Assert
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(b -> b.getTitle().toString().equals("Clean Code")));
        assertTrue(result.stream().anyMatch(b -> b.getTitle().toString().equals("Effective Java")));
    }

    @Test
    @DisplayName("Should throw UnsupportedOperationException for searchBooks")
    void testSearchBooks_ThrowsException() {
        // Act & Assert
        assertThrows(UnsupportedOperationException.class,
            () -> repository.searchBooks(null, null));
    }

    @Test
    @DisplayName("Should handle empty result from findByAuthorNumber")
    void testFindBooksByAuthorNumber_NoMatches() {
        // Arrange
        when(sqlRepo.findBooksByAuthorNumber(999L)).thenReturn(Collections.emptyList());

        // Act
        List<Book> result = repository.findBooksByAuthorNumber(999L);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should handle save and retrieve cycle")
    void testSaveAndRetrieve() {
        // Arrange
        when(mapper.toDataModel(sampleBook)).thenReturn(sampleDataModel);
        when(sqlRepo.save(sampleDataModel)).thenReturn(sampleDataModel);
        when(mapper.toDomain(sampleDataModel)).thenReturn(sampleBook);
        when(sqlRepo.findByIsbn("9782826012092")).thenReturn(Optional.of(sampleDataModel));

        // Act
        Book saved = repository.save(sampleBook);
        Optional<Book> retrieved = repository.findByIsbn("9782826012092");

        // Assert
        assertTrue(retrieved.isPresent());
        assertEquals(saved.getIsbn(), retrieved.get().getIsbn());
    }
}*/