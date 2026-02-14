package com.medqueue.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransactionResponse {
    private Long id;
    private Long userId;
    private String userName;
    private Long appointmentId;
    private Double amount;
    private String type;
    private String status;
    private String paymentMethod;
    private String transactionReference;
    private String description;
    private LocalDateTime createdAt;
}
