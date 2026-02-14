package com.medqueue.controller;

import com.medqueue.dto.TransactionRequest;
import com.medqueue.dto.TransactionResponse;
import com.medqueue.entity.Transaction;
import com.medqueue.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController

@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TransactionController {
    private final TransactionService transactionService;

    @PostMapping
    @PreAuthorize("hasAnyRole('PATIENT', 'ADMIN')")
    public ResponseEntity<TransactionResponse> createTransaction(
            @RequestParam Long userId,
            @Valid @RequestBody TransactionRequest request) {
        Transaction transaction = transactionService.createTransaction(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transactionService.convertToTransactionResponse(transaction));
    }

    @PostMapping("/{id}/process")
    @PreAuthorize("hasAnyRole('PATIENT', 'ADMIN')")
    public ResponseEntity<TransactionResponse> processPayment(@PathVariable Long id) {
        Transaction transaction = transactionService.processPayment(id);
        return ResponseEntity.ok(transactionService.convertToTransactionResponse(transaction));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'ADMIN')")
    public ResponseEntity<TransactionResponse> getTransactionById(@PathVariable Long id) {
        Transaction transaction = transactionService.getTransactionById(id);
        return ResponseEntity.ok(transactionService.convertToTransactionResponse(transaction));
    }

    @GetMapping("/reference/{reference}")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'ADMIN')")
    public ResponseEntity<TransactionResponse> getTransactionByReference(
            @PathVariable String reference) {
        Transaction transaction = transactionService.getTransactionByReference(reference);
        return ResponseEntity.ok(transactionService.convertToTransactionResponse(transaction));
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'ADMIN')")
    public ResponseEntity<List<TransactionResponse>> getUserTransactions(
            @PathVariable Long userId) {
        return ResponseEntity.ok(transactionService.getUserTransactions(userId));
    }

    @GetMapping("/appointment/{appointmentId}")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'ADMIN')")
    public ResponseEntity<List<TransactionResponse>> getAppointmentTransactions(
            @PathVariable Long appointmentId) {
        return ResponseEntity.ok(transactionService.getAppointmentTransactions(appointmentId));
    }

    @GetMapping("/user/{userId}/date-range")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'ADMIN')")
    public ResponseEntity<List<TransactionResponse>> getUserTransactionsByDateRange(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        return ResponseEntity.ok(
                transactionService.getUserTransactionsByDateRange(userId, start, end)
        );
    }

    @PostMapping("/{id}/refund")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TransactionResponse> refundTransaction(@PathVariable Long id) {
        Transaction transaction = transactionService.refundTransaction(id);
        return ResponseEntity.ok(transactionService.convertToTransactionResponse(transaction));
    }
}
