package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.mappers.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookRedisDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.bookmanagement.repositories.BookDataModel;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Functional Opaque-Box Tests
 * SUT: BookRedisMapper (isolado)
 */
/*@DisplayName("BookRedisMapper - Opaque-Box Tests")
class BookRedisMapperTest {

    private BookRedisMapper mapper;
    private Genre testGenre;
    private Author testAuthor;
    private Book testBook;

    @BeforeEach
    void setUp() {
        mapper = new BookRedisMapper();
        
        testGenre = new Genre("Fiction");
        testAuthor = new Author("John Doe", "Bio", null);
        testAuthor.setAuthorNumber(1L);
        
        testBook = new Book("9782826012092", "Clean Code", "Description",
                          testGenre, List.of(testAuthor), null);
        testBook.setPk(1L);
        testBook.setVersion(1L);
    }

    // ==================== TO DATA MODEL ====================

    @Test
    @DisplayName("Should map Book to Redis DataModel with all fields")
    void testToDataModel_WithAllFields() {
        // Act
        BookDataModel dataModel = mapper.toDataModel(testBook);

        // Assert
        assertNotNull(dataModel);
        assertInstanceOf(BookRedisDataModel.class, dataModel);
        assertEquals(1L, dataModel.getPk());
        assertEquals("9782826012092", dataModel.getIsbn());
        assertEquals("Clean Code", dataModel.getTitle());
        assertEquals("Description", dataModel.getDescription());
        assertEquals(List.of(1L), dataModel.getAuthorNumbers());
        assertEquals(1L, dataModel.getVersion());
    }

    @Test
    @DisplayName("Should map Book with null photo to Redis DataModel")
    void testToDataModel_WithNullPhoto() {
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
    }

    @Test
    @DisplayName("Should map Book with multiple authors")
    void testToDataModel_WithMultipleAuthors() {
        // Arrange
        Author author2 = new Author("Jane Doe", "Bio2", null);
        author2.setAuthorNumber(2L);
        
        Book bookWithMultipleAuthors = new Book("9782826012092", "Title", "Desc",
                                               testGenre, List.of(testAuthor, author2), null);
        bookWithMultipleAuthors.setPk(1L);
        bookWithMultipleAuthors.setVersion(1L);

        // Act
        BookDataModel dataModel = mapper.toDataModel(bookWithMultipleAuthors);

        // Assert
        assertNotNull(dataModel);
        assertEquals(List.of(1L, 2L), dataModel.getAuthorNumbers());
    }

    @Test
    @DisplayName("Should map Book with minimum valid data")
    void testToDataModel_WithMinimumValidData() {
        // Arrange
        Book minimalBook = new Book("0134685997", "T", "D",
                                   testGenre, List.of(testAuthor), null);
        minimalBook.setPk(1L);
        minimalBook.setVersion(1L);

        // Act
        BookDataModel dataModel = mapper.toDataModel(minimalBook);

        // Assert
        assertNotNull(dataModel);
        assertEquals("T", dataModel.getTitle());
        assertEquals("D", dataModel.getDescription());
    }

    @Test
    @DisplayName("Should handle Book with long title and description")
    void testToDataModel_WithLongStrings() {
        // Arrange
        String longTitle = "A".repeat(128);
        String longDesc = "B".repeat(4096);
        
        Book bookWithLongStrings = new Book("9782826012092", longTitle, longDesc,
                                           testGenre, List.of(testAuthor), null);
        bookWithLongStrings.setPk(1L);
        bookWithLongStrings.setVersion(1L);

        // Act
        BookDataModel dataModel = mapper.toDataModel(bookWithLongStrings);

        // Assert
        assertNotNull(dataModel);
        assertEquals(128, dataModel.getTitle().length());
        assertEquals(4096, dataModel.getDescription().length());
    }

    @Test
    @DisplayName("Should map genre to string representation")
    void testToDataModel_GenreConversion() {
        // Act
        BookDataModel dataModel = mapper.toDataModel(testBook);

        // Assert
        assertNotNull(dataModel);
        assertEquals("Fiction", dataModel.getGenre().getGenre());
    }

    @Test
    @DisplayName("Should handle Book with special characters in title")
    void testToDataModel_WithSpecialCharacters() {
        // Arrange
        Book bookWithSpecialChars = new Book("9782826012092", "Título com ç & ã", "Desc",
                                            testGenre, List.of(testAuthor), null);
        bookWithSpecialChars.setPk(1L);
        bookWithSpecialChars.setVersion(1L);

        // Act
        BookDataModel dataModel = mapper.toDataModel(bookWithSpecialChars);

        // Assert
        assertNotNull(dataModel);
        assertTrue(dataModel.getTitle().contains("ç"));
        assertTrue(dataModel.getTitle().contains("ã"));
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

        // Act
        BookDataModel dataModel1 = mapper.toDataModel(book1);
        BookDataModel dataModel2 = mapper.toDataModel(book2);

        // Assert
        assertEquals("Book One", dataModel1.getTitle());
        assertEquals("Book Two", dataModel2.getTitle());
        assertEquals(1L, dataModel1.getPk());
        assertEquals(2L, dataModel2.getPk());
    }

    // ==================== TO DOMAIN ====================

    @Test
    @DisplayName("Should throw UnsupportedOperationException when calling toDomain")
    void testToDomain_ThrowsException() {
        // Arrange
        BookRedisDataModel dataModel = mock(BookRedisDataModel.class);

        // Act & Assert
        assertThrows(UnsupportedOperationException.class,
            () -> mapper.toDomain(dataModel));
    }

    @Test
    @DisplayName("Should throw UnsupportedOperationException even with null DataModel")
    void testToDomain_WithNullDataModel() {
        // Act & Assert
        assertThrows(UnsupportedOperationException.class,
            () -> mapper.toDomain(null));
    }

    @Test
    @DisplayName("Should handle Book with null description")
    void testToDataModel_WithNullDescription() {
        // Arrange
        Book bookWithNullDesc = new Book("9782826012092", "Title", null,
                                        testGenre, List.of(testAuthor), null);
        bookWithNullDesc.setPk(1L);
        bookWithNullDesc.setVersion(1L);

        // Act
        BookDataModel dataModel = mapper.toDataModel(bookWithNullDesc);

        // Assert
        assertNotNull(dataModel);
        assertNull(dataModel.getDescription());
    }
}*/