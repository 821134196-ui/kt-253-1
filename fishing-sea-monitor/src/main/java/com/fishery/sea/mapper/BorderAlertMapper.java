package com.fishery.sea.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fishery.sea.entity.BorderAlert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface BorderAlertMapper extends BaseMapper<BorderAlert> {

    List<BorderAlert> selectByVoyageId(@Param("voyageId") Long voyageId);

    long countPending();
}
