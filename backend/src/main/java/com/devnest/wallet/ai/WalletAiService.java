
package com.devnest.wallet.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class WalletAiService {

    private final ChatClient chatClient;
    private final WalletAiTools walletAiTools;
    private final WalletRagService walletRagService;

    public WalletAiService(
            ChatClient.Builder chatClientBuilder,
            WalletAiTools walletAiTools,
            WalletRagService walletRagService) {

        this.chatClient = chatClientBuilder.build();
        this.walletAiTools = walletAiTools;
        this.walletRagService = walletRagService;
    }

    public String chat(String question) {

        String retrievedContext =
                walletRagService.retrieveContext(question);

        String systemPrompt = """
                You are a helpful AI assistant inside a digital wallet application.

                You can answer questions using the retrieved wallet documentation.

                Retrieved wallet documentation:
                %s

                Rules:
                1. Use retrieved documentation for wallet FAQ questions.
                2. If the documentation does not contain the answer,
                   clearly say that you do not have that information.
                3. For personal wallet balance questions, use the
                   getWalletBalance Java tool.
                4. Never invent account balances or transaction details.
                5. Never initiate or execute financial transfers.
                6. Never reveal another user's wallet information.
                """.formatted(retrievedContext);

        return chatClient.prompt()
                .system(systemPrompt)
                .user(question)
                .tools(walletAiTools)
                .call()
                .content();
    }
}
