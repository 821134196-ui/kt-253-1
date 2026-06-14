package com.fishery.portreturn.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fishery.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_illegal_fish_type")
public class IllegalFishType extends BaseEntity {

    private String fishTypeCode;

    private String fishTypeName;

    private String forbiddenReason;

    private LocalDate effectiveDate;

    private LocalDate expiryDate;

    private Integer severity;

    private Integer status;
}
