package com.cloudcostai.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import java.math.BigDecimal;
import java.time.YearMonth;

/**
 * DTO for Monthly Cost History responses.
 * Used to transfer monthly cost data from backend to frontend for charts and trends.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MonthlyCostHistoryDTO {
    private Long id;
    @JsonFormat(pattern = "yyyy-MM")
    private YearMonth month;
    private BigDecimal totalCost;
}
