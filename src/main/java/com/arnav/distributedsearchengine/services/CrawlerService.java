package com.arnav.distributedsearchengine.services;

import com.arnav.distributedsearchengine.entity.Document;
import com.arnav.distributedsearchengine.repository.DocumentRepository;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class CrawlerService {
    private static final String USER_AGENT = "Mozilla/5.0 (compatible; NautilusSearchBot/1.0)";
    private static final int TIMEOUT_MS = 15000;

    private final DocumentRepository repository;

    public CrawlerService(DocumentRepository documentRepository) {
        this.repository = documentRepository;
    }

    public Document crawl(String url) throws Exception {
        org.jsoup.nodes.Document page = fetchPage(url);

        Document document = repository.findByUrl(url).orElseGet(Document::new);
        document.setUrl(url);
        document.setTitle(page.title().isBlank() ? url : page.title());
        document.setHtmlContent(page.html());
        document.setStatus("Crawled");
        document.setCrawledAt(LocalDateTime.now());
        document.setIndexed(false);

        return repository.save(document);
    }

    // Download a webpage and return the Jsoup Document object without saving anything to the database.
    public org.jsoup.nodes.Document fetchPage(String url) throws Exception {
        return Jsoup.connect(url)
                .userAgent(USER_AGENT)
                .timeout(TIMEOUT_MS)
                .get();
    }
}
