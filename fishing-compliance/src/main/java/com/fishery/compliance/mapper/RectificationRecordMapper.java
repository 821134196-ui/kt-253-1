package com.fishery.compliance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fishery.compliance.entity.RectificationRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RectificationRecordMapper extends BaseMapper<RectificationRecord> {

    List<RectificationRecord> selectByViolationId(@Param("violationId") Long violationId);
}
