package com.example.wallet.api;

import com.example.wallet.service.WalletException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class WalletErrorHandler {

    @ExceptionHandler(WalletException.class)
    public ProblemDetail handleWalletError(WalletException exception) {
        HttpStatus status = switch (exception.reason()) {
            case ACCOUNT_NOT_FOUND -> HttpStatus.NOT_FOUND;
            case INSUFFICIENT_FUNDS, BALANCE_LIMIT_EXCEEDED -> HttpStatus.CONFLICT;
            case SAME_ACCOUNT, INVALID_AMOUNT -> HttpStatus.BAD_REQUEST;
        };
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, exception.getMessage());
        problem.setProperty("code", exception.reason().name());
        return problem;
    }
}
