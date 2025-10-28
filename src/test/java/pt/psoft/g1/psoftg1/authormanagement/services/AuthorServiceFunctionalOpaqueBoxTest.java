package pt.psoft.g1.psoftg1.authormanagement.services;

// Functional Opaque-Box Tests - SUT = AuthorService interface

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorRepository;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.bookmanagement.repositories.BookRepository;
import pt.psoft.g1.psoftg1.exceptions.NotFoundException;
import pt.psoft.g1.psoftg1.shared.repositories.PhotoRepository;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Functional Opaque-Box Tests
 * SUT: AuthorService (interface pública)
 * Testa o comportamento externo sem conhecer a implementação interna
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AuthorService - Opaque-Box Tests")
class AuthorServiceOpaqueBoxTest {

    @Mock
    private AuthorRepository authorRepository;

    @Mock
    private BookRepository bookRepository;

    @Mock
    private AuthorMapper authorMapper;

    @Mock
    private PhotoRepository photoRepository;

    @InjectMocks
    private AuthorServiceImpl authorService;

    private Author validAuthor;
    private CreateAuthorRequest createRequest;
    private UpdateAuthorRequest updateRequest;

    @BeforeEach
    void setUp() {
        validAuthor = new Author("John Doe", "Biography of John", null);
        validAuthor.setAuthorNumber("FGHJKFSDF");
        validAuthor.setVersion(1L);

        createRequest = new CreateAuthorRequest();
        createRequest.setName("John Doe");
        createRequest.setBio("Biography of John");

        updateRequest = new UpdateAuthorRequest();
        updateRequest.setName("John Updated");
        updateRequest.setBio("Updated biography");
    }

