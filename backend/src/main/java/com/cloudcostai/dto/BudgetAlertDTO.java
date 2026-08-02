package com.cloudcostai.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * DTO for Budget Alert responses.
 * Used to transfer budget alert data from backend to frontend.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BudgetAlertDTO {
    private Long id;
    private String alertTitle;
    private String alertType;
    private BigDecimal currentSpending;
    private BigDecimal budgetLimit;
    private String status;
    private Instant createdAt;
    private Instant updatedAt;
}
