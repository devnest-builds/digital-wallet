
package com.devnest.wallet.ai;

import java.util.List;
import java.util.Map;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class WalletKnowledgeLoader implements ApplicationRunner {

    private final VectorStore vectorStore;
    private final JdbcTemplate jdbcTemplate;

    public WalletKnowledgeLoader(
            VectorStore vectorStore,
            JdbcTemplate jdbcTemplate) {
        this.vectorStore = vectorStore;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {

        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM wallet_knowledge_vectors",
                Long.class
        );

        if (count != null && count > 0) {
            System.out.println("Wallet FAQ documents already loaded.");
            return;
        }

        List<Document> documents = List.of(
            new Document(
                "To check your current wallet balance, open the wallet dashboard after logging in. The AI assistant can also retrieve your authenticated wallet balance using a read-only Java tool.",
                Map.of("topic", "wallet-balance", "source", "wallet-faq")
            ),
            new Document(
                "To review previous transactions, open the transaction history section of the digital wallet. You can review available transaction details and identify debit and credit entries.",
                Map.of("topic", "transaction-history", "source", "wallet-faq")
            ),
            new Document(
                "If a transfer appears unsuccessful or its status is unclear, check your transaction history before attempting another transfer. Avoid submitting duplicate requests while the original result is uncertain.",
                Map.of("topic", "failed-transfer", "source", "wallet-faq")
            ),
            new Document(
                "Never share your password, authentication token, or other sensitive credentials. Always use the authenticated wallet application to access personal financial information.",
                Map.of("topic", "account-security", "source", "wallet-faq")
            ),
            new Document(
                "The wallet AI assistant can answer general wallet questions, retrieve relevant wallet documentation, and access authorized read-only wallet information. It cannot initiate or execute financial transfers.",
                Map.of("topic", "ai-assistant", "source", "wallet-faq")
            )
        );

        vectorStore.add(documents);

        System.out.println(
                "Successfully loaded " + documents.size()
                        + " wallet FAQ documents into pgvector."
        );
    }
}
