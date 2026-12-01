package com.arnav.distributedsearchengine;

import com.arnav.distributedsearchengine.dto.SearchResult;
import com.arnav.distributedsearchengine.repository.DocumentRepository;
import com.arnav.distributedsearchengine.services.SearchService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class DistributedSearchEngineApplicationTests {

	@Autowired
	private DocumentRepository documentRepository;

	@Autowired
	private SearchService searchService;

	@Test
	void contextLoadsAndDemoCorpusIsSearchable() {
		assertThat(documentRepository.countByIsIndexedTrue()).isGreaterThanOrEqualTo(4);

		List<SearchResult> javaResults = searchService.search("java");
		assertThat(javaResults).isNotEmpty();
		assertThat(javaResults.get(0).getScore()).isGreaterThan(0.0);

		List<SearchResult> bm25Results = searchService.search("bm25");
		assertThat(bm25Results).isNotEmpty();
		assertThat(bm25Results.get(0).getUrl()).contains("Okapi_BM25");
	}
}
