package com.fishery.sea.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fishery.sea.entity.SosSignal;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SosSignalMapper extends BaseMapper<SosSignal> {

    List<SosSignal> selectByVoyageId(@Param("voyageId") Long voyageId);

    long countPending();
}
