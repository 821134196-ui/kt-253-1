package com.fishery.vessel.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fishery.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_crew_member")
public class CrewMember extends BaseEntity {

    private String crewNo;

    private String name;

    private String idCard;

    private String gender;

    private LocalDate birthDate;

    private String phone;

    private String nationality;

    private String address;

    private String position;

    private Integer positionLevel;

    private Integer yearsOfService;

    private String vesselNo;

    private Integer status;

    private String photoUrl;

    private String remark;
}
