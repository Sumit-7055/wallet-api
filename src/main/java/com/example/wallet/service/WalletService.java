package com.example.wallet.service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;

@Service
public class WalletService {

    // Hold the same lock for reads and writes so a transfer is visible only after both updates.
    private final Map<UUID, Long> balances = new HashMap<>();

    public synchronized AccountBalance createAccount() {
        UUID accountId;
        do {
            accountId = UUID.randomUUID();
        } while (balances.containsKey(accountId));
        balances.put(accountId, 0L);
        return new AccountBalance(accountId, 0);
    }

    public synchronized AccountBalance getBalance(UUID accountId) {
        return new AccountBalance(accountId, requireBalance(accountId));
    }

    public synchronized AccountBalance deposit(UUID accountId, long amountPaise) {
        requirePositive(amountPaise);
        long updatedBalance = credit(requireBalance(accountId), amountPaise);
        balances.put(accountId, updatedBalance);
        return new AccountBalance(accountId, updatedBalance);
    }

    public synchronized TransferResult transfer(UUID fromId, UUID toId, long amountPaise) {
        requirePositive(amountPaise);
        if (fromId.equals(toId)) {
            throw new WalletException(WalletException.Reason.SAME_ACCOUNT,
                    "Source and destination accounts must differ.");
        }

        long sourceBalance = requireBalance(fromId);
        long destinationBalance = requireBalance(toId);
        if (sourceBalance < amountPaise) {
            throw new WalletException(WalletException.Reason.INSUFFICIENT_FUNDS,
                    "The source account has insufficient funds.");
        }

        long updatedDestination = credit(destinationBalance, amountPaise);
        long updatedSource = sourceBalance - amountPaise;
        balances.put(fromId, updatedSource);
        balances.put(toId, updatedDestination);
        return new TransferResult(new AccountBalance(fromId, updatedSource),
                new AccountBalance(toId, updatedDestination), amountPaise);
    }

    private long requireBalance(UUID accountId) {
        Long balance = balances.get(accountId);
        if (balance == null) {
            throw new WalletException(WalletException.Reason.ACCOUNT_NOT_FOUND,
                    "Account " + accountId + " was not found.");
        }
        return balance;
    }

    private static void requirePositive(long amountPaise) {
        if (amountPaise <= 0) {
            throw new WalletException(WalletException.Reason.INVALID_AMOUNT,
                    "The amount must be positive.");
        }
    }

    private static long credit(long balance, long amountPaise) {
        try {
            return Math.addExact(balance, amountPaise);
        } catch (ArithmeticException exception) {
            throw new WalletException(WalletException.Reason.BALANCE_LIMIT_EXCEEDED,
                    "The resulting balance would exceed the supported limit.");
        }
    }

    public record AccountBalance(UUID accountId, long balancePaise) {}

    public record TransferResult(AccountBalance from, AccountBalance to, long amountPaise) {}
}
