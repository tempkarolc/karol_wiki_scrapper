package com.lastminute.recruitment.domain;

import com.lastminute.recruitment.domain.error.WikiPageNotFound;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class TestWikiScrapper {

    private WikiReader wikiReader;
    private WikiPageRepository wikiPageRepository;
    private WikiScrapper wikiScrapper;

    private WikiPage mockWikiPage(String selfLink, List<String> links) {
        return new WikiPage("title", "content", selfLink, links);
    }

    @BeforeEach
    void setup() {
        this.wikiReader = mock(WikiReader.class);
        this.wikiPageRepository = mock(WikiPageRepository.class);
        this.wikiScrapper = new WikiScrapper(wikiReader, wikiPageRepository);
    }

    @Test
    void shouldReadAndSaveSinglePage() {
        var link = "https://wiki/page1";
        var page = mockWikiPage(link, List.of());
        when(wikiReader.read(link)).thenReturn(page);

        wikiScrapper.read(link);

        verify(wikiPageRepository).save(page);
        verifyNoMoreInteractions(wikiPageRepository);
    }

    @Test
    void shouldTraverseLinkedPages() {
        var page1Url = "https://wiki/page1";
        var page2Url = "https://wiki/page2";
        var page3Url = "https://wiki/page3";

        var page1 = mockWikiPage(page1Url, List.of(page2Url));
        var page2 = mockWikiPage(page2Url, List.of(page3Url));
        var page3 = mockWikiPage(page3Url, List.of());

        when(wikiReader.read(page1Url)).thenReturn(page1);
        when(wikiReader.read(page2Url)).thenReturn(page2);
        when(wikiReader.read(page3Url)).thenReturn(page3);

        wikiScrapper.read(page1Url);

        InOrder inOrder = inOrder(wikiPageRepository);
        inOrder.verify(wikiPageRepository).save(page1);
        inOrder.verify(wikiPageRepository).save(page2);
        inOrder.verify(wikiPageRepository).save(page3);
        verifyNoMoreInteractions(wikiPageRepository);
    }

    @Test
    void shouldNotRevisitSamePageTwice() {
        var page1Url = "https://wiki/page1";
        var page2Url = "https://wiki/page2";

        var page1 = mockWikiPage(page1Url, List.of(page2Url));
        var page2 = mockWikiPage(page2Url, List.of(page1Url));

        when(wikiReader.read(page1Url)).thenReturn(page1);
        when(wikiReader.read(page2Url)).thenReturn(page2);

        wikiScrapper.read(page1Url);

        verify(wikiPageRepository, times(1)).save(page1);
        verify(wikiPageRepository, times(1)).save(page2);
    }

    @Test
    void shouldThrowIfRootPageNotFound() {
        var link = "https://wiki/missing";
        when(wikiReader.read(link)).thenThrow(new WikiPageNotFound());

        assertThrows(WikiPageNotFound.class, () -> wikiScrapper.read(link));
        verifyNoInteractions(wikiPageRepository);
    }

    @Test
    void shouldSkipMissingLinkedPageWithoutFailing() {
        var link = "https://wiki/page1";
        var missingLink = "https://wiki/missing";

        var page1 = mockWikiPage(link, List.of(missingLink));
        when(wikiReader.read(link)).thenReturn(page1);
        when(wikiReader.read(missingLink)).thenThrow(new WikiPageNotFound());

        wikiScrapper.read(link);

        verify(wikiPageRepository).save(page1);
        verifyNoMoreInteractions(wikiPageRepository);
    }


    @Test
    void shouldSkipAlreadyVisitedPageWhenReEncountered() {
        var link = "https://wiki/page1";
        var page = mockWikiPage(link, List.of(link, link));

        when(wikiReader.read(link)).thenReturn(page);

        wikiScrapper.read(link);

        verify(wikiPageRepository, times(1)).save(page);
    }

    @Test
    void shouldSaveAllFivePagesExactlyOnce() {
        var page1Url = "https://wiki/page1";
        var page2Url = "https://wiki/page2";
        var page3Url = "https://wiki/page3";
        var page4Url = "https://wiki/page4";
        var page5Url = "https://wiki/page5";

        var page1 = mockWikiPage(page1Url, List.of(page2Url, page3Url));
        var page2 = mockWikiPage(page2Url, List.of(page4Url));
        var page3 = mockWikiPage(page3Url, List.of(page5Url));
        var page4 = mockWikiPage(page4Url, List.of());
        var page5 = mockWikiPage(page5Url, List.of());

        when(wikiReader.read(page1Url)).thenReturn(page1);
        when(wikiReader.read(page2Url)).thenReturn(page2);
        when(wikiReader.read(page3Url)).thenReturn(page3);
        when(wikiReader.read(page4Url)).thenReturn(page4);
        when(wikiReader.read(page5Url)).thenReturn(page5);

        wikiScrapper.read(page1Url);

        verify(wikiPageRepository, times(1)).save(page1);
        verify(wikiPageRepository, times(1)).save(page2);
        verify(wikiPageRepository, times(1)).save(page3);
        verify(wikiPageRepository, times(1)).save(page4);
        verify(wikiPageRepository, times(1)).save(page5);

        verifyNoMoreInteractions(wikiPageRepository);
    }

    @Test
    void shouldCrawlComplexGraphPagesAndSaveEachExactlyOnce() {
        var page1Url = "https://wiki/page1";
        var page2Url = "https://wiki/page2";
        var page3Url = "https://wiki/page3";
        var page4Url = "https://wiki/page4";
        var page5Url = "https://wiki/page5";
        var page6Url = "https://wiki/page6";
        var page7Url = "https://wiki/page7";
        var page8Url = "https://wiki/page8";
        var page9Url = "https://wiki/page9";

        var page1 = mockWikiPage(page1Url, List.of(page2Url, page3Url));
        var page2 = mockWikiPage(page2Url, List.of(page4Url, page5Url));
        var page3 = mockWikiPage(page3Url, List.of(page6Url, page7Url));
        var page4 = mockWikiPage(page4Url, List.of(page1Url));
        var page5 = mockWikiPage(page5Url, List.of(page8Url));
        var page6 = mockWikiPage(page6Url, List.of(page9Url));
        var page7 = mockWikiPage(page7Url, List.of(page2Url));
        var page8 = mockWikiPage(page8Url, List.of(page9Url, page3Url));
        var page9 = mockWikiPage(page9Url, List.of());

        when(wikiReader.read(page1Url)).thenReturn(page1);
        when(wikiReader.read(page2Url)).thenReturn(page2);
        when(wikiReader.read(page3Url)).thenReturn(page3);
        when(wikiReader.read(page4Url)).thenReturn(page4);
        when(wikiReader.read(page5Url)).thenReturn(page5);
        when(wikiReader.read(page6Url)).thenReturn(page6);
        when(wikiReader.read(page7Url)).thenReturn(page7);
        when(wikiReader.read(page8Url)).thenReturn(page8);
        when(wikiReader.read(page9Url)).thenReturn(page9);

        wikiScrapper.read(page1Url);

        verify(wikiPageRepository, times(1)).save(page1);
        verify(wikiPageRepository, times(1)).save(page2);
        verify(wikiPageRepository, times(1)).save(page3);
        verify(wikiPageRepository, times(1)).save(page4);
        verify(wikiPageRepository, times(1)).save(page5);
        verify(wikiPageRepository, times(1)).save(page6);
        verify(wikiPageRepository, times(1)).save(page7);
        verify(wikiPageRepository, times(1)).save(page8);
        verify(wikiPageRepository, times(1)).save(page9);

        verifyNoMoreInteractions(wikiPageRepository);
    }
}
