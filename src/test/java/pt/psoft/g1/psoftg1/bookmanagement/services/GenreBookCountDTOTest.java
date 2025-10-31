package pt.psoft.g1.psoftg1.bookmanagement.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorRepository;
import pt.psoft.g1.psoftg1.bookmanagement.repositories.BookRepository;
import pt.psoft.g1.psoftg1.configuration.factories.IdGeneration.IIdGenerationStrategyFactory;
import pt.psoft.g1.psoftg1.genremanagement.repositories.GenreRepository;
import pt.psoft.g1.psoftg1.readermanagement.repositories.ReaderRepository;
import pt.psoft.g1.psoftg1.shared.repositories.PhotoRepository;
import pt.psoft.g1.psoftg1.shared.services.idGeneration.IIdGenerationStrategy;

import static org.junit.jupiter.api.Assertions.*;

class GenreBookCountDTOTest {

    @Mock
    private BookRepository bookRepository;
    @Mock private GenreRepository genreRepository;
    @Mock private AuthorRepository authorRepository;
    @Mock private PhotoRepository photoRepository;
    @Mock private ReaderRepository readerRepository;
    @Mock private IIdGenerationStrategyFactory idGenerationStrategyFactory;
    @Mock private IIdGenerationStrategy idGenerationStrategy;

    @InjectMocks
    private BookServiceImpl service;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void shouldSetAndGetAllFieldsUsingAllArgsConstructor() {
            GenreBookCountDTO dto = new GenreBookCountDTO("Fiction", 42L);

            assertEquals("Fiction", dto.getGenre());
            assertEquals(42L, dto.getBookCount());
        }

        @Test
        void shouldSetAndGetUsingSettersAndGetters() {
            GenreBookCountDTO dto = new GenreBookCountDTO();
            dto.setGenre("Science");
            dto.setBookCount(10L);

            assertEquals("Science", dto.getGenre());
            assertEquals(10L, dto.getBookCount());
        }

        @Test
        void shouldVerifyEqualsAndHashCode() {
            GenreBookCountDTO dto1 = new GenreBookCountDTO("Fantasy", 5L);
            GenreBookCountDTO dto2 = new GenreBookCountDTO("Fantasy", 5L);
            GenreBookCountDTO dto3 = new GenreBookCountDTO("Horror", 7L);

            assertEquals(dto1, dto2);
            assertEquals(dto1.hashCode(), dto2.hashCode());
            assertNotEquals(dto1, dto3);
            assertNotEquals(dto1.hashCode(), dto3.hashCode());
        }

        @Test
        void shouldTestToStringOutput() {
            GenreBookCountDTO dto = new GenreBookCountDTO("Drama", 8L);
            String result = dto.toString();

            assertTrue(result.contains("Drama"));
            assertTrue(result.contains("8"));
        }

        @Test
        void shouldHandleNullGenre() {
            GenreBookCountDTO dto = new GenreBookCountDTO(null, 0L);
            assertNull(dto.getGenre());
            assertEquals(0L, dto.getBookCount());
        }

        @Test
        void shouldNotBeEqualToDifferentTypeOrNull() {
            GenreBookCountDTO dto = new GenreBookCountDTO("Romance", 3L);
            assertNotEquals(dto, null);
            assertNotEquals(dto, "SomeString");
        }
    }
}