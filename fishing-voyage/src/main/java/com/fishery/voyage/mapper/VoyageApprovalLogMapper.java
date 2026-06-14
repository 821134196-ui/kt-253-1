package com.fishery.voyage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fishery.voyage.entity.VoyageApprovalLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface VoyageApprovalLogMapper extends BaseMapper<VoyageApprovalLog> {

    List<VoyageApprovalLog> selectByVoyageId(@Param("voyageId") Long voyageId);
}
