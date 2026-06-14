package com.fishery.sea.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fishery.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_sensitive_sea_area")
public class SensitiveSeaArea extends BaseEntity {

    public static final int TYPE_FORBIDDEN = 1;
    public static final int TYPE_RESTRICTED = 2;
    public static final int TYPE_MILITARY = 3;
    public static final int TYPE_BORDER = 4;

    public static final int STATUS_ACTIVE = 1;
    public static final int STATUS_INACTIVE = 0;

    private String areaCode;

    private String areaName;

    private Integer areaType;

    private String boundaryPoints;

    private BigDecimal centerLongitude;

    private BigDecimal centerLatitude;

    private BigDecimal radius;

    private String description;

    private Integer severityLevel;

    private Integer status;
}
