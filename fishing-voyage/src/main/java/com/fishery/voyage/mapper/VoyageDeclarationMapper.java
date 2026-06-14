package com.fishery.voyage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fishery.voyage.entity.VoyageDeclaration;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface VoyageDeclarationMapper extends BaseMapper<VoyageDeclaration> {

    VoyageDeclaration selectByVoyageNo(@Param("voyageNo") String voyageNo);

    List<VoyageDeclaration> selectByVesselIdAndStatus(@Param("vesselId") Long vesselId, @Param("status") Integer status);

    List<VoyageDeclaration> selectActiveByVesselId(@Param("vesselId") Long vesselId);

    long countByStatus(@Param("status") Integer status);

    long countByStatusAndTimeRange(@Param("status") Integer status,
                                   @Param("startTime") LocalDateTime startTime,
                                   @Param("endTime") LocalDateTime endTime);
}
