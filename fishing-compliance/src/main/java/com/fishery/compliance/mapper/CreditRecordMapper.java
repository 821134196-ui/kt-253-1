package com.fishery.compliance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fishery.compliance.entity.CreditRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CreditRecordMapper extends BaseMapper<CreditRecord> {

    List<CreditRecord> selectByTargetId(@Param("targetType") Integer targetType, @Param("targetId") Long targetId);
}
