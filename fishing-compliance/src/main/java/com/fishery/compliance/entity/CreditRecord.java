package com.fishery.compliance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fishery.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_credit_record")
public class CreditRecord extends BaseEntity {

    public static final int TYPE_DEDUCTION = 1;
    public static final int TYPE_REWARD = 2;
    public static final int TYPE_RESTORE = 3;

    private Integer targetType;

    private Long targetId;

    private String targetNo;

    private String targetName;

    private Integer changeType;

    private Integer scoreChange;

    private Integer scoreBefore;

    private Integer scoreAfter;

    private Long relatedViolationId;

    private String relatedViolationNo;

    private String reason;

    private String operator;

    private LocalDateTime operateTime;

    private String remark;
}
