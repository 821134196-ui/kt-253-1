package com.fishery.voyage.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fishery.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_voyage_approval_log")
public class VoyageApprovalLog extends BaseEntity {

    private Long voyageId;

    private String voyageNo;

    private Integer fromStatus;

    private Integer toStatus;

    private String event;

    private String operator;

    private LocalDateTime operateTime;

    private String comment;
}
