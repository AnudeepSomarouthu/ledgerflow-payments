package com.ledgerflow.controller;

import com.ledgerflow.dto.TransactionResponse;
import com.ledgerflow.exception.ResourceNotFoundException;
import com.ledgerflow.model.Account;
import com.ledgerflow.repository.AccountRepository;
import com.ledgerflow.service.PaymentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {

    private final AccountRepository accountRepository;
    private final PaymentService paymentService;

    public AccountController(AccountRepository accountRepository, PaymentService paymentService) {
        this.accountRepository = accountRepository;
        this.paymentService = paymentService;
    }

    @GetMapping("/{id}")
    public Account getAccount(@PathVariable UUID id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + id));
    }

    @GetMapping("/{id}/transactions")
    public Page<TransactionResponse> getTransactions(@PathVariable UUID id,
                                                     @PageableDefault(size = 20) Pageable pageable) {
        return paymentService.getAccountTransactions(id, pageable);
    }
}
