package com.fishery.vessel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fishery.vessel.entity.VesselCertificate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface VesselCertificateMapper extends BaseMapper<VesselCertificate> {

    List<VesselCertificate> selectByVesselId(@Param("vesselId") Long vesselId);

    List<VesselCertificate> selectByVesselIdAndType(@Param("vesselId") Long vesselId, @Param("certType") Integer certType);

    List<VesselCertificate> selectExpiringCerts(@Param("date") LocalDate date);
}
