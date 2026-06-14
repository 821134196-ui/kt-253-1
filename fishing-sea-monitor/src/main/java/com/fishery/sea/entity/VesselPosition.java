package com.fishery.sea.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fishery.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_vessel_position")
public class VesselPosition extends BaseEntity {

    public static final int SOURCE_BEIDOU = 1;
    public static final int SOURCE_AIS = 2;

    private Long voyageId;

    private String voyageNo;

    private Long vesselId;

    private String vesselNo;

    private String vesselName;

    private BigDecimal longitude;

    private BigDecimal latitude;

    private BigDecimal speed;

    private BigDecimal heading;

    private Integer source;

    private String sourceTerminalNo;

    private LocalDateTime reportTime;

    private String seaArea;

    private String seaAreaCode;
}
