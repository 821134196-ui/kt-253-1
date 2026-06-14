package com.fishery.voyage.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fishery.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_voyage_crew")
public class VoyageCrew extends BaseEntity {

    private Long voyageId;

    private String voyageNo;

    private Long crewId;

    private String crewNo;

    private String crewName;

    private String position;

    private String idCard;
}
