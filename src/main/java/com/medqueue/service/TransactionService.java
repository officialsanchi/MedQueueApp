package com.medqueue.service;

import com.medqueue.dto.TransactionRequest;
import com.medqueue.dto.TransactionResponse;
import com.medqueue.entity.*;
import com.medqueue.repository.AppointmentRepository;
import com.medqueue.repository.TransactionRepository;
import com.medqueue.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final AppointmentRepository appointmentRepository;

    public Transaction createTransaction(Long userId, TransactionRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Transaction transaction = Transaction.builder()
                .user(user)
                .amount(request.getAmount())
                .type(TransactionType.valueOf(request.getType()))
                .paymentMethod(PaymentMethod.valueOf(request.getPaymentMethod()))
                .description(request.getDescription())
                .transactionReference(generateTransactionReference())
                .status(TransactionStatus.PENDING)
                .build();

        if (request.getAppointmentId() != null) {
            Appointment appointment = appointmentRepository.findById(request.getAppointmentId())
                    .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));
            transaction.setAppointment(appointment);
        }

        return transactionRepository.save(transaction);
    }



    public Transaction getTransactionById(Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found with id: " + id));
    }

    public Transaction getTransactionByReference(String reference) {
        return transactionRepository.findByTransactionReference(reference)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found with reference: "
                        + reference));
    }

    public List<TransactionResponse> getUserTransactions(Long userId) {
        return transactionRepository.findByUserId(userId).stream()
                .map(this::convertToTransactionResponse)
                .collect(Collectors.toList());
    }

    public List<TransactionResponse> getAppointmentTransactions(Long appointmentId) {
        return transactionRepository.findByAppointmentId(appointmentId).stream()
                .map(this::convertToTransactionResponse)
                .collect(Collectors.toList());
    }

    public List<TransactionResponse> getUserTransactionsByDateRange(Long userId,
                                                                    LocalDateTime start,
                                                                    LocalDateTime end) {
        return transactionRepository.findByUserIdAndDateRange(userId, start, end).stream()
                .map(this::convertToTransactionResponse)
                .collect(Collectors.toList());
    }

    public Transaction processPayment(Long transactionId) {
        Transaction transaction = getTransactionById(transactionId);

        if (transaction.getStatus() != TransactionStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Transaction cannot be processed. Current status: " + transaction.getStatus()
            );
        }

        try {
            transaction.setStatus(TransactionStatus.COMPLETED);

            if (transaction.getAppointment() != null) {
                Appointment appointment = transaction.getAppointment();
                appointment.setStatus(AppointmentStatus.CONFIRMED);
                appointmentRepository.save(appointment);
            }

        } catch (Exception e) {
            transaction.setStatus(TransactionStatus.FAILED);
        }

        return transactionRepository.save(transaction);
    }


    public Transaction refundTransaction(Long transactionId) {
        Transaction originalTransaction = getTransactionById(transactionId);

        if (originalTransaction.getStatus() != TransactionStatus.COMPLETED) {
            throw new IllegalArgumentException("Only completed transactions can be refunded");
        }

        // Create refund transaction
        Transaction refundTransaction = Transaction.builder()
                .user(originalTransaction.getUser())
                .amount(originalTransaction.getAmount())
                .type(TransactionType.REFUND)
                .paymentMethod(originalTransaction.getPaymentMethod())
                .description("Refund for transaction: " + originalTransaction.getTransactionReference())
                .transactionReference(generateTransactionReference())
                .status(TransactionStatus.COMPLETED)
                .appointment(originalTransaction.getAppointment())
                .build();

        // Update original transaction status
        originalTransaction.setStatus(TransactionStatus.REFUNDED);
        transactionRepository.save(originalTransaction);

        return transactionRepository.save(refundTransaction);
    }

    private String generateTransactionReference() {
        return "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public TransactionResponse convertToTransactionResponse(Transaction transaction) {
        return TransactionResponse.builder()
                .id(transaction.getId())
                .userId(transaction.getUser().getId())
                .userName(transaction.getUser().getFirstName() + " " +
                        transaction.getUser().getLastName())
                .appointmentId(transaction.getAppointment() != null ?
                        transaction.getAppointment().getId() : null)
                .amount(transaction.getAmount())
                .type(transaction.getType().name())
                .status(transaction.getStatus().name())
                .paymentMethod(transaction.getPaymentMethod().name())
                .transactionReference(transaction.getTransactionReference())
                .description(transaction.getDescription())
                .createdAt(transaction.getCreatedAt())
                .build();
    }
}
