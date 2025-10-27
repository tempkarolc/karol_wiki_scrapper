package com.lastminute.recruitment.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lastminute.recruitment.domain.WikiPage;
import com.lastminute.recruitment.domain.WikiReader;
import com.lastminute.recruitment.domain.error.WikiPageNotFound;

import java.io.File;

public class JsonWikiReader implements WikiReader {
    private final JsonWikiClient jsonWikiClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public JsonWikiReader(JsonWikiClient jsonWikiClient) {
        this.jsonWikiClient = jsonWikiClient;
    }

    @Override
    public WikiPage read(String link) {
        try {
            var url = jsonWikiClient.readJson(link);
            File file = new File(url);
            return objectMapper.readValue(file, WikiPage.class);
        } catch (Exception e) {
            throw new WikiPageNotFound();
        }
    }
}
