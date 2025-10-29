package pt.psoft.g1.psoftg1.genremanagement.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import pt.psoft.g1.psoftg1.bookmanagement.services.GenreBookCountDTO;
import pt.psoft.g1.psoftg1.exceptions.NotFoundException;
import pt.psoft.g1.psoftg1.genremanagement.services.GenreLendingsDTO;
import pt.psoft.g1.psoftg1.genremanagement.services.GenreLendingsPerMonthDTO;
import pt.psoft.g1.psoftg1.genremanagement.services.GenreService;
import pt.psoft.g1.psoftg1.genremanagement.services.GetAverageLendingsQuery;
import pt.psoft.g1.psoftg1.shared.api.ListResponse;
import pt.psoft.g1.psoftg1.shared.services.SearchRequest;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the {@link GenreController} class.
 *
 * <p>These tests focus on the external (black-box) behavior of the
 * {@code GenreController}, verifying the expected HTTP-layer results
 * and logical outcomes based on mocked service interactions.</p>
 */
class GenreControllerTest {

    @Mock
    private GenreService genreService;

    @Mock
    private GenreViewMapper genreViewMapper;

    @InjectMocks
    private GenreController genreController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Tests that {@code getTop()} throws a {@link NotFoundException}
         * when the service returns an empty list.
         */

        @Test
        void shouldThrowNotFoundExceptionWhenNoTopGenres() {
            when(genreService.findTopGenreByBooks()).thenReturn(Collections.emptyList());

            NotFoundException exception = assertThrows(
                    NotFoundException.class,
                    () -> genreController.getTop(),
                    "Expected NotFoundException when no genres are available"
            );

            assertEquals("No genres to show", exception.getMessage());
        }

        /**
         * Tests that {@code getTop()} returns a valid {@link ListResponse}
         * when genres exist.
         */


        @Test
        void shouldReturnListResponseWhenTopGenresExist() {
            List<GenreBookCountDTO> serviceList = List.of(new GenreBookCountDTO());
            List<GenreBookCountView> mappedList = List.of(new GenreBookCountView());

            when(genreService.findTopGenreByBooks()).thenReturn(serviceList);
            when(genreViewMapper.toGenreBookCountView(serviceList)).thenReturn(mappedList);

            ListResponse<GenreBookCountView> response = genreController.getTop();

            assertNotNull(response, "Response should not be null");
            assertEquals(mappedList, response.getItems(), "Response should contain mapped items");
        }

        /**
         * Tests that {@code getLendingsPerMonthLastYearByGenre()}
         * throws {@link NotFoundException} when no data is available.
         */

        @Test
        void shouldThrowNotFoundWhenNoLendingsPerMonthLastYear() {
            when(genreService.getLendingsPerMonthLastYearByGenre()).thenReturn(Collections.emptyList());

            NotFoundException exception = assertThrows(
                    NotFoundException.class,
                    () -> genreController.getLendingsPerMonthLastYearByGenre(),
                    "Expected NotFoundException when no lendings data is available"
            );

            assertEquals("No genres to show", exception.getMessage());
        }


        /**
         * Tests that {@code getLendingsPerMonthLastYearByGenre()} returns
         * a valid {@link ListResponse} when data is present.
         */

        @Test
        void shouldReturnLendingsPerMonthLastYearWhenDataExists() {
            List<GenreLendingsPerMonthDTO> serviceList = List.of(
                    new GenreLendingsPerMonthDTO(2024, 5, Collections.emptyList())
            );
            List<GenreLendingsCountPerMonthView> mappedList = List.of(
                    new GenreLendingsCountPerMonthView(2024, 5, Collections.emptyList())
            );

            when(genreService.getLendingsPerMonthLastYearByGenre()).thenReturn(serviceList);
            when(genreViewMapper.toGenreLendingsCountPerMonthView(serviceList)).thenReturn(mappedList);

            ListResponse<GenreLendingsCountPerMonthView> response =
                    genreController.getLendingsPerMonthLastYearByGenre();

            assertNotNull(response, "Response should not be null");
            assertEquals(mappedList, response.getItems(), "Response should contain mapped lendings data");
        }


        /**
         * Tests that {@code getLendingsAverageDurationPerMonth()} throws
         * {@link NotFoundException} when no results are returned.
         */

        @Test
        void shouldThrowNotFoundWhenNoAverageDurationData() {
            when(genreService.getLendingsAverageDurationPerMonth("2024-01-01", "2024-12-31"))
                    .thenReturn(Collections.emptyList());

            NotFoundException exception = assertThrows(
                    NotFoundException.class,
                    () -> genreController.getLendingsAverageDurationPerMonth("2024-01-01", "2024-12-31"),
                    "Expected NotFoundException when no lendings average data exists"
            );

            assertEquals("No genres to show", exception.getMessage());
        }


        /**
         * Tests that {@code getLendingsAverageDurationPerMonth()} returns
         * a valid {@link ListResponse} when data exists.
         */

        @Test
        void shouldReturnLendingsAverageDurationPerMonthWhenDataExists() {
            List<GenreLendingsPerMonthDTO> serviceList = List.of(
                    new GenreLendingsPerMonthDTO(2024, 6, Collections.emptyList())
            );
            List<GenreLendingsAvgPerMonthView> mappedList = List.of(
                    new GenreLendingsAvgPerMonthView(2024, 6, Collections.emptyList())
            );

            when(genreService.getLendingsAverageDurationPerMonth("2024-01-01", "2024-12-31"))
                    .thenReturn(serviceList);
            when(genreViewMapper.toGenreLendingsAveragePerMonthView(serviceList))
                    .thenReturn(mappedList);

            ListResponse<GenreLendingsAvgPerMonthView> response =
                    genreController.getLendingsAverageDurationPerMonth("2024-01-01", "2024-12-31");

            assertNotNull(response, "Response should not be null");
            assertEquals(mappedList, response.getItems(), "Response should contain mapped lendings data");
        }


        /**
         * Tests that {@code getAverageLendings()} returns
         * a correctly mapped {@link ListResponse}.
         */
        @Test
        void shouldReturnAverageLendingsResponse() {
            // Arrange
            GetAverageLendingsQuery queryObject = new GetAverageLendingsQuery(2024, 6);
            SearchRequest<GetAverageLendingsQuery> request = new SearchRequest<>();
            request.setQuery(queryObject);
            List<GenreLendingsDTO> serviceList = List.of(new GenreLendingsDTO("Fantasy", 12L));
            List<GenreLendingsView> mappedList = List.of(new GenreLendingsView());

            when(genreService.getAverageLendings(queryObject, request.getPage())).thenReturn(serviceList);
            when(genreViewMapper.toGenreAvgLendingsView(serviceList)).thenReturn(mappedList);

            // Act
            ListResponse<GenreLendingsView> response = genreController.getAverageLendings(request);

            // Assert
            assertNotNull(response, "Response should not be null");
            assertEquals(mappedList, response.getItems(), "Response should contain mapped average lendings list");
        }
    }
}