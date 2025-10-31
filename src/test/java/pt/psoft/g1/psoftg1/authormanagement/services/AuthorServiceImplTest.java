package pt.psoft.g1.psoftg1.authormanagement.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import pt.psoft.g1.psoftg1.authormanagement.api.AuthorLendingView;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorRepository;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.bookmanagement.repositories.BookRepository;
import pt.psoft.g1.psoftg1.configuration.factories.IdGeneration.IIdGenerationStrategyFactory;
import pt.psoft.g1.psoftg1.exceptions.NotFoundException;
import pt.psoft.g1.psoftg1.shared.repositories.PhotoRepository;
import pt.psoft.g1.psoftg1.shared.services.idGeneration.IIdGenerationStrategy;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthorServiceImplTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        private AuthorRepository authorRepository;
        private BookRepository bookRepository;
        private AuthorMapper mapper;
        private PhotoRepository photoRepository;
        private IIdGenerationStrategyFactory idGenerationStrategyFactory;
        private IIdGenerationStrategy idGenerationStrategy;

        private AuthorServiceImpl service;

        @BeforeEach
        void setup() {
            authorRepository = mock(AuthorRepository.class);
            bookRepository = mock(BookRepository.class);
            mapper = mock(AuthorMapper.class);
            photoRepository = mock(PhotoRepository.class);
            idGenerationStrategyFactory = mock(IIdGenerationStrategyFactory.class);
            idGenerationStrategy = mock(IIdGenerationStrategy.class);

            when(idGenerationStrategyFactory.createStrategy()).thenReturn(idGenerationStrategy);
            when(idGenerationStrategy.generateId()).thenReturn("A100");

            service = new AuthorServiceImpl(authorRepository, bookRepository, mapper, photoRepository, idGenerationStrategyFactory);
        }

        @Test
        void findAll_shouldDelegateToRepository() {
            service.findAll();
            verify(authorRepository).findAll();
        }

        @Test
        void findByAuthorNumber_shouldReturnAuthorIfExists() {
            Author author = new Author("Kent Beck", "TDD", "photo.png");
            when(authorRepository.findByAuthorNumber("A1")).thenReturn(Optional.of(author));

            Optional<Author> result = service.findByAuthorNumber("A1");

            assertTrue(result.isPresent());
            assertEquals("Kent Beck", result.get().getName());
        }

        @Test
        void findByAuthorNumber_shouldReturnEmptyIfNotFound() {
            when(authorRepository.findByAuthorNumber("A1")).thenReturn(Optional.empty());
            assertTrue(service.findByAuthorNumber("A1").isEmpty());
        }

        @Test
        void findByName_shouldCallRepositorySearch() {
            service.findByName("Martin");
            verify(authorRepository).searchByNameNameStartsWith("Martin");
        }

        @Test
        void create_shouldAssignGeneratedIdAndVersion() {
            CreateAuthorRequest request = new CreateAuthorRequest();
            Author mappedAuthor = new Author("Robert Martin", "Clean Code", null);
            when(mapper.create(request)).thenReturn(mappedAuthor);
            when(authorRepository.save(any(Author.class))).thenAnswer(inv -> inv.getArgument(0));

            Author result = service.create(request);

            assertNotNull(result);
            assertEquals("A100", result.getAuthorNumber());
            assertEquals(1L, result.getVersion());
            verify(authorRepository).save(mappedAuthor);
        }

        @Test
        void partialUpdate_shouldThrowWhenAuthorNotFound() {
            when(authorRepository.findByAuthorNumber("A1")).thenReturn(Optional.empty());
            UpdateAuthorRequest request = new UpdateAuthorRequest();
            assertThrows(NotFoundException.class, () -> service.partialUpdate("A1", request, 1L));
        }

        @Test
        void partialUpdate_shouldApplyPatchAndSaveAuthor() {
            Author existing = new Author("Old Name", "Old Bio", "old.png");
            existing.setVersion(1L);
            when(authorRepository.findByAuthorNumber("A1")).thenReturn(Optional.of(existing));
            when(authorRepository.save(existing)).thenReturn(existing);
            UpdateAuthorRequest request = new UpdateAuthorRequest();
            request.setName("New Name");
            request.setBio("New Bio");

            Author updated = service.partialUpdate("A1", request, 1L);

            assertNotNull(updated);
            assertEquals("New Name", updated.getName());
            verify(authorRepository).save(existing);
        }

        @Test
        void findTopAuthorByLendings_shouldReturnListOfTopAuthors() {
            AuthorLendingView view = new AuthorLendingView("Martin Fowler", 10L);
            when(authorRepository.findTopAuthorByLendings(any(Pageable.class)))
                    .thenReturn(new PageImpl<>(List.of(view)));

            List<AuthorLendingView> result = service.findTopAuthorByLendings();

            assertEquals(1, result.size());
            assertEquals("Martin Fowler", result.get(0).getAuthorName());
            verify(authorRepository).findTopAuthorByLendings(PageRequest.of(0,5));
        }

        @Test
        void findBooksByAuthorNumber_shouldReturnBooks() {
            Book book = mock(Book.class);
            when(bookRepository.findBooksByAuthorNumber("A1")).thenReturn(List.of(book));

            List<Book> result = service.findBooksByAuthorNumber("A1");

            assertEquals(1, result.size());
            verify(bookRepository).findBooksByAuthorNumber("A1");
        }

        @Test
        void findCoAuthorsByAuthorNumber_shouldReturnList() {
            Author coAuthor = new Author("CoAuthor", "Bio", null);
            when(authorRepository.findCoAuthorsByAuthorNumber("A1")).thenReturn(List.of(coAuthor));

            List<Author> result = service.findCoAuthorsByAuthorNumber("A1");

            assertEquals(1, result.size());
            verify(authorRepository).findCoAuthorsByAuthorNumber("A1");
        }

        @Test
        void removeAuthorPhoto_shouldDeleteFileAndSaveUpdatedAuthor() {
            Author author = new Author("Robert Martin", "Clean Code", "photo.png");
            author.setAuthorNumber("A1");
            author.setVersion(1L);
            when(authorRepository.findByAuthorNumber("A1")).thenReturn(Optional.of(author));
            when(authorRepository.save(author)).thenReturn(author);

            Optional<Author> result = service.removeAuthorPhoto("A1", 1L);

            assertTrue(result.isPresent());
            verify(photoRepository).deleteByPhotoFile("photo.png");
            verify(authorRepository).save(author);
        }

        @Test
        void removeAuthorPhoto_shouldThrowWhenAuthorNotFound() {
            when(authorRepository.findByAuthorNumber("A1")).thenReturn(Optional.empty());
            assertThrows(NotFoundException.class, () -> service.removeAuthorPhoto("A1", 1L));
        }
    }
}