package com.cloudcostai.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * DTO for AI Recommendation responses.
 * Used to transfer recommendation data from backend to frontend.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiRecommendationDTO {
    private Long id;
    private String title;
    private String description;
    private String priority;
    private BigDecimal estimatedMonthlySavings;
    private String status;
    private Instant createdAt;
    private Instant updatedAt;
}
