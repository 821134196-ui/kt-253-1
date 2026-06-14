package com.fishery.portreturn.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fishery.portreturn.entity.PortReturnRegistration;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface PortReturnRegistrationMapper extends BaseMapper<PortReturnRegistration> {

    PortReturnRegistration selectByIdempotentKey(@Param("idempotentKey") String idempotentKey);

    PortReturnRegistration selectByVoyageId(@Param("voyageId") Long voyageId);

    long countByStatus(@Param("status") Integer status);

    long countByTimeRange(@Param("startTime") LocalDateTime startTime,
                          @Param("endTime") LocalDateTime endTime);
}
