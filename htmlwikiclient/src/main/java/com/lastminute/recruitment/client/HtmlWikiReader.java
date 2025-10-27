package com.lastminute.recruitment.client;

import com.lastminute.recruitment.domain.WikiPage;
import com.lastminute.recruitment.domain.WikiReader;
import com.lastminute.recruitment.domain.error.WikiPageNotFound;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import java.io.File;
import java.util.List;
import java.util.stream.Collectors;

public class HtmlWikiReader implements WikiReader {

    private final HtmlWikiClient htmlWikiClient;

    public HtmlWikiReader(HtmlWikiClient client) {
        this.htmlWikiClient = client;
    }

    @Override
    public WikiPage read(String link) {
        try {
            String filePath = htmlWikiClient.readHtml(link);
            File input = new File(filePath);
            Document doc = Jsoup.parse(input, "UTF-8");

            String title = doc.select("h1.title").text();
            String content = doc.select("p.content").text();

            String selfLink = doc.select("meta[selfLink]").attr("selfLink");
            if (selfLink.isEmpty()) {
                selfLink = doc.select("meta[name=selfLink]").attr("content");
            }

            List<String> links = doc.select("ul.links a[href]")
                    .stream()
                    .map(a -> a.attr("href"))
                    .collect(Collectors.toList());

            return new WikiPage(title, content, selfLink, links);
        } catch (Exception e) {
            throw new WikiPageNotFound();
        }
    }
}
