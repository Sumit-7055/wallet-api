package com.example.wallet.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.net.URI;
import java.util.UUID;

import com.example.wallet.service.WalletService;
import com.example.wallet.service.WalletService.AccountBalance;
import com.example.wallet.service.WalletService.TransferResult;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Wallet", description = "Account, deposit, balance, and transfer operations")
public class WalletController {

    private final WalletService wallet;

    public WalletController(WalletService wallet) {
        this.wallet = wallet;
    }

    @Operation(summary = "Create an account", description = "Creates a new account with a zero balance.")
    @PostMapping("/accounts")
    public ResponseEntity<AccountBalance> createAccount() {
        AccountBalance account = wallet.createAccount();
        return ResponseEntity.created(URI.create("/api/v1/accounts/" + account.accountId() + "/balance"))
                .body(account);
    }

    @Operation(summary = "Get account balance")
    @GetMapping("/accounts/{accountId}/balance")
    public AccountBalance getBalance(@PathVariable UUID accountId) {
        return wallet.getBalance(accountId);
    }

    @Operation(summary = "Deposit paise", description = "Deposits a positive amount into an account.")
    @PostMapping("/accounts/{accountId}/deposits")
    public AccountBalance deposit(@PathVariable UUID accountId, @Valid @RequestBody DepositRequest request) {
        return wallet.deposit(accountId, request.amountPaise());
    }

    @Operation(summary = "Transfer paise", description = "Transfers a positive amount between two different accounts.")
    @PostMapping("/transfers")
    public TransferResult transfer(@Valid @RequestBody TransferRequest request) {
        return wallet.transfer(request.fromAccountId(), request.toAccountId(), request.amountPaise());
    }

    public record DepositRequest(@NotNull @Positive Long amountPaise) {}

    public record TransferRequest(@NotNull UUID fromAccountId, @NotNull UUID toAccountId,
                                  @NotNull @Positive Long amountPaise) {}
}
