package pt.psoft.g1.psoftg1.genremanagement.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import pt.psoft.g1.psoftg1.configuration.factories.IdGeneration.IIdGenerationStrategyFactory;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;
import pt.psoft.g1.psoftg1.genremanagement.repositories.GenreRepository;
import pt.psoft.g1.psoftg1.genremanagement.services.GetAverageLendingsQuery;
import pt.psoft.g1.psoftg1.shared.services.SearchRequest;
import pt.psoft.g1.psoftg1.shared.services.idGeneration.IIdGenerationStrategy;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"mongodb"})
public class GenreIntegrationTest {
    
    // SUT: Controller + Service + Repository + Domain

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GenreRepository genreRepository;

    @Autowired
    private IIdGenerationStrategyFactory idGenerationStrategyFactory;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        genreRepository.findAll().forEach(genreRepository::delete);
    }

    @Nested
    class OpaqueBoxTests {

        @WithMockUser(roles = "LIBRARIAN")
        @Test
        void testGetTop5Genres_returnsGenreList() throws Exception {

            IIdGenerationStrategy strategy = idGenerationStrategyFactory.createStrategy();

            // Arrange
            Genre g1 = new Genre("Horror3");
            Genre g2 = new Genre("Fantasy3");
            Genre g3 = new Genre("Drama4");

            g1.setPk(strategy.generateId());
            genreRepository.save(g1);

            g2.setPk(strategy.generateId());
            genreRepository.save(g2);

            g3.setPk(strategy.generateId());
            genreRepository.save(g3);

            // Act & Assert
            mockMvc.perform(get("/api/genres/top5")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.items").isArray())
                    .andExpect(jsonPath("$.items.length()").value(3));
        }

        @Test
        void testGetTop5Genres_unauthorized() throws Exception {
            mockMvc.perform(get("/api/genres/top5")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized());
        }

        @WithMockUser(roles = "LIBRARIAN")
        @Test
        void testGetTop5Genres_notFound() throws Exception {
            mockMvc.perform(get("/api/genres/top5"))
                    .andExpect(status().isNotFound());
        }

        @WithMockUser(roles = "LIBRARIAN")
        @Test
        void testGetAverageLendings_returnsList() throws Exception {

            var page = new pt.psoft.g1.psoftg1.shared.services.Page(1, 10);
            var query = new GetAverageLendingsQuery(2024, 5);

            var request = new SearchRequest<>(page, query);

            String requestJson = new ObjectMapper().writeValueAsString(request);

            mockMvc.perform(post("/api/genres/avgLendingsPerGenre")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.items").isArray());
        }

        @WithMockUser(roles = "Reader")
        @Test
        void testGetTop5Genres_forbiddenForClient() throws Exception {
            mockMvc.perform(get("/api/genres/top5"))
                    .andExpect(status().isForbidden());
        }
    }
}
