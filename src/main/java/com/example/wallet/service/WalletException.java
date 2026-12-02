package com.example.wallet.service;

public class WalletException extends RuntimeException {

    public enum Reason {
        ACCOUNT_NOT_FOUND,
        INSUFFICIENT_FUNDS,
        BALANCE_LIMIT_EXCEEDED,
        SAME_ACCOUNT,
        INVALID_AMOUNT
    }

    private final Reason reason;

    public WalletException(Reason reason, String message) {
        super(message);
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }
}
