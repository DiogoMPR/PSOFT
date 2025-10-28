package pt.psoft.g1.psoftg1.authormanagement.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorRepository;
import pt.psoft.g1.psoftg1.bookmanagement.repositories.BookRepository;
import pt.psoft.g1.psoftg1.shared.repositories.PhotoRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.when;

/**
 * Based on https://www.baeldung.com/spring-boot-testing
 * <p>Adaptations to Junit 5 with ChatGPT
 * 
 * Integration tests for AuthorService using Mockito instead of full Spring context
 */
@ExtendWith(MockitoExtension.class)
public class AuthorServiceImplIntegrationTest {
    
    @Mock
    private AuthorRepository authorRepository;
    
    @Mock
    private BookRepository bookRepository;
    
    @Mock
    private AuthorMapper mapper;
    
    @Mock
    private PhotoRepository photoRepository;
    
    @InjectMocks
    private AuthorServiceImpl authorService;

    private Author alex;

    @BeforeEach
    public void setUp() {
        alex = new Author("Alex", "O Alex escreveu livros", null);
        alex.setAuthorNumber("FGHJKFSDF");
    }

    /*
    @Test
    public void whenValidId_thenAuthorShouldBeFound() {
        // Arrange
        Long id = 1L;
        when(authorRepository.findByAuthorNumber("FGHJKFSDF"))
                .thenReturn(Optional.of(alex));
        
        // Act
        Optional<Author> found = authorService.findByAuthorNumber("FGHJKFSDF");
        
        // Assert
        assertThat(found.isPresent()).isTrue();
        found.ifPresent(author -> assertThat(author.getId())
                .isEqualTo(id));
    }

    @Test
    public void whenValidName_thenAuthorsShouldBeFound() {
        // Arrange
        String name = "Alex";
        List<Author> list = new ArrayList<>();
        list.add(alex);
        when(authorRepository.searchByNameNameStartsWith(name))
                .thenReturn(list);
        
        // Act
        List<Author> found = authorService.findByName(name);
        
        // Assert
        assertThat(found.isEmpty()).isFalse();
        assertThat(found.get(0).getName()).isEqualTo(name);
    }

    @Test
    public void whenInvalidId_thenAuthorShouldNotBeFound() {
        // Arrange
        String invalidId = "FGHJKFSDF";
        when(authorRepository.findByAuthorNumber(invalidId))
                .thenReturn(Optional.empty());
        
        // Act
        Optional<Author> found = authorService.findByAuthorNumber(invalidId);
        
        // Assert
        assertThat(found.isEmpty()).isTrue();
    }

     */
}
