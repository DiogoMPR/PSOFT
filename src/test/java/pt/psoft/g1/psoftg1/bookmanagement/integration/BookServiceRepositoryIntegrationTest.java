/*
 * Teste de integração do BookService + BookRepository (mockado).
 *
 * Este teste cobre:
 * - Criação de livro com dados válidos
 * - Erro ao tentar criar livro com ISBN já existente
 * - Consulta de livro existente e inexistente
 * - Pesquisa por título (lista)
 *
 * Verifica o fluxo de lógica de negócio entre Service e Repository.
 */
package pt.psoft.g1.psoftg1.bookmanagement.integration;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.beans.factory.annotation.Autowired;
import pt.psoft.g1.psoftg1.bookmanagement.services.BookService;
import pt.psoft.g1.psoftg1.bookmanagement.services.CreateBookRequest;
import pt.psoft.g1.psoftg1.bookmanagement.repositories.BookRepository;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class BookServiceRepositoryIntegrationTest {

    @Autowired
    private BookService bookService;

    @MockBean
    private BookRepository bookRepository;

    @MockBean
    private pt.psoft.g1.psoftg1.genremanagement.repositories.GenreRepository genreRepository;

    @MockBean
    private pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorRepository authorRepository;

    @Test
    void shouldCreateBookSuccessfully() {
        CreateBookRequest req = new CreateBookRequest();
        req.setTitle("The Hobbit");
        req.setGenre("Fantasy");
        req.setAuthors(List.of("A1"));
        Mockito.when(bookRepository.findByIsbn("9783161484100")).thenReturn(Optional.empty());
        Mockito.when(genreRepository.findByString("Fantasy")).thenReturn(Optional.of(new Genre("Fantasy")));
        Mockito.when(authorRepository.findByAuthorNumber("A1")).thenReturn(Optional.of(new Author("Tolkien", "Fantasy", null)));
        Mockito.when(bookRepository.save(Mockito.any())).thenAnswer(inv -> inv.getArgument(0));

        Book result = bookService.create(req, "9783161484100");

        assertEquals("The Hobbit", result.getTitle().toString());
        assertEquals("9783161484100", result.getIsbn());
        Mockito.verify(bookRepository, Mockito.times(1)).save(Mockito.any());
    }

    @Test
    void shouldThrowConflictWhenBookExists() {
        CreateBookRequest req = new CreateBookRequest();
        req.setTitle("The Hobbit");
        req.setGenre("Fantasy");
        req.setAuthors(List.of("A1"));
        Mockito.when(bookRepository.findByIsbn("9783161484100")).thenReturn(Optional.of(
            new Book(
                "9783161484100",
                "dummy-title",
                "dummy-desc",
                new Genre("dummy-genre"),
                List.of(new Author("dummy", "dummy", null)),
                null
            )
        ));

        assertThrows(Exception.class, () -> bookService.create(req, "9783161484100"));
        Mockito.verify(bookRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    void shouldFindBookByIsbn() {
        Book book = new Book(
            "9783161484100",
            "The Hobbit",
            "A journey",
            new Genre("Fantasy"),
            List.of(new Author("Tolkien", "Fantasy", null)), // Corrigido: pelo menos um autor
            null
        );
        Mockito.when(bookRepository.findByIsbn("9783161484100")).thenReturn(Optional.of(book));

        Book found = bookService.findByIsbn("9783161484100");

        assertEquals("The Hobbit", found.getTitle().toString());
        Mockito.verify(bookRepository, Mockito.times(1)).findByIsbn("9783161484100");
    }

    @Test
    void shouldReturnEmptyWhenBookNotFound() {
        Mockito.when(bookRepository.findByIsbn("9999999999")).thenReturn(Optional.empty());

        assertThrows(Exception.class, () -> bookService.findByIsbn("9999999999"));
    }

    @Test
    void shouldSearchBooksByTitle() {
        Book b1 = new Book(
            "9783161484100",
            "The Hobbit",
            "A journey",
            new Genre("Fantasy"),
            List.of(new Author("Tolkien", "Fantasy", null)), // Corrigido
            null
        );
        Book b2 = new Book(
            "9780306406157", // ISBN-13 válido
            "The Hobbit Returns",
            "Another journey",
            new Genre("Fantasy"),
            List.of(new Author("Tolkien", "Fantasy", null)),
            null
        );

        Mockito.when(bookRepository.findByTitle("The Hobbit")).thenReturn(List.of(b1, b2));

        List<Book> result = bookService.findByTitle("The Hobbit");

        assertEquals(2, result.size());
        Mockito.verify(bookRepository, Mockito.times(1)).findByTitle("The Hobbit");
    }
}
