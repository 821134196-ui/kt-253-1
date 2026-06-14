package com.fishery.portreturn.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fishery.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_catch_record")
public class CatchRecord extends BaseEntity {

    public static final int SOURCE_LEGAL = 1;
    public static final int SOURCE_SUSPICIOUS = 2;
    public static final int SOURCE_ILLEGAL = 3;

    public static final int STATUS_PENDING = 1;
    public static final int STATUS_VERIFIED = 2;
    public static final int STATUS_REJECTED = 3;

    private Long registrationId;

    private String registrationNo;

    private Long voyageId;

    private String voyageNo;

    private Long vesselId;

    private String vesselNo;

    private String fishType;

    private String fishTypeCode;

    private BigDecimal weight;

    private BigDecimal unitPrice;

    private BigDecimal totalValue;

    private String fishingSeaArea;

    private String fishingSeaAreaCode;

    private Integer sourceLegality;

    private String sourceVerifyComment;

    private String idempotentKey;

    private Integer status;

    private String remark;
}
