package com.fishery.compliance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fishery.compliance.entity.ViolationRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ViolationRecordMapper extends BaseMapper<ViolationRecord> {

    List<ViolationRecord> selectByTargetId(@Param("targetType") Integer targetType, @Param("targetId") Long targetId);

    List<ViolationRecord> selectPendingByVesselId(@Param("vesselId") Long vesselId);
}
