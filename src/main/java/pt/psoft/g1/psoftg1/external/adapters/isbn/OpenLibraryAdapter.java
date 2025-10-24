package pt.psoft.g1.psoftg1.external.adapters.isbn;

import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import pt.psoft.g1.psoftg1.bookmanagement.api.IsbnDTO;
import pt.psoft.g1.psoftg1.bookmanagement.api.IsbnMapper;
import pt.psoft.g1.psoftg1.external.service.isbn.IIsbnApiAdapter;

import java.util.List;
import java.util.Map;

public class OpenLibraryAdapter implements IIsbnApiAdapter {

    private final String baseUrl;
    private final RestTemplate restTemplate;

    public OpenLibraryAdapter(String baseUrl) {
        this.baseUrl = baseUrl;
        this.restTemplate = new RestTemplate();
    }

    @Override
    public IsbnDTO getIsbnByTitle(String title) {
        String url = UriComponentsBuilder.fromHttpUrl(baseUrl)
                .queryParam("q", title)
                .toUriString();

        Map<String, Object> response = restTemplate.getForObject(url, Map.class);

        if (response == null || !response.containsKey("docs")) {
            return null;
        }

        List<Map<String, Object>> docs = (List<Map<String, Object>>) response.get("docs");
        if (docs.isEmpty()) {
            return null;
        }

        // Procura o primeiro "isbn_" no array "ia" de cada doc e retira o prefixo
        for (Map<String, Object> doc : docs) {
            List<String> iaList = (List<String>) doc.get("ia");
            if (iaList != null) {
                for (String ia : iaList) {
                    if (ia.startsWith("isbn_")) {
                        String isbnValue = ia.substring("isbn_".length());
                        return IsbnMapper.toDto(isbnValue);
                    }
                }
            }
        }
        return null;
    }
}
