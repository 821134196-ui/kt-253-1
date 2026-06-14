package com.fishery.vessel.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fishery.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_fishing_vessel")
public class FishingVessel extends BaseEntity {

    private String vesselNo;

    private String vesselName;

    private String mmsi;

    private String imoNo;

    private String callSign;

    private Integer vesselType;

    private BigDecimal length;

    private BigDecimal width;

    private BigDecimal depth;

    private BigDecimal grossTonnage;

    private BigDecimal netTonnage;

    private Integer power;

    private String hullMaterial;

    private LocalDate buildDate;

    private String buildPlace;

    private String homePort;

    private String ownerName;

    private String ownerIdCard;

    private String ownerPhone;

    private String operatorName;

    private String operatorIdCard;

    private String operatorPhone;

    private Integer crewCapacity;

    private String beidouTerminalNo;

    private String aisTerminalNo;

    private Integer creditScore;

    private Integer status;

    private String remark;
}
