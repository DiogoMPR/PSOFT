package pt.psoft.g1.psoftg1.authormanagement.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.bookmanagement.api.BookShortView;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AuthorViewMapperTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        private AuthorViewMapper mapper;

        @BeforeEach
        void setup() {
            MockHttpServletRequest request = new MockHttpServletRequest();
            request.setContextPath("/api");
            RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

            mapper = Mappers.getMapper(AuthorViewMapper.class);
        }

        @Test
        void mapLinks_shouldReturnValidUris() {
            // Arrange
            Author author = new Author("Robert C. Martin", "Software craftsmanship", "photo.jpg");
            author.setAuthorNumber("A100");

            // Act
            Map<String, Object> links = mapper.mapLinks(author);

            // Assert
            assertNotNull(links);
            assertTrue(links.containsKey("author"));
            assertTrue(links.containsKey("booksByAuthor"));
            assertTrue(links.containsKey("photo"));

            String authorLink = links.get("author").toString();
            String booksLink = links.get("booksByAuthor").toString();
            String photoLink = links.get("photo").toString();

            assertTrue(authorLink.endsWith("/api/authors/A100"));
            assertTrue(booksLink.endsWith("/api/authors/A100/books"));
            assertTrue(photoLink.endsWith("/api/authors/A100/photo"));
        }

        @Test
        void generatePhotoUrl_shouldReturnCorrectPhotoPath() {
            // Arrange
            Author author = new Author("Martin Fowler", "Refactoring expert", "photo.png");
            author.setAuthorNumber("B200");

            // Act
            String url = mapper.generatePhotoUrl(author);

            // Assert
            assertNotNull(url);
            assertTrue(url.endsWith("/api/authors/B200/photo"));
        }

        @Test
        void mapShortBookLink_shouldReturnBookUrl() {
            // Arrange
            Genre genre = new Genre("Software Engineering");
            Author author = new Author("Kent Beck", "TDD pioneer", "photo.png");
            // Use valid ISBN-13 (must start with 978 or 979)
            Book book = new Book("9781234567897", "TDD by Example", "Great book", genre, List.of(author), "photo.jpg");

            // Act
            String result = mapper.mapShortBookLink(book);

            // Assert
            assertNotNull(result);
            assertTrue(result.endsWith("/api/books/9781234567897"));
        }

        @Test
        void toBookShortView_shouldMapBookCorrectly() {
            // Arrange
            Genre genre = new Genre("Software Design");
            Author author = new Author("Robert Martin", "Clean Code author", "photo.png");
            Book book = new Book("9780132350884", "Clean Code",
                    "A handbook of agile software craftsmanship", genre, List.of(author), "photo.jpg");

            // Act
            BookShortView view = mapper.toBookShortView(book);

            // Assert
            assertNotNull(view);
            assertEquals("Clean Code", view.getTitle());
            assertEquals("9780132350884", view.getIsbn());
            assertNotNull(view.get_links());
            assertTrue(view.get_links().contains("/api/books/9780132350884"));
        }

        @Test
        void toCoAuthorView_shouldMapAuthorAndBooksCorrectly() {
            // Arrange
            Author author = new Author("Robert Martin", "Clean Coder", "photo.png");
            author.setAuthorNumber("A1");
            Genre genre = new Genre("Software Engineering");
            Book book = new Book("9780134494166", "Clean Architecture",
                    "A guide to software structure", genre, List.of(author), "photo.jpg");

            // Act
            CoAuthorView view = mapper.toCoAuthorView(author, List.of(book));

            // Assert
            assertNotNull(view);
            assertEquals("Robert Martin", view.getName());
            assertNotNull(view.getBooks());
            assertEquals(1, view.getBooks().size());
            assertTrue(view.getBooks().get(0).get_links().contains("/api/books/9780134494166"));
            assertNotNull(view.get_links());
            assertTrue(view.get_links().containsKey("author"));
        }

        @Test
        void toAuthorCoAuthorBooksView_shouldMapAllFields() {
            // Arrange
            Author author = new Author("Martin Fowler", "Refactoring Guru", "photo.png");
            author.setAuthorNumber("A200");

            CoAuthorView coAuthorView = new CoAuthorView("Kent Beck",
                    Map.of("self", "/api/authors/A300"), List.of());
            List<CoAuthorView> coAuthors = List.of(coAuthorView);

            // Act
            AuthorCoAuthorBooksView result = mapper.toAuthorCoAuthorBooksView(author, coAuthors);

            // Assert
            assertNotNull(result);
            assertNotNull(result.getAuthor());
            assertEquals("Martin Fowler", result.getAuthor().getName());
            assertEquals(1, result.getCoauthors().size());
            assertEquals("Kent Beck", result.getCoauthors().get(0).getName());
        }
    }
}