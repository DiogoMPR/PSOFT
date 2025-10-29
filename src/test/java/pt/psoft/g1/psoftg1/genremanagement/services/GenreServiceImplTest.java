package pt.psoft.g1.psoftg1.genremanagement.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import pt.psoft.g1.psoftg1.bookmanagement.services.GenreBookCountDTO;
import pt.psoft.g1.psoftg1.exceptions.NotFoundException;
import pt.psoft.g1.psoftg1.genremanagement.repositories.GenreRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;


/**
 * Unit tests for {@link GenreServiceImpl}.
 *
 * <p>These are opaque-box tests, which verify the external behavior of the class without inspecting internal implementation details.</p>
 */
class GenreServiceImplTest {

    @Mock
    private GenreRepository genreRepository;

    @InjectMocks
    private GenreServiceImpl genreService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Verifies that findTopGenreByBooks() returns the top 5 genres.
         */
        @Test
        void shouldReturnTopFiveGenresByBooks() {
            List<GenreBookCountDTO> mockContent = List.of(new GenreBookCountDTO(), new GenreBookCountDTO());
            Page<GenreBookCountDTO> mockPage = new PageImpl<>(mockContent);

            when(genreRepository.findTop5GenreByBookCount(any(PageRequest.class))).thenReturn(mockPage);

            List<GenreBookCountDTO> result = genreService.findTopGenreByBooks();

            assertEquals(mockContent.size(), result.size(), "Should return the correct number of genres");
        }

        /**
         * Verifies that getLendingsPerMonthLastYearByGenre() returns data from repository.
         */
        @Test
        void shouldReturnLendingsPerMonthLastYearByGenre() {
            List<GenreLendingsPerMonthDTO> expected = List.of(new GenreLendingsPerMonthDTO(2024, 10, List.of()));
            when(genreRepository.getLendingsPerMonthLastYearByGenre()).thenReturn(expected);

            List<GenreLendingsPerMonthDTO> result = genreService.getLendingsPerMonthLastYearByGenre();

            assertEquals(expected, result, "Returned list should match repository data");
        }


        /**
         * Verifies that getLendingsAverageDurationPerMonth() throws an exception for invalid date format.
         */
        @Test
        void shouldThrowExceptionForInvalidDateFormat() {
            assertThrows(IllegalArgumentException.class,
                    () -> genreService.getLendingsAverageDurationPerMonth("2025-13-01", "2025-02-01"),
                    "Should throw exception for invalid date format");
        }

        /**
         * Verifies that getLendingsAverageDurationPerMonth() throws an exception when start date is after end date.
         */
        @Test
        void shouldThrowExceptionWhenStartDateAfterEndDate() {
            assertThrows(IllegalArgumentException.class,
                    () -> genreService.getLendingsAverageDurationPerMonth("2025-03-01", "2025-02-01"),
                    "Should throw exception when start date is after end date");
        }

        /**
         * Verifies that getLendingsAverageDurationPerMonth() throws NotFoundException when repository returns an empty list.
         */
        @Test
        void shouldThrowNotFoundExceptionWhenNoResults() {
            when(genreRepository.getLendingsAverageDurationPerMonth(any(), any())).thenReturn(List.of());

            assertThrows(NotFoundException.class,
                    () -> genreService.getLendingsAverageDurationPerMonth("2025-01-01", "2025-02-01"),
                    "Should throw NotFoundException when no results found");
        }

        /**
         * Verifies that getLendingsAverageDurationPerMonth() returns a valid list when results exist.
         */
        @Test
        void shouldReturnValidResultsForDurationPerMonth() {
            List<GenreLendingsPerMonthDTO> expected = List.of(new GenreLendingsPerMonthDTO(2025, 1, List.of()));
            when(genreRepository.getLendingsAverageDurationPerMonth(any(), any())).thenReturn(expected);

            List<GenreLendingsPerMonthDTO> result =
                    genreService.getLendingsAverageDurationPerMonth("2025-01-01", "2025-02-01");

            assertEquals(expected, result, "Should return valid results from repository");
        }
    }
}