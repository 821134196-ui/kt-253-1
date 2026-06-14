package com.fishery.vessel.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fishery.common.exception.BusinessException;
import com.fishery.vessel.entity.VesselCertificate;
import com.fishery.vessel.mapper.VesselCertificateMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VesselCertificateService {

    private static final Set<Integer> VESSEL_REQUIRED_CERTS = Set.of(
            VesselCertificate.TYPE_FISHING_LICENSE,
            VesselCertificate.TYPE_INSPECTION_CERT,
            VesselCertificate.TYPE_INSURANCE
    );

    private static final Set<Integer> CREW_REQUIRED_CERTS = Set.of(
            VesselCertificate.TYPE_CREW_CERT
    );

    private final VesselCertificateMapper certMapper;

    public Long createCertificate(VesselCertificate cert) {
        if (cert.getStatus() == null) {
            cert.setStatus(VesselCertificate.STATUS_VALID);
        }
        if (cert.isExpired() && VesselCertificate.STATUS_VALID == cert.getStatus()) {
            cert.setStatus(VesselCertificate.STATUS_EXPIRED);
        }
        certMapper.insert(cert);
        return cert.getId();
    }

    public void updateCertificate(VesselCertificate cert) {
        VesselCertificate exist = certMapper.selectById(cert.getId());
        if (exist == null) {
            throw new BusinessException("证书不存在");
        }
        if (cert.isExpired() && VesselCertificate.STATUS_VALID == cert.getStatus()) {
            cert.setStatus(VesselCertificate.STATUS_EXPIRED);
        }
        certMapper.updateById(cert);
    }

    public VesselCertificate getCertificate(Long id) {
        VesselCertificate cert = certMapper.selectById(id);
        if (cert == null) {
            throw new BusinessException("证书不存在");
        }
        return cert;
    }

    public List<VesselCertificate> listByVesselId(Long vesselId) {
        return certMapper.selectByVesselId(vesselId);
    }

    public List<VesselCertificate> listByVesselIdAndType(Long vesselId, Integer certType) {
        return certMapper.selectByVesselIdAndType(vesselId, certType);
    }

    public List<VesselCertificate> listExpiringCerts(int daysBefore) {
        LocalDate date = LocalDate.now().plusDays(daysBefore);
        return certMapper.selectExpiringCerts(date);
    }

    public boolean hasValidVesselCertificates(Long vesselId) {
        List<VesselCertificate> certs = listByVesselId(vesselId);
        Set<Integer> validTypes = certs.stream()
                .filter(VesselCertificate::isValid)
                .map(VesselCertificate::getCertType)
                .collect(Collectors.toSet());
        return validTypes.containsAll(VESSEL_REQUIRED_CERTS);
    }

    public List<VesselCertificate> getExpiredVesselCerts(Long vesselId) {
        List<VesselCertificate> certs = listByVesselId(vesselId);
        return certs.stream()
                .filter(c -> VESSEL_REQUIRED_CERTS.contains(c.getCertType()))
                .filter(c -> !c.isValid())
                .collect(Collectors.toList());
    }

    public boolean hasValidCrewCertificates(Long crewId) {
        LambdaQueryWrapper<VesselCertificate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VesselCertificate::getCrewId, crewId);
        List<VesselCertificate> certs = certMapper.selectList(wrapper);
        Set<Integer> validTypes = certs.stream()
                .filter(VesselCertificate::isValid)
                .map(VesselCertificate::getCertType)
                .collect(Collectors.toSet());
        return validTypes.containsAll(CREW_REQUIRED_CERTS);
    }

    public List<VesselCertificate> getExpiredCrewCerts(Long crewId) {
        LambdaQueryWrapper<VesselCertificate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VesselCertificate::getCrewId, crewId);
        List<VesselCertificate> certs = certMapper.selectList(wrapper);
        return certs.stream()
                .filter(c -> CREW_REQUIRED_CERTS.contains(c.getCertType()))
                .filter(c -> !c.isValid())
                .collect(Collectors.toList());
    }

    public void checkAllCertsValid(Long vesselId, List<Long> crewIds) {
        List<VesselCertificate> expiredVesselCerts = getExpiredVesselCerts(vesselId);
        if (!expiredVesselCerts.isEmpty()) {
            String certNames = expiredVesselCerts.stream()
                    .map(VesselCertificate::getCertName)
                    .collect(Collectors.joining("、"));
            throw new BusinessException("渔船证书已过期或无效: " + certNames);
        }
        if (crewIds != null) {
            for (Long crewId : crewIds) {
                List<VesselCertificate> expiredCrewCerts = getExpiredCrewCerts(crewId);
                if (!expiredCrewCerts.isEmpty()) {
                    String certNames = expiredCrewCerts.stream()
                            .map(VesselCertificate::getCertName)
                            .collect(Collectors.joining("、"));
                    throw new BusinessException("船员证书已过期或无效: " + certNames);
                }
            }
        }
    }
}
