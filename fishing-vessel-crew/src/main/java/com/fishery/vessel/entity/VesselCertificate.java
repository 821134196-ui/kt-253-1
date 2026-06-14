package com.fishery.vessel.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fishery.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_vessel_certificate")
public class VesselCertificate extends BaseEntity {

    public static final int TYPE_FISHING_LICENSE = 1;
    public static final int TYPE_INSPECTION_CERT = 2;
    public static final int TYPE_INSURANCE = 3;
    public static final int TYPE_NAVIGATION_CERT = 4;
    public static final int TYPE_RADIO_CERT = 5;
    public static final int TYPE_CREW_CERT = 6;

    public static final int STATUS_VALID = 1;
    public static final int STATUS_EXPIRED = 2;
    public static final int STATUS_REVOKED = 3;
    public static final int STATUS_SUSPENDED = 4;

    private Long vesselId;

    private String vesselNo;

    private Long crewId;

    private Integer certType;

    private String certNo;

    private String certName;

    private String issuingAuthority;

    private LocalDate issueDate;

    private LocalDate expiryDate;

    private Integer status;

    private String certFileUrl;

    private String remark;

    public boolean isExpired() {
        return expiryDate != null && expiryDate.isBefore(LocalDate.now());
    }

    public boolean isValid() {
        return STATUS_VALID == status && !isExpired();
    }
}
