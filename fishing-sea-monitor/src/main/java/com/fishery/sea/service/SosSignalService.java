package com.fishery.sea.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fishery.common.exception.BusinessException;
import com.fishery.common.util.PageQuery;
import com.fishery.common.util.PageResult;
import com.fishery.sea.entity.SosSignal;
import com.fishery.sea.entity.VesselPosition;
import com.fishery.sea.mapper.SosSignalMapper;
import com.fishery.voyage.entity.VoyageDeclaration;
import com.fishery.voyage.enums.VoyageStatus;
import com.fishery.voyage.service.VoyageDeclarationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SosSignalService {

    private final SosSignalMapper sosMapper;
    private final VoyageDeclarationService voyageService;
    private final VesselPositionService positionService;

    @Transactional
    public Long triggerSos(SosSignal signal) {
        if (signal.getSignalTime() == null) {
            signal.setSignalTime(LocalDateTime.now());
        }
        signal.setStatus(SosSignal.STATUS_PENDING);

        List<VoyageDeclaration> activeVoyages = voyageService.getActiveVoyagesByVessel(signal.getVesselId());
        activeVoyages.stream()
                .filter(v -> VoyageStatus.AT_SEA.getCode().equals(v.getStatus())
                        || VoyageStatus.RETURNING.getCode().equals(v.getStatus()))
                .findFirst()
                .ifPresent(v -> {
                    signal.setVoyageId(v.getId());
                    signal.setVoyageNo(v.getVoyageNo());
                });

        if (signal.getLongitude() == null || signal.getLatitude() == null) {
            VesselPosition latestPos = positionService.getLatestPosition(signal.getVesselId());
            if (latestPos != null) {
                signal.setLongitude(latestPos.getLongitude());
                signal.setLatitude(latestPos.getLatitude());
            }
        }

        sosMapper.insert(signal);
        log.error("SOS求救信号触发: signalId={}, vesselId={}, vesselName={}, lon={}, lat={}",
                signal.getId(), signal.getVesselId(), signal.getVesselName(),
                signal.getLongitude(), signal.getLatitude());
        return signal.getId();
    }

    @Transactional
    public void respondToSos(Long sosId, String responder, String respondContent) {
        SosSignal signal = sosMapper.selectById(sosId);
        if (signal == null) {
            throw new BusinessException("SOS信号不存在");
        }
        signal.setStatus(SosSignal.STATUS_RESPONDING);
        signal.setResponder(responder);
        signal.setRespondTime(LocalDateTime.now());
        signal.setRespondContent(respondContent);
        sosMapper.updateById(signal);
        log.info("响应SOS: sosId={}, responder={}", sosId, responder);
    }

    @Transactional
    public void startRescue(Long sosId, String responder) {
        SosSignal signal = sosMapper.selectById(sosId);
        if (signal == null) {
            throw new BusinessException("SOS信号不存在");
        }
        signal.setStatus(SosSignal.STATUS_RESCUING);
        if (signal.getResponder() == null) {
            signal.setResponder(responder);
            signal.setRespondTime(LocalDateTime.now());
        }
        sosMapper.updateById(signal);
    }

    @Transactional
    public void resolveSos(Long sosId, String remark, boolean isFalseAlarm) {
        SosSignal signal = sosMapper.selectById(sosId);
        if (signal == null) {
            throw new BusinessException("SOS信号不存在");
        }
        signal.setStatus(isFalseAlarm ? SosSignal.STATUS_FALSE_ALARM : SosSignal.STATUS_RESOLVED);
        signal.setResolveTime(LocalDateTime.now());
        signal.setResolveRemark(remark);
        sosMapper.updateById(signal);
        log.info("SOS已处理: sosId={}, resolved={}, remark={}", sosId, !isFalseAlarm, remark);
    }

    public SosSignal getSos(Long id) {
        SosSignal signal = sosMapper.selectById(id);
        if (signal == null) {
            throw new BusinessException("SOS信号不存在");
        }
        return signal;
    }

    public PageResult<SosSignal> pageSosSignals(PageQuery query, Long vesselId, Integer status, Integer signalType) {
        LambdaQueryWrapper<SosSignal> wrapper = new LambdaQueryWrapper<>();
        if (vesselId != null) {
            wrapper.eq(SosSignal::getVesselId, vesselId);
        }
        if (status != null) {
            wrapper.eq(SosSignal::getStatus, status);
        }
        if (signalType != null) {
            wrapper.eq(SosSignal::getSignalType, signalType);
        }
        wrapper.orderByDesc(SosSignal::getSignalTime);
        Page<SosSignal> page = sosMapper.selectPage(Page.of(query.getCurrent(), query.getSize()), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    public List<SosSignal> listByVoyageId(Long voyageId) {
        return sosMapper.selectByVoyageId(voyageId);
    }

    public long countPending() {
        return sosMapper.countPending();
    }
}
