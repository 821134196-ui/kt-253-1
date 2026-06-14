package com.fishery.voyage.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fishery.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_voyage_declaration")
public class VoyageDeclaration extends BaseEntity {

    private String voyageNo;

    private Long vesselId;

    private String vesselNo;

    private String vesselName;

    private LocalDateTime planDepartTime;

    private LocalDateTime planReturnTime;

    private String targetSeaArea;

    private String targetSeaAreaCode;

    private Integer workType;

    private String fishingGear;

    private Integer planCrewCount;

    private String crewIds;

    private String applicant;

    private String applicantPhone;

    private Integer status;

    private String approver;

    private LocalDateTime approveTime;

    private String approveComment;

    private LocalDateTime actualDepartTime;

    private LocalDateTime actualReturnTime;

    private String returnPort;

    private String remark;
}
