package com.lastminute.recruitment.domain;

import com.lastminute.recruitment.domain.error.WikiPageNotFound;

import java.util.*;

public class WikiScrapper {

    private final WikiReader wikiReader;
    private final WikiPageRepository repository;

    public WikiScrapper(WikiReader wikiReader, WikiPageRepository repository) {
        this.wikiReader = wikiReader;
        this.repository = repository;
    }


    public void read(String link) {
        Set<String> visited = new HashSet<>();
        Deque<String> queue = new ArrayDeque<>();
        queue.add(normalize(link));

        while (!queue.isEmpty()) {
            String currentUrl = normalize(queue.poll());
            if (!visited.add(currentUrl)) continue;

            try {
                WikiPage page = wikiReader.read(currentUrl);
                repository.save(page);

                page.getLinks().stream()
                        .map(this::normalize)
                        .filter(l -> !visited.contains(l))
                        .forEach(queue::add);

            } catch (WikiPageNotFound e) {
                if (currentUrl.equals(normalize(link))) {
                    throw new WikiPageNotFound();
                }
            }
        }
    }

    private String normalize(String link) {
        return link.replace("\"", "").trim();
    }
}
