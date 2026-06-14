package com.fishery.sea.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fishery.sea.entity.VesselPosition;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface VesselPositionMapper extends BaseMapper<VesselPosition> {

    VesselPosition selectLatestByVesselId(@Param("vesselId") Long vesselId);

    List<VesselPosition> selectByVoyageId(@Param("voyageId") Long voyageId);

    List<VesselPosition> selectByVesselIdAndTimeRange(@Param("vesselId") Long vesselId,
                                                      @Param("startTime") LocalDateTime startTime,
                                                      @Param("endTime") LocalDateTime endTime);
}
