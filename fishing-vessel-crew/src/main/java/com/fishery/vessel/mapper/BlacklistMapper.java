package com.fishery.vessel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fishery.vessel.entity.Blacklist;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface BlacklistMapper extends BaseMapper<Blacklist> {

    Blacklist selectActiveByTarget(@Param("blackType") Integer blackType, @Param("targetId") Long targetId);
}
