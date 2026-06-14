package com.fishery.statistics.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class DailyVoyageCount implements Serializable {

    private LocalDate date;
    private Long departedCount;
    private Long atSeaCount;
    private Long returnedCount;
    private Long completedCount;
    private BigDecimal totalCatchWeight;
}
