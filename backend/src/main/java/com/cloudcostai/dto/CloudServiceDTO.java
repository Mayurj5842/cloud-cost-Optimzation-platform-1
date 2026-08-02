package com.cloudcostai.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * DTO for Cloud Service responses.
 * Used to transfer cloud service data from backend to frontend.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CloudServiceDTO {
    private Long id;
    private String serviceName;
    private Integer resourceCount;
    private BigDecimal monthlyCost;
    private BigDecimal dailyCost;
    private String status;
    private Instant createdAt;
    private Instant updatedAt;
}
