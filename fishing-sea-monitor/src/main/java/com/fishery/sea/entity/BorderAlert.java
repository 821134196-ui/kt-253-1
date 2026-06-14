package com.fishery.sea.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fishery.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_border_alert")
public class BorderAlert extends BaseEntity {

    public static final int TYPE_FORBIDDEN_AREA = 1;
    public static final int TYPE_RESTRICTED_AREA = 2;
    public static final int TYPE_MILITARY_ZONE = 3;
    public static final int TYPE_BORDER_CROSSING = 4;

    public static final int STATUS_PENDING = 1;
    public static final int STATUS_ACKNOWLEDGED = 2;
    public static final int STATUS_HANDLED = 3;
    public static final int STATUS_FALSE_ALARM = 4;

    private Long voyageId;

    private String voyageNo;

    private Long vesselId;

    private String vesselNo;

    private String vesselName;

    private Integer alertType;

    private Long sensitiveAreaId;

    private String sensitiveAreaName;

    private String sensitiveAreaCode;

    private BigDecimal alertLongitude;

    private BigDecimal alertLatitude;

    private LocalDateTime alertTime;

    private BigDecimal speed;

    private BigDecimal heading;

    private Integer status;

    private String handler;

    private LocalDateTime handleTime;

    private String handleRemark;
}
