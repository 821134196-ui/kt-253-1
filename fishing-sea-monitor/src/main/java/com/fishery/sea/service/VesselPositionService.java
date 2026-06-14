package com.fishery.sea.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fishery.common.exception.BusinessException;
import com.fishery.common.util.PageQuery;
import com.fishery.common.util.PageResult;
import com.fishery.sea.entity.BorderAlert;
import com.fishery.sea.entity.SensitiveSeaArea;
import com.fishery.sea.entity.VesselPosition;
import com.fishery.sea.mapper.BorderAlertMapper;
import com.fishery.voyage.entity.VoyageDeclaration;
import com.fishery.voyage.enums.VoyageStatus;
import com.fishery.voyage.service.VoyageDeclarationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class VesselPositionService {

    private final VesselPositionMapperProxy positionMapper;
    private final BorderAlertMapper borderAlertMapper;
    private final BorderDetectionService borderDetectionService;
    private final VoyageDeclarationService voyageService;

    @Transactional
    public Long reportPosition(VesselPosition position) {
        if (position.getReportTime() == null) {
            position.setReportTime(LocalDateTime.now());
        }

        VoyageDeclaration activeVoyage = resolveActiveVoyage(position.getVesselId());
        if (activeVoyage != null) {
            position.setVoyageId(activeVoyage.getId());
            position.setVoyageNo(activeVoyage.getVoyageNo());
        }

        positionMapper.insert(position);

        Optional<SensitiveSeaArea> crossedArea = borderDetectionService.detectBorderCrossing(position);
        if (crossedArea.isPresent()) {
            createBorderAlert(position, crossedArea.get(), activeVoyage);
        }

        return position.getId();
    }

    private VoyageDeclaration resolveActiveVoyage(Long vesselId) {
        List<VoyageDeclaration> activeVoyages = voyageService.getActiveVoyagesByVessel(vesselId);
        return activeVoyages.stream()
                .filter(v -> VoyageStatus.AT_SEA.getCode().equals(v.getStatus())
                        || VoyageStatus.RETURNING.getCode().equals(v.getStatus()))
                .findFirst()
                .orElse(null);
    }

    private void createBorderAlert(VesselPosition position, SensitiveSeaArea area, VoyageDeclaration voyage) {
        BorderAlert alert = new BorderAlert();
        alert.setVoyageId(voyage != null ? voyage.getId() : null);
        alert.setVoyageNo(voyage != null ? voyage.getVoyageNo() : null);
        alert.setVesselId(position.getVesselId());
        alert.setVesselNo(position.getVesselNo());
        alert.setVesselName(position.getVesselName());
        alert.setAlertType(mapAreaTypeToAlertType(area.getAreaType()));
        alert.setSensitiveAreaId(area.getId());
        alert.setSensitiveAreaName(area.getAreaName());
        alert.setSensitiveAreaCode(area.getAreaCode());
        alert.setAlertLongitude(position.getLongitude());
        alert.setAlertLatitude(position.getLatitude());
        alert.setAlertTime(position.getReportTime());
        alert.setSpeed(position.getSpeed());
        alert.setHeading(position.getHeading());
        alert.setStatus(BorderAlert.STATUS_PENDING);
        borderAlertMapper.insert(alert);
        log.warn("生成越界告警: alertId={}, vessel={}, area={}", alert.getId(), position.getVesselName(), area.getAreaName());
    }

    private Integer mapAreaTypeToAlertType(Integer areaType) {
        return switch (areaType) {
            case 1 -> BorderAlert.TYPE_FORBIDDEN_AREA;
            case 2 -> BorderAlert.TYPE_RESTRICTED_AREA;
            case 3 -> BorderAlert.TYPE_MILITARY_ZONE;
            case 4 -> BorderAlert.TYPE_BORDER_CROSSING;
            default -> BorderAlert.TYPE_FORBIDDEN_AREA;
        };
    }

    public VesselPosition getLatestPosition(Long vesselId) {
        return positionMapper.selectLatestByVesselId(vesselId);
    }

    public List<VesselPosition> listPositionHistory(Long voyageId) {
        return positionMapper.selectByVoyageId(voyageId);
    }

    public List<VesselPosition> listPositionByTime(Long vesselId, LocalDateTime startTime, LocalDateTime endTime) {
        return positionMapper.selectByVesselIdAndTimeRange(vesselId, startTime, endTime);
    }

    public PageResult<BorderAlert> pageBorderAlerts(PageQuery query, Long vesselId, Integer alertType, Integer status) {
        LambdaQueryWrapper<BorderAlert> wrapper = new LambdaQueryWrapper<>();
        if (vesselId != null) {
            wrapper.eq(BorderAlert::getVesselId, vesselId);
        }
        if (alertType != null) {
            wrapper.eq(BorderAlert::getAlertType, alertType);
        }
        if (status != null) {
            wrapper.eq(BorderAlert::getStatus, status);
        }
        wrapper.orderByDesc(BorderAlert::getAlertTime);
        Page<BorderAlert> page = borderAlertMapper.selectPage(Page.of(query.getCurrent(), query.getSize()), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Transactional
    public void acknowledgeAlert(Long alertId, String handler) {
        BorderAlert alert = borderAlertMapper.selectById(alertId);
        if (alert == null) {
            throw new BusinessException("告警不存在");
        }
        alert.setStatus(BorderAlert.STATUS_ACKNOWLEDGED);
        alert.setHandler(handler);
        alert.setHandleTime(LocalDateTime.now());
        borderAlertMapper.updateById(alert);
    }

    @Transactional
    public void handleAlert(Long alertId, String handler, String remark, boolean isFalseAlarm) {
        BorderAlert alert = borderAlertMapper.selectById(alertId);
        if (alert == null) {
            throw new BusinessException("告警不存在");
        }
        alert.setStatus(isFalseAlarm ? BorderAlert.STATUS_FALSE_ALARM : BorderAlert.STATUS_HANDLED);
        alert.setHandler(handler);
        alert.setHandleTime(LocalDateTime.now());
        alert.setHandleRemark(remark);
        borderAlertMapper.updateById(alert);
    }

    public long countPendingAlerts() {
        return borderAlertMapper.countPending();
    }
}
