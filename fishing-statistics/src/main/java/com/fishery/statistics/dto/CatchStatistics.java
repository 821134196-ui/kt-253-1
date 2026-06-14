package com.fishery.statistics.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class CatchStatistics implements Serializable {

    private String fishType;
    private String fishTypeCode;
    private BigDecimal totalWeight;
    private BigDecimal totalValue;
    private Long recordCount;
}
