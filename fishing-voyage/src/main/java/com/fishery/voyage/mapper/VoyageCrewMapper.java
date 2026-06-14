package com.fishery.voyage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fishery.voyage.entity.VoyageCrew;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface VoyageCrewMapper extends BaseMapper<VoyageCrew> {

    List<VoyageCrew> selectByVoyageId(@Param("voyageId") Long voyageId);

    void deleteByVoyageId(@Param("voyageId") Long voyageId);
}
