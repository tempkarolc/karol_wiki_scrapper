package com.lastminute.recruitment;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        classes = WikiScrapperApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("json")
class WikiScrapperJsonIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @ParameterizedTest
    @ValueSource(strings = {
            "http://wikiscrapper.test/site1",
            "http://wikiscrapper.test/site2",
            "http://wikiscrapper.test/site3",
            "http://wikiscrapper.test/site4",
            "http://wikiscrapper.test/site5", // This one was broken, missing a closing ] in "links" array
    })
    void shouldReturn200ForAllExistingJsonPages(String url) {
        var response = restTemplate.postForEntity("/wiki/scrap", "\"" + url + "\"", String.class);
        assertThat(response.getStatusCode())
                .as("Expected 200 for %s", url)
                .isEqualTo(HttpStatus.OK);
    }

    @Test
    void shouldReturn404ForMissingJsonPage() {
        var response = restTemplate.postForEntity(
                "/wiki/scrap",
                "\"http://wikiscrapper.test/missing\"",
                String.class
        );
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

    }

}