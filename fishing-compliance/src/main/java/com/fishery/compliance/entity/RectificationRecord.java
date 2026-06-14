package com.fishery.compliance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fishery.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_rectification_record")
public class RectificationRecord extends BaseEntity {

    public static final int STATUS_PENDING = 1;
    public static final int STATUS_IN_PROGRESS = 2;
    public static final int STATUS_SUBMITTED = 3;
    public static final int STATUS_VERIFIED = 4;
    public static final int STATUS_REJECTED = 5;

    private Long violationId;

    private String violationNo;

    private Long penaltyId;

    private String penaltyNo;

    private Integer targetType;

    private Long targetId;

    private String targetNo;

    private String targetName;

    private String rectificationContent;

    private LocalDateTime deadline;

    private LocalDateTime submitTime;

    private String submitContent;

    private String submitEvidence;

    private String verifier;

    private LocalDateTime verifyTime;

    private String verifyComment;

    private Integer status;

    private String remark;
}
