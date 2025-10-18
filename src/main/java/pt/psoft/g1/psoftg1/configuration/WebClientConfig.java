package pt.psoft.g1.psoftg1.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Provides a shared WebClient instance for external API integrations.
 */
@Configuration
public class WebClientConfig {

    /**
     * Creates a default {@link WebClient} bean for HTTP requests.
     * You can customize this base URL or add interceptors if needed.
     *
     * @return a configured {@link WebClient.Builder} instance
     */
    @Bean
    public WebClient webClient() {
        return WebClient.builder().build();
    }
}
