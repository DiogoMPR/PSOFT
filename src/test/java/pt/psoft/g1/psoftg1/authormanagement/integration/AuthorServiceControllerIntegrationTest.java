/*
 * Teste de integração do AuthorController + AuthorService.
 * 
 * Este teste cobre:
 * - Criação de autor (sucesso e erro de validação)
 * - Consulta de autor por número (sucesso e não encontrado)
 * - Pesquisa de autores por nome (lista de autores)
 * 
 * Utiliza MockMvc para simular pedidos HTTP e Mockito para isolar o AuthorRepository.
 * Garante que o fluxo controller-service-repository funciona corretamente para os principais casos de uso.
 */
package pt.psoft.g1.psoftg1.authormanagement.integration;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorRepository;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.authormanagement.api.AuthorView;
import static org.junit.jupiter.api.Assertions.*;
import org.springframework.context.annotation.Import;
import pt.psoft.g1.psoftg1.TestSecurityConfig;

import java.util.List;
import java.util.Optional;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestSecurityConfig.class)
class AuthorServiceControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthorRepository authorRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateAuthorThroughControllerAndService() throws Exception {
        // given
        Author mockAuthor = new Author("Tolkien", "Fantasy", null);
        mockAuthor.setAuthorNumber("A1");
        mockAuthor.setVersion(1L);
        Mockito.when(authorRepository.save(Mockito.any())).thenReturn(mockAuthor);

        // when
        MvcResult result = mockMvc.perform(
                multipart("/api/authors")
                    .param("name", "Tolkien")
                    .param("bio", "Fantasy")
                    .param("photoURI", "")
            )
            .andExpect(status().isCreated())
            .andReturn();

        // then
        AuthorView response = objectMapper.readValue(result.getResponse().getContentAsString(), AuthorView.class);
        assertEquals("Tolkien", response.getName());
        Mockito.verify(authorRepository, Mockito.times(1)).save(Mockito.any());
    }

    @Test
    void shouldReturnBadRequestWhenNameIsMissing() throws Exception {
        // when
        mockMvc.perform(
                multipart("/api/authors")
                    .param("bio", "Fantasy")
                    .param("photoURI", "")
            )
            .andExpect(status().isBadRequest());
        // then: não precisa de mais asserts, o objetivo é garantir o 400
    }

    @Test
    void shouldFindAuthorByAuthorNumber() throws Exception {
        // given
        Author mockAuthor = new Author("Tolkien", "Fantasy", null);
        mockAuthor.setAuthorNumber("A1");
        mockAuthor.setVersion(1L);
        Mockito.when(authorRepository.findByAuthorNumber("A1")).thenReturn(Optional.of(mockAuthor));

        // when
        MvcResult result = mockMvc.perform(
                get("/api/authors/A1")
            )
            .andExpect(status().isOk())
            .andReturn();

        // then
        AuthorView response = objectMapper.readValue(result.getResponse().getContentAsString(), AuthorView.class);
        assertEquals("Tolkien", response.getName());
        assertEquals("A1", response.getAuthorNumber());
        Mockito.verify(authorRepository, Mockito.times(1)).findByAuthorNumber("A1");
    }

    @Test
    void shouldReturnNotFoundWhenAuthorDoesNotExist() throws Exception {
        // given
        Mockito.when(authorRepository.findByAuthorNumber("A2")).thenReturn(Optional.empty());

        // when/then
        mockMvc.perform(get("/api/authors/A2"))
            .andExpect(status().isNotFound());
    }

    @Test
    void shouldFindAuthorsByName() throws Exception {
        // given
        Author author1 = new Author("Tolkien", "Fantasy", null);
        author1.setAuthorNumber("A1");
        author1.setVersion(1L);
        Author author2 = new Author("Tolkien Junior", "Fantasy", null);
        author2.setAuthorNumber("A2");
        author2.setVersion(1L);
        Mockito.when(authorRepository.searchByNameNameStartsWith("Tolkien"))
                .thenReturn(List.of(author1, author2));

        // when
        MvcResult result = mockMvc.perform(
                get("/api/authors")
                    .param("name", "Tolkien")
            )
            .andExpect(status().isOk())
            .andReturn();

        // then
        // parse response into a Map since ListResponse type may not be available here
        @SuppressWarnings("unchecked")
        java.util.Map<String, Object> response = objectMapper.readValue(result.getResponse().getContentAsString(), java.util.Map.class);
        assertNotNull(response.get("items"));
        @SuppressWarnings("unchecked")
        java.util.List<Object> items = (java.util.List<Object>) response.get("items");
        assertEquals(2, items.size());
        Mockito.verify(authorRepository, Mockito.times(1)).searchByNameNameStartsWith("Tolkien");
    }
}

