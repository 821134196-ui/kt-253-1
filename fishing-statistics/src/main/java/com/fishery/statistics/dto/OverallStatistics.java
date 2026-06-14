package com.fishery.statistics.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OverallStatistics implements Serializable {

    private Long totalVessels;
    private Long totalCrews;
    private Long departedCount;
    private Long atSeaCount;
    private Long returningCount;
    private Long returnedCount;
    private Long completedCount;
    private Long pendingBorderAlerts;
    private Long pendingSosSignals;
    private BigDecimal todayCatchWeight;
    private BigDecimal weekCatchWeight;
    private BigDecimal monthCatchWeight;
    private LocalDateTime statisticsTime;
    private List<VoyageStatusCount> voyageStatusBreakdown;
}
