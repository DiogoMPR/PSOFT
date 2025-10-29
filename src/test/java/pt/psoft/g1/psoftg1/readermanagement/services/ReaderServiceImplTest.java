package pt.psoft.g1.psoftg1.readermanagement.services;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import pt.psoft.g1.psoftg1.exceptions.ConflictException;
import pt.psoft.g1.psoftg1.exceptions.NotFoundException;
import pt.psoft.g1.psoftg1.genremanagement.repositories.GenreRepository;
import pt.psoft.g1.psoftg1.readermanagement.model.ReaderDetails;
import pt.psoft.g1.psoftg1.readermanagement.repositories.ReaderRepository;
import pt.psoft.g1.psoftg1.shared.model.ForbiddenName;
import pt.psoft.g1.psoftg1.shared.repositories.ForbiddenNameRepository;
import pt.psoft.g1.psoftg1.shared.repositories.PhotoRepository;
import pt.psoft.g1.psoftg1.usermanagement.model.Reader;
import pt.psoft.g1.psoftg1.usermanagement.model.Role;
import pt.psoft.g1.psoftg1.usermanagement.repositories.UserRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Opaque-box tests for {@link ReaderServiceImpl}.
 *
 * These tests focus on external behavior, ensuring methods throw correct exceptions or return expected results
 * for given valid/invalid inputs, without testing internal logic details.
 */
class ReaderServiceImplTest {

    @Mock
    private ReaderRepository readerRepo;
    @Mock
    private UserRepository userRepo;
    @Mock
    private ReaderMapper readerMapper;
    @Mock
    private GenreRepository genreRepo;
    @Mock
    private ForbiddenNameRepository forbiddenNameRepository;
    @Mock
    private PhotoRepository photoRepository;

    @InjectMocks
    private ReaderServiceImpl service;

    private AutoCloseable closeable;

    @BeforeEach
    void setup() {
        closeable = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void tearDown() throws Exception {
        closeable.close();
    }

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {
        @Test
        void create_ShouldThrowConflict_WhenUsernameExists() {
            CreateReaderRequest req = new CreateReaderRequest();
            req.setUsername("john@example.com");
            req.setPassword("Password123!");
            req.setFullName("John Doe");
            req.setBirthDate("2000-01-01");
            req.setPhoneNumber("123456789");

            when(userRepo.findByUsername("john@example.com")).thenReturn(Optional.of(new Reader("john@example.com", "Password123!")));

            assertThrows(ConflictException.class, () -> service.create(req, null));
        }

        @Test
        void findTopByGenre_ShouldThrow_WhenStartAfterEnd() {
            LocalDate start = LocalDate.of(2025, 10, 5);
            LocalDate end = LocalDate.of(2025, 9, 5);

            assertThrows(IllegalArgumentException.class,
                    () -> service.findTopByGenre("Horror", start, end));
        }

        @Test
        void findTopReaders_ShouldThrow_WhenMinTopLessThan1() {
            assertThrows(IllegalArgumentException.class, () -> service.findTopReaders(0));
        }

        @Test
        void findTopReaders_ShouldReturnReaderList() {
            ReaderDetails rd = mock(ReaderDetails.class);
            when(readerRepo.findTopReaders(any(Pageable.class)))
                    .thenReturn(new PageImpl<>(List.of(rd)));

            List<ReaderDetails> result = service.findTopReaders(3);
            assertEquals(1, result.size());
        }

        @Test
        void removeReaderPhoto_ShouldThrow_WhenReaderNotFound() {
            when(readerRepo.findByReaderNumber("R001")).thenReturn(Optional.empty());
            assertThrows(NotFoundException.class, () -> service.removeReaderPhoto("R001", 1L));
        }

        @Test
        void searchReaders_ShouldThrow_WhenNoResultsFound() {
            pt.psoft.g1.psoftg1.shared.services.Page page = new pt.psoft.g1.psoftg1.shared.services.Page(1, 10);
            SearchReadersQuery query = new SearchReadersQuery("", "", "");

            when(readerRepo.searchReaderDetails(any(), any())).thenReturn(List.of());

            assertThrows(NotFoundException.class, () -> service.searchReaders(page, query));
        }

        @Test
        void findByReaderNumber_ShouldReturnOptionalValue() {
            ReaderDetails details = mock(ReaderDetails.class);
            when(readerRepo.findByReaderNumber("R001")).thenReturn(Optional.of(details));

            Optional<ReaderDetails> result = service.findByReaderNumber("R001");

            assertTrue(result.isPresent());
            assertEquals(details, result.get());
        }

        @Test
        void findByUsername_ShouldReturnEmptyOptional_WhenNotFound() {
            when(readerRepo.findByUsername("unknown")).thenReturn(Optional.empty());
            Optional<ReaderDetails> result = service.findByUsername("unknown");

            assertTrue(result.isEmpty());
        }
    }
}