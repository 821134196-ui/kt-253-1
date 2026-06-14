package com.fishery.compliance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fishery.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_violation_record")
public class ViolationRecord extends BaseEntity {

    public static final int TYPE_VESSEL = 1;
    public static final int TYPE_CREW = 2;

    public static final int STATUS_PENDING = 1;
    public static final int STATUS_PENALIZED = 2;
    public static final int STATUS_RECTIFYING = 3;
    public static final int STATUS_COMPLETED = 4;
    public static final int STATUS_APPEALING = 5;
    public static final int STATUS_CANCELLED = 6;

    public static final int SEVERITY_MINOR = 1;
    public static final int SEVERITY_MODERATE = 2;
    public static final int SEVERITY_SERIOUS = 3;
    public static final int SEVERITY_CRITICAL = 4;

    private String violationNo;

    private Integer targetType;

    private Long targetId;

    private String targetNo;

    private String targetName;

    private Long voyageId;

    private String voyageNo;

    private Integer violationType;

    private String violationTypeDesc;

    private Integer severity;

    private String description;

    private LocalDateTime violationTime;

    private String violationLocation;

    private BigDecimal longitude;

    private BigDecimal latitude;

    private String evidence;

    private String reporter;

    private Integer status;

    private Integer creditDeduction;

    private String remark;
}
