package com.fishery.sea.service;

import com.fishery.sea.entity.VesselPosition;
import com.fishery.sea.mapper.VesselPositionMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class VesselPositionMapperProxy {

    private final VesselPositionMapper mapper;

    public VesselPositionMapperProxy(VesselPositionMapper mapper) {
        this.mapper = mapper;
    }

    public int insert(VesselPosition position) {
        return mapper.insert(position);
    }

    public VesselPosition selectLatestByVesselId(Long vesselId) {
        return mapper.selectLatestByVesselId(vesselId);
    }

    public List<VesselPosition> selectByVoyageId(Long voyageId) {
        return mapper.selectByVoyageId(voyageId);
    }

    public List<VesselPosition> selectByVesselIdAndTimeRange(Long vesselId,
                                                             LocalDateTime startTime,
                                                             LocalDateTime endTime) {
        return mapper.selectByVesselIdAndTimeRange(vesselId, startTime, endTime);
    }
}
