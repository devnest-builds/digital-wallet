
package com.devnest.wallet.ai;

import com.devnest.wallet.entity.Wallet;
import com.devnest.wallet.repository.WalletRepository;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class WalletAiTools {

    private final WalletRepository walletRepository;

    public WalletAiTools(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    @Tool(description = "Get the authenticated user's wallet balance. Use this when the user asks about their current wallet balance.")
   public Map<String, Object> getWalletBalance() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new IllegalStateException("User is not authenticated");
        }

        String email = authentication.getName();

        Wallet wallet = walletRepository.findByOwner_Email(email)
                .stream()
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Wallet not found"));

        return Map.of(
                "accountNumber", wallet.getAccountNumber(),
                "balance", wallet.getBalance()
        );
    }
}
