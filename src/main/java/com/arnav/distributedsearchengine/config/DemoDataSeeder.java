package com.arnav.distributedsearchengine.config;

import com.arnav.distributedsearchengine.entity.Document;
import com.arnav.distributedsearchengine.repository.DocumentRepository;
import com.arnav.distributedsearchengine.services.IndexingService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Seeds a small starter corpus when the database is empty so interview demos
 * work immediately after a cold start, while still allowing live crawling.
 */
@Component
public class DemoDataSeeder implements CommandLineRunner {

    private final DocumentRepository documentRepository;
    private final IndexingService indexingService;

    @Value("${app.seed-demo-data:true}")
    private boolean seedDemoData;

    public DemoDataSeeder(DocumentRepository documentRepository, IndexingService indexingService) {
        this.documentRepository = documentRepository;
        this.indexingService = indexingService;
    }

    @Override
    public void run(String... args) {
        if (!seedDemoData || documentRepository.count() > 0) {
            return;
        }

        List<Document> starterDocs = List.of(
                buildDoc(
                        "https://docs.oracle.com/en/java/",
                        "Java Documentation - Object-Oriented Programming & JVM",
                        "<html><head><title>Java Documentation</title></head><body>"
                                + "<h1>Java Programming Language</h1>"
                                + "<p>Java is a high-level, class-based, object-oriented programming language "
                                + "designed to run on the Java Virtual Machine (JVM). Java powers enterprise backend "
                                + "services, distributed systems, Spring Boot microservices, and high-throughput search engines.</p>"
                                + "</body></html>"
                ),
                buildDoc(
                        "https://spring.io/projects/spring-boot",
                        "Spring Boot - Production-Grade Java Backend Framework",
                        "<html><head><title>Spring Boot</title></head><body>"
                                + "<h1>Spring Boot Framework</h1>"
                                + "<p>Spring Boot makes it easy to create stand-alone, production-grade Spring "
                                + "applications with embedded Tomcat, Spring Data JPA, Hibernate ORM, and REST APIs "
                                + "for Java microservices and distributed search backends.</p>"
                                + "</body></html>"
                ),
                buildDoc(
                        "https://en.wikipedia.org/wiki/Okapi_BM25",
                        "Okapi BM25 Ranking Algorithm - Information Retrieval",
                        "<html><head><title>Okapi BM25</title></head><body>"
                                + "<h1>BM25 Ranking Function</h1>"
                                + "<p>Okapi BM25 is a probabilistic ranking function used by search engines to "
                                + "estimate the relevance of documents to a search query. BM25 improves on TF-IDF "
                                + "using term frequency saturation and document length normalization across an inverted index.</p>"
                                + "</body></html>"
                ),
                buildDoc(
                        "https://en.wikipedia.org/wiki/Inverted_index",
                        "Inverted Index & Search Engine Algorithms",
                        "<html><head><title>Inverted Index & Algorithms</title></head><body>"
                                + "<h1>Inverted Index Data Structure</h1>"
                                + "<p>An inverted index maps stemmed terms to posting lists of document identifiers "
                                + "and term frequencies. Combined with breadth-first search (BFS) web crawling, "
                                + "tokenization, stop-word removal, and stemming algorithms, it enables fast full-text search.</p>"
                                + "</body></html>"
                )
        );

        documentRepository.saveAll(starterDocs);
        indexingService.indexAllDocuments();
    }

    private Document buildDoc(String url, String title, String html) {
        Document doc = new Document();
        doc.setUrl(url);
        doc.setTitle(title);
        doc.setHtmlContent(html);
        doc.setStatus("Crawled");
        doc.setCrawledAt(LocalDateTime.now());
        doc.setIndexed(false);
        return doc;
    }
}
