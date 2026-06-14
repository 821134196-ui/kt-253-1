package com.fishery.compliance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fishery.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_penalty_decision")
public class PenaltyDecision extends BaseEntity {

    public static final int TYPE_WARNING = 1;
    public static final int TYPE_FINE = 2;
    public static final int TYPE_CONFISCATION = 3;
    public static final int TYPE_SUSPENSION = 4;
    public static final int TYPE_REVOCATION = 5;

    public static final int STATUS_PENDING = 1;
    public static final int STATUS_EFFECTIVE = 2;
    public static final int STATUS_APPEALED = 3;
    public static final int STATUS_OVERRULED = 4;
    public static final int STATUS_EXECUTED = 5;

    private String penaltyNo;

    private Long violationId;

    private String violationNo;

    private Integer targetType;

    private Long targetId;

    private String targetNo;

    private String targetName;

    private Integer penaltyType;

    private String penaltyTypeDesc;

    private BigDecimal fineAmount;

    private String confiscatedItems;

    private Integer suspensionDays;

    private LocalDateTime effectiveDate;

    private LocalDateTime expiryDate;

    private String decisionContent;

    private String decisionMaker;

    private LocalDateTime decisionTime;

    private Integer status;

    private String remark;
}