    /*
    @Test
    @DisplayName("Should create author successfully with valid data")
    void testCreateAuthor_Success() {
        when(authorMapper.create(any(CreateAuthorRequest.class))).thenReturn(validAuthor);
        when(authorRepository.save(any(Author.class))).thenReturn(validAuthor);

        Author result = authorService.create(createRequest);

        assertNotNull(result);
        assertEquals("John Doe", result.getName());
        verify(authorRepository, times(1)).save(any(Author.class));
    }


    @Test
    @DisplayName("Should find author by number when exists")
    void testFindByAuthorNumber_Found() {
        when(authorRepository.findByAuthorNumber("FGHJKFSDF")).thenReturn(Optional.of(validAuthor));

        Optional<Author> result = authorService.findByAuthorNumber("FGHJKFSDF");

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getAuthorNumber());
        assertEquals("John Doe", result.get().getName());
    }


    @Test
    @DisplayName("Should return empty when author not found")
    void testFindByAuthorNumber_NotFound() {
        when(authorRepository.findByAuthorNumber("FGHJKFSDF")).thenReturn(Optional.empty());

        Optional<Author> result = authorService.findByAuthorNumber("FGHJKFSDF");

        assertFalse(result.isPresent());
    }

    @Test
    @DisplayName("Should find authors by name prefix")
    void testFindByName_Success() {
        List<Author> authors = Arrays.asList(validAuthor);
        when(authorRepository.searchByNameNameStartsWith("John")).thenReturn(authors);

        List<Author> result = authorService.findByName("John");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).getName().startsWith("John"));
    }

    @Test
    @DisplayName("Should return empty list when no authors match name")
    void testFindByName_NotFound() {
        when(authorRepository.searchByNameNameStartsWith("NonExistent")).thenReturn(Collections.emptyList());

        List<Author> result = authorService.findByName("NonExistent");

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should update author successfully")
    void testPartialUpdate_Success() {
        when(authorRepository.findByAuthorNumber("FGHJKFSDF")).thenReturn(Optional.of(validAuthor));
        when(authorRepository.save(any(Author.class))).thenReturn(validAuthor);

        Author result = authorService.partialUpdate("FGHJKFSDF", updateRequest, 1L);

        assertNotNull(result);
        verify(authorRepository, times(1)).save(any(Author.class));
    }

    @Test
    @DisplayName("Should throw NotFoundException when updating non-existent author")
    void testPartialUpdate_NotFound() {
        when(authorRepository.findByAuthorNumber("FGHJKFSDF")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, 
            () -> authorService.partialUpdate("FGHJKFSDF", updateRequest, 1L));
    }

    @Test
    @DisplayName("Should find all authors")
    void testFindAll_Success() {
        List<Author> authors = Arrays.asList(validAuthor);
        when(authorRepository.findAll()).thenReturn(authors);

        Iterable<Author> result = authorService.findAll();

        assertNotNull(result);
        assertTrue(result.iterator().hasNext());
    }

    @Test
    @DisplayName("Should find books by author number")
    void testFindBooksByAuthorNumber_Success() {
        Book book1 = mock(Book.class);
        Book book2 = mock(Book.class);
        List<Book> books = Arrays.asList(book1, book2);
        when(bookRepository.findBooksByAuthorNumber("FGHJKFSDF")).thenReturn(books);

        List<Book> result = authorService.findBooksByAuthorNumber("FGHJKFSDF");

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(bookRepository, times(1)).findBooksByAuthorNumber("FGHJKFSDF");
    }

    @Test
    @DisplayName("Should return empty list when author has no books")
    void testFindBooksByAuthorNumber_NoBooks() {
        when(bookRepository.findBooksByAuthorNumber("FGHJKFSDF")).thenReturn(Collections.emptyList());

        List<Book> result = authorService.findBooksByAuthorNumber("FGHJKFSDF");

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should find co-authors by author number")
    void testFindCoAuthorsByAuthorNumber_Success() {
        Author coAuthor1 = new Author("Jane Doe", "Bio", null);
        Author coAuthor2 = new Author("Bob Smith", "Bio", null);
        List<Author> coAuthors = Arrays.asList(coAuthor1, coAuthor2);
        when(authorRepository.findCoAuthorsByAuthorNumber("FGHJKFSDF")).thenReturn(coAuthors);

        List<Author> result = authorService.findCoAuthorsByAuthorNumber("FGHJKFSDF");

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(authorRepository, times(1)).findCoAuthorsByAuthorNumber("FGHJKFSDF");
    }

    @Test
    @DisplayName("Should remove author photo successfully")
    void testRemoveAuthorPhoto_Success() {
        validAuthor.setPhoto("photo.jpg");
        when(authorRepository.findByAuthorNumber("FGHJKFSDF")).thenReturn(Optional.of(validAuthor));
        when(authorRepository.save(any(Author.class))).thenReturn(validAuthor);

        Optional<Author> result = authorService.removeAuthorPhoto("FGHJKFSDF", 1L);

        assertTrue(result.isPresent());
        verify(photoRepository, times(1)).deleteByPhotoFile("photo.jpg");
        verify(authorRepository, times(1)).save(any(Author.class));
    }

    @Test
    @DisplayName("Should throw NotFoundException when removing photo from non-existent author")
    void testRemoveAuthorPhoto_NotFound() {
        when(authorRepository.findByAuthorNumber("FGHJKFSDF")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, 
            () -> authorService.removeAuthorPhoto("FGHJKFSDF", 1L));
        
        verify(photoRepository, never()).deleteByPhotoFile(any());
    }

    @Test
    @DisplayName("Should handle null photo when creating author")
    void testCreateAuthor_WithNullPhoto() {
        createRequest.setPhoto(null);
        createRequest.setPhotoURI(null);
        when(authorMapper.create(any(CreateAuthorRequest.class))).thenReturn(validAuthor);
        when(authorRepository.save(any(Author.class))).thenReturn(validAuthor);

        Author result = authorService.create(createRequest);

        assertNotNull(result);
        assertNull(createRequest.getPhotoURI());
    }

     */
}
