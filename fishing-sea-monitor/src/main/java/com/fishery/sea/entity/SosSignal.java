package com.fishery.sea.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fishery.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_sos_signal")
public class SosSignal extends BaseEntity {

    public static final int STATUS_PENDING = 1;
    public static final int STATUS_RESPONDING = 2;
    public static final int STATUS_RESCUING = 3;
    public static final int STATUS_RESOLVED = 4;
    public static final int STATUS_FALSE_ALARM = 5;

    public static final int TYPE_MANUAL = 1;
    public static final int TYPE_AUTO = 2;

    private Long voyageId;

    private String voyageNo;

    private Long vesselId;

    private String vesselNo;

    private String vesselName;

    private Integer signalType;

    private BigDecimal longitude;

    private BigDecimal latitude;

    private LocalDateTime signalTime;

    private String sosTerminalNo;

    private String description;

    private Integer status;

    private String responder;

    private LocalDateTime respondTime;

    private String respondContent;

    private LocalDateTime resolveTime;

    private String resolveRemark;
}
