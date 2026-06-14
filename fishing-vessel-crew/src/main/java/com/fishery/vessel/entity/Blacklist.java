package com.fishery.vessel.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fishery.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_blacklist")
public class Blacklist extends BaseEntity {

    public static final int TYPE_VESSEL = 1;
    public static final int TYPE_CREW = 2;

    public static final int STATUS_ACTIVE = 1;
    public static final int STATUS_REMOVED = 2;

    private Integer blackType;

    private Long targetId;

    private String targetNo;

    private String targetName;

    private String reason;

    private LocalDateTime effectiveTime;

    private LocalDateTime expireTime;

    private Integer status;

    private String operatorName;

    private String remark;
}
