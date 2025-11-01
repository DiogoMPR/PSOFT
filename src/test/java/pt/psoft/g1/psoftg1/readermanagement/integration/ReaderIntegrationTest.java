package pt.psoft.g1.psoftg1.readermanagement.integration;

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
import pt.psoft.g1.psoftg1.readermanagement.model.ReaderDetails;
import pt.psoft.g1.psoftg1.readermanagement.repositories.ReaderRepository;
import pt.psoft.g1.psoftg1.readermanagement.services.SearchReadersQuery;
import pt.psoft.g1.psoftg1.usermanagement.model.Reader;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"mongodb"})
public class ReaderIntegrationTest {

    // SUT: Controller + Service + Repository + Domain + Gateways

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ReaderRepository readerRepository;

    @Autowired
    private IIdGenerationStrategyFactory idGenerationStrategyFactory;

    private final ObjectMapper mapper = new ObjectMapper();

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        readerRepository.findAll().forEach(readerRepository::delete);
    }

    private ReaderDetails createReaderMock() {
        var strategy = idGenerationStrategyFactory.createStrategy();

        Reader user = new Reader("john123", "Pass!123Word");
        List<Genre> interests = List.of();
        ReaderDetails rd = new ReaderDetails(
                1,
                user,
                "1990-01-01",
                "915000000",
                true,
                true,
                false,
                null,
                interests
        );
        rd.setPk(strategy.generateId());
        return readerRepository.save(rd);
    }

    @Nested
    class OpaqueBoxTests {

        @WithMockUser(roles = "LIBRARIAN")
        @Test
        void testGetReaderByNumber_ReturnsReader() throws Exception {
            ReaderDetails rd = createReaderMock();

            mockMvc.perform(get("/api/readers/2025/1")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.readerNumber").value("2025/20251"))
                    .andExpect(jsonPath("$.email").value("john123"))
                    .andExpect(jsonPath("$.phoneNumber").value("915000000"))
                    .andExpect(jsonPath("$.gdprConsent").value(true));
        }

        @Test
        void testSearchReaders_Unauthorized() throws Exception {
            createReaderMock();

            SearchReadersQuery query = new SearchReadersQuery("john", "", "");
            var json = mapper.writeValueAsString(query);

            mockMvc.perform(post("/api/readers/search")
                            .content(json)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized());
        }

        @WithMockUser(roles = "Reader")
        @Test
        void testGetReaderByNumber_NotFoundForNonExistentReader() throws Exception {
            ReaderDetails rd = createReaderMock();

            mockMvc.perform(get("/api/readers/2025/20251"))
                    .andExpect(status().isNotFound());
        }

        @WithMockUser(roles = "LIBRARIAN")
        @Test
        void testGetReaderByNumber_NotFound() throws Exception {
            mockMvc.perform(get("/api/readers/2024/999"))
                    .andExpect(status().isNotFound());
        }

        @WithMockUser(roles = {"LIBRARIAN"})
        @Test
        void testSearchReaders_ReturnsList() throws Exception {
            createReaderMock();

            SearchReadersQuery query = new SearchReadersQuery("john", "", "");
            var json = mapper.writeValueAsString(query);

            mockMvc.perform(post("/api/readers/search")
                            .content(json)
                            .contentType(MediaType.APPLICATION_JSON)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.items[0].readerNumber").value("2025/20251"))
                    .andExpect(jsonPath("$.items[0].phoneNumber").value("915000000"))
                    .andExpect(jsonPath("$.items[0].birthDate").value("1990-1-1"))
                    .andExpect(jsonPath("$.items[0].gdprConsent").value(true))
                    .andExpect(jsonPath("$.items[0].marketingConsent").value(true))
                    .andExpect(jsonPath("$.items[0].thirdPartySharingConsent").value(false));
        }

        @WithMockUser(roles = {"LIBRARIAN"})
        @Test
        void testCreateReader_GeneratesValidReaderNumber() {
            ReaderDetails result = createReaderMock();

            assertNotNull(result.getReaderNumber());
            assertFalse(result.getReaderNumber().isBlank());

            assertTrue(
                    result.getReaderNumber().matches("\\d{4}/\\d+"),
                    "Reader number should follow format YYYY/n"
            );
        }
    }
}