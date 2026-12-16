
package com.devnest.wallet.ai;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class WalletAiController {

    private final WalletAiService walletAiService;

    public WalletAiController(WalletAiService walletAiService) {
        this.walletAiService = walletAiService;
    }

    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(
            @RequestBody ChatRequest request) {

        String answer = walletAiService.chat(request.message());

        return ResponseEntity.ok(new ChatResponse(answer));
    }

    public record ChatRequest(String message) {}

    public record ChatResponse(String answer) {}
}
