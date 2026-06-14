package com.fishery.compliance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fishery.compliance.entity.PenaltyDecision;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PenaltyDecisionMapper extends BaseMapper<PenaltyDecision> {

    List<PenaltyDecision> selectByViolationId(@Param("violationId") Long violationId);
}
