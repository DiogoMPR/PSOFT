package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.mappers.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorRepository;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookSQLDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.bookmanagement.repositories.BookDataModel;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreSQLDataModel;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.mappers.impl.GenreSQLMapper;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.repositories.impl.relational.SpringDataGenreRepository;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Functional Opaque-Box Tests
 * SUT: BookSQLMapper (isolado com mocks)
 */
/*@ExtendWith(MockitoExtension.class)
@DisplayName("BookSQLMapper - Opaque-Box Tests")
class BookSQLMapperTest {

    @Mock
    private SpringDataGenreRepository genreRepo;

    @Mock
    private GenreSQLMapper genreMapper;

    @Mock
    private AuthorRepository authorRepository;

    @InjectMocks
    private BookSQLMapper mapper;

    private Genre testGenre;
    private Author testAuthor;
    private Book testBook;
    private GenreSQLDataModel testGenreDataModel;

    @BeforeEach
    void setUp() {
        testGenre = new Genre("Fiction");
        testAuthor = new Author("John Doe", "Bio", null);
        testAuthor.setAuthorNumber(1L);
        
        testGenreDataModel = new GenreSQLDataModel("Fiction");
        
        testBook = new Book("9782826012092", "Clean Code", "Description",
                          testGenre, List.of(testAuthor), null);
        testBook.setPk(1L);
        testBook.setVersion(1L);
    }

    // ==================== TO DATA MODEL ====================

    @Test
    @DisplayName("Should map Book to SQL DataModel with all fields")
    void testToDataModel_WithAllFields() {
        // Arrange
        when(genreRepo.findByString("Fiction")).thenReturn(Optional.of(testGenreDataModel));

        // Act
        BookDataModel dataModel = mapper.toDataModel(testBook);

        // Assert
        assertNotNull(dataModel);
        assertInstanceOf(BookSQLDataModel.class, dataModel);
        assertEquals(1L, dataModel.getPk());
        assertEquals("9782826012092", dataModel.getIsbn());
        assertEquals("Clean Code", dataModel.getTitle());
        assertEquals("Description", dataModel.getDescription());
        assertEquals(List.of(1L), dataModel.getAuthorNumbers());
        assertEquals(1L, dataModel.getVersion());
        
        verify(genreRepo, times(1)).findByString("Fiction");
        verify(genreRepo, never()).save(any());
    }

    @Test
    @DisplayName("Should map Book with null photo to DataModel")
    void testToDataModel_WithNullPhoto() {
        // Arrange
        when(genreRepo.findByString("Fiction")).thenReturn(Optional.of(testGenreDataModel));

        // Act
        BookDataModel dataModel = mapper.toDataModel(testBook);

        // Assert
        assertNotNull(dataModel);
        assertNull(dataModel.getPhotoURI());
    }

    @Test
    @DisplayName("Should return null when mapping null Book")
    void testToDataModel_WithNullBook() {
        // Act
        BookDataModel dataModel = mapper.toDataModel(null);

        // Assert
        assertNull(dataModel);
        verify(genreRepo, never()).findByString(any());
    }

    @Test
    @DisplayName("Should create and save new genre when genre not found in DB")
    void testToDataModel_CreatesNewGenre() {
        // Arrange
        when(genreRepo.findByString("Fiction")).thenReturn(Optional.empty());
        when(genreMapper.toDataModel(testGenre)).thenReturn(testGenreDataModel);
        when(genreRepo.save(testGenreDataModel)).thenReturn(testGenreDataModel);

        // Act
        BookDataModel dataModel = mapper.toDataModel(testBook);

        // Assert
        assertNotNull(dataModel);
        verify(genreRepo, times(1)).findByString("Fiction");
        verify(genreMapper, times(1)).toDataModel(testGenre);
        verify(genreRepo, times(1)).save(testGenreDataModel);
    }

    @Test
    @DisplayName("Should handle Book with multiple authors")
    void testToDataModel_WithMultipleAuthors() {
        // Arrange
        Author author2 = new Author("Jane Doe", "Bio2", null);
        author2.setAuthorNumber(2L);
        
        Book bookWithMultipleAuthors = new Book("9782826012092", "Title", "Desc",
                                               testGenre, List.of(testAuthor, author2), null);
        bookWithMultipleAuthors.setPk(1L);
        bookWithMultipleAuthors.setVersion(1L);
        
        when(genreRepo.findByString("Fiction")).thenReturn(Optional.of(testGenreDataModel));

        // Act
        BookDataModel dataModel = mapper.toDataModel(bookWithMultipleAuthors);

        // Assert
        assertNotNull(dataModel);
        assertEquals(List.of(1L, 2L), dataModel.getAuthorNumbers());
    }

    @Test
    @DisplayName("Should map Book with null version to 0L")
    void testToDataModel_WithNullVersion() {
        // Arrange
        testBook.setVersion(null);
        when(genreRepo.findByString("Fiction")).thenReturn(Optional.of(testGenreDataModel));

        // Act
        BookDataModel dataModel = mapper.toDataModel(testBook);

        // Assert
        assertEquals(0L, dataModel.getVersion());
    }

    @Test
    @DisplayName("Should handle Book with minimum valid data")
    void testToDataModel_WithMinimumValidData() {
        // Arrange
        Book minimalBook = new Book("0134685997", "T", "D",
                                   testGenre, List.of(testAuthor), null);
        minimalBook.setPk(10L);
        minimalBook.setVersion(1L);
        
        when(genreRepo.findByString("Fiction")).thenReturn(Optional.of(testGenreDataModel));

        // Act
        BookDataModel dataModel = mapper.toDataModel(minimalBook);

        // Assert
        assertNotNull(dataModel);
        assertEquals("T", dataModel.getTitle());
        assertEquals("D", dataModel.getDescription());
        assertEquals(List.of(1L), dataModel.getAuthorNumbers());
    }

    // ==================== TO DOMAIN ====================

    @Test
    @DisplayName("Should map SQL DataModel to Book domain")
    void testToDomain_WithAllFields() {
        // Arrange
        BookSQLDataModel dataModel = new BookSQLDataModel(
            1L, "9782826012092", "Clean Code", "Description",
            testGenreDataModel, List.of(1L), null, 1L
        );
        
        when(genreMapper.toModel(testGenreDataModel)).thenReturn(testGenre);
        when(authorRepository.findByAuthorNumber(1L)).thenReturn(Optional.of(testAuthor));

        // Act
        Book book = mapper.toDomain(dataModel);

        // Assert
        assertNotNull(book);
        assertEquals(1L, book.getPk());
        assertEquals("9782826012092", book.getIsbn());
        assertEquals("Clean Code", book.getTitle().toString());
        assertEquals("Description", book.getDescription());
        assertEquals(1, book.getAuthors().size());
        assertEquals(1L, book.getVersion());
        
        verify(authorRepository, times(1)).findByAuthorNumber(1L);
    }

    @Test
    @DisplayName("Should return null when mapping null DataModel")
    void testToDomain_WithNullDataModel() {
        // Act
        Book book = mapper.toDomain(null);

        // Assert
        assertNull(book);
    }

    @Test
    @DisplayName("Should return null when no authors are resolved")
    void testToDomain_WithNoAuthorsResolved() {
        // Arrange
        BookSQLDataModel dataModel = new BookSQLDataModel(
            1L, "9782826012092", "Title", "Desc",
            testGenreDataModel, List.of(99L), null, 1L
        );
        
        when(genreMapper.toModel(testGenreDataModel)).thenReturn(testGenre);
        when(authorRepository.findByAuthorNumber(99L)).thenReturn(Optional.empty());

        // Act
        Book book = mapper.toDomain(dataModel);

        // Assert
        assertNull(book);
    }

    @Test
    @DisplayName("Should map DataModel with multiple authors")
    void testToDomain_WithMultipleAuthors() {
        // Arrange
        Author author2 = new Author("Jane Doe", "Bio2", null);
        author2.setAuthorNumber(2L);
        
        BookSQLDataModel dataModel = new BookSQLDataModel(
            1L, "9782826012092", "Title", "Desc",
            testGenreDataModel, List.of(1L, 2L), null, 1L
        );
        
        when(genreMapper.toModel(testGenreDataModel)).thenReturn(testGenre);
        when(authorRepository.findByAuthorNumber(1L)).thenReturn(Optional.of(testAuthor));
        when(authorRepository.findByAuthorNumber(2L)).thenReturn(Optional.of(author2));

        // Act
        Book book = mapper.toDomain(dataModel);

        // Assert
        assertNotNull(book);
        assertEquals(2, book.getAuthors().size());
        verify(authorRepository, times(1)).findByAuthorNumber(1L);
        verify(authorRepository, times(1)).findByAuthorNumber(2L);
    }

    @Test
    @DisplayName("Should skip missing authors when some are not found")
    void testToDomain_WithSomeMissingAuthors() {
        // Arrange
        BookSQLDataModel dataModel = new BookSQLDataModel(
            1L, "9782826012092", "Title", "Desc",
            testGenreDataModel, List.of(1L, 99L), null, 1L
        );
        
        when(genreMapper.toModel(testGenreDataModel)).thenReturn(testGenre);
        when(authorRepository.findByAuthorNumber(1L)).thenReturn(Optional.of(testAuthor));
        when(authorRepository.findByAuthorNumber(99L)).thenReturn(Optional.empty());

        // Act
        Book book = mapper.toDomain(dataModel);

        // Assert
        assertNotNull(book);
        assertEquals(1, book.getAuthors().size());
        assertEquals(testAuthor, book.getAuthors().get(0));
    }

    @Test
    @DisplayName("Should preserve all data in round-trip conversion")
    void testRoundTripConversion() {
        // Arrange
        when(genreRepo.findByString("Fiction")).thenReturn(Optional.of(testGenreDataModel));
        when(genreMapper.toModel(testGenreDataModel)).thenReturn(testGenre);
        when(authorRepository.findByAuthorNumber(1L)).thenReturn(Optional.of(testAuthor));

        // Act
        BookDataModel dataModel = mapper.toDataModel(testBook);
        Book convertedBook = mapper.toDomain(dataModel);

        // Assert
        assertEquals(testBook.getPk(), convertedBook.getPk());
        assertEquals(testBook.getIsbn(), convertedBook.getIsbn());
        assertEquals(testBook.getTitle().toString(), convertedBook.getTitle().toString());
        assertEquals(testBook.getDescription(), convertedBook.getDescription());
        assertEquals(testBook.getVersion(), convertedBook.getVersion());
    }

    @Test
    @DisplayName("Should handle DataModel with null description")
    void testToDomain_WithNullDescription() {
        // Arrange
        BookSQLDataModel dataModel = new BookSQLDataModel(
            1L, "9782826012092", "Title", null,
            testGenreDataModel, List.of(1L), null, 1L
        );
        
        when(genreMapper.toModel(testGenreDataModel)).thenReturn(testGenre);
        when(authorRepository.findByAuthorNumber(1L)).thenReturn(Optional.of(testAuthor));

        // Act
        Book book = mapper.toDomain(dataModel);

        // Assert
        assertNotNull(book);
        assertNull(book.getDescription());
    }

    @Test
    @DisplayName("Should handle DataModel with null photoURI")
    void testToDomain_WithNullPhoto() {
        // Arrange
        BookSQLDataModel dataModel = new BookSQLDataModel(
            1L, "9782826012092", "Title", "Desc",
            testGenreDataModel, List.of(1L), null, 1L
        );
        
        when(genreMapper.toModel(testGenreDataModel)).thenReturn(testGenre);
        when(authorRepository.findByAuthorNumber(1L)).thenReturn(Optional.of(testAuthor));

        // Act
        Book book = mapper.toDomain(dataModel);

        // Assert
        assertNotNull(book);
        assertNull(book.getPhoto());
    }

    @Test
    @DisplayName("Should handle consecutive mapping operations")
    void testConsecutiveMappings() {
        // Arrange
        Book book1 = new Book("9782826012092", "Book One", "Desc1",
                             testGenre, List.of(testAuthor), null);
        book1.setPk(1L);
        book1.setVersion(1L);
        
        Book book2 = new Book("0134685997", "Book Two", "Desc2",
                             testGenre, List.of(testAuthor), null);
        book2.setPk(2L);
        book2.setVersion(2L);
        
        when(genreRepo.findByString("Fiction")).thenReturn(Optional.of(testGenreDataModel));

        // Act
        BookDataModel dataModel1 = mapper.toDataModel(book1);
        BookDataModel dataModel2 = mapper.toDataModel(book2);

        // Assert
        assertEquals("Book One", dataModel1.getTitle());
        assertEquals("Book Two", dataModel2.getTitle());
        assertEquals(1L, dataModel1.getPk());
        assertEquals(2L, dataModel2.getPk());
    }

    @Test
    @DisplayName("Should handle mixed mapping operations")
    void testMixedMappingOperations() {
        // Arrange
        when(genreRepo.findByString("Fiction")).thenReturn(Optional.of(testGenreDataModel));
        when(genreMapper.toModel(testGenreDataModel)).thenReturn(testGenre);
        when(authorRepository.findByAuthorNumber(1L)).thenReturn(Optional.of(testAuthor));
        
        BookSQLDataModel externalDataModel = new BookSQLDataModel(
            20L, "0134685997", "External", "Desc",
            testGenreDataModel, List.of(1L), null, 3L
        );

        // Act
        BookDataModel dataModel = mapper.toDataModel(testBook);
        Book domainBook = mapper.toDomain(externalDataModel);

        // Assert
        assertEquals(1L, dataModel.getPk());
        assertEquals("Clean Code", dataModel.getTitle());
        assertEquals(20L, domainBook.getPk());
        assertEquals("External", domainBook.getTitle().toString());
    }

    @Test
    @DisplayName("Should handle Book with long title and description")
    void testToDataModel_WithLongStrings() {
        // Arrange
        String longTitle = "A".repeat(100);
        String longDesc = "B".repeat(500);
        
        Book bookWithLongStrings = new Book("9782826012092", longTitle, longDesc,
                                           testGenre, List.of(testAuthor), null);
        bookWithLongStrings.setPk(15L);
        bookWithLongStrings.setVersion(1L);
        
        when(genreRepo.findByString("Fiction")).thenReturn(Optional.of(testGenreDataModel));

        // Act
        BookDataModel dataModel = mapper.toDataModel(bookWithLongStrings);

        // Assert
        assertNotNull(dataModel);
        assertEquals(100, dataModel.getTitle().length());
        assertEquals(500, dataModel.getDescription().length());
    }
}*/