package com.fishery.portreturn.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fishery.portreturn.entity.CatchRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface CatchRecordMapper extends BaseMapper<CatchRecord> {

    CatchRecord selectByIdempotentKey(@Param("idempotentKey") String idempotentKey);

    List<CatchRecord> selectByRegistrationId(@Param("registrationId") Long registrationId);

    List<CatchRecord> selectByVoyageId(@Param("voyageId") Long voyageId);

    BigDecimal sumWeightByVoyageId(@Param("voyageId") Long voyageId);

    BigDecimal sumWeightByTimeRange(@Param("startTime") java.time.LocalDateTime startTime,
                                     @Param("endTime") java.time.LocalDateTime endTime);
}
