package com.fishery.portreturn.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fishery.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_port_return_registration")
public class PortReturnRegistration extends BaseEntity {

    public static final int STATUS_DRAFT = 1;
    public static final int STATUS_SUBMITTED = 2;
    public static final int STATUS_VERIFIED = 3;
    public static final int STATUS_COMPLETED = 4;

    private String registrationNo;

    private Long voyageId;

    private String voyageNo;

    private Long vesselId;

    private String vesselNo;

    private String vesselName;

    private String returnPort;

    private LocalDateTime returnTime;

    private LocalDateTime actualDepartTime;

    private Integer actualCrewCount;

    private BigDecimal totalCatchWeight;

    private Integer catchSpeciesCount;

    private String idempotentKey;

    private Integer status;

    private String verifier;

    private LocalDateTime verifyTime;

    private String verifyComment;

    private String operator;

    private String remark;
}
