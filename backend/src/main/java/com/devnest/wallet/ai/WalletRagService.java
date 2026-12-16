
package com.devnest.wallet.ai;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

@Service
public class WalletRagService {

    private final VectorStore vectorStore;

    public WalletRagService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public String retrieveContext(String question) {

        List<Document> documents = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(question)
                        .topK(4)
                        .similarityThreshold(0.50)
                        .build()
        );

        if (documents == null || documents.isEmpty()) {
            return "No relevant wallet FAQ documents were found.";
        }

        return documents.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n"));
    }
}
