package com.fishery.statistics.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class StatisticsQuery implements Serializable {

    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Long vesselId;
    private String vesselNo;
    private Integer workType;
    private String seaArea;
    private String groupBy;
}
