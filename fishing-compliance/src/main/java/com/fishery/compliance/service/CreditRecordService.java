package com.fishery.compliance.service;

import com.fishery.compliance.entity.CreditRecord;
import com.fishery.compliance.entity.ViolationRecord;
import com.fishery.compliance.mapper.CreditRecordMapper;
import com.fishery.vessel.entity.Blacklist;
import com.fishery.vessel.service.FishingVesselService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CreditRecordService {

    private final CreditRecordMapper creditRecordMapper;
    private final FishingVesselService vesselService;

    @Transactional
    public CreditRecord deductCredit(Integer targetType, Long targetId, String targetNo, String targetName,
                                     int scoreDelta, Long relatedViolationId, String relatedViolationNo,
                                     String reason, String operator) {
        if (targetType == ViolationRecord.TYPE_VESSEL) {
            var vessel = vesselService.getVessel(targetId);
            int scoreBefore = vessel.getCreditScore() != null ? vessel.getCreditScore() : 100;
            int scoreAfter = Math.max(0, scoreBefore - scoreDelta);

            vesselService.updateCreditScore(targetId, -scoreDelta);

            CreditRecord record = createCreditRecord(targetType, targetId, targetNo, targetName,
                    CreditRecord.TYPE_DEDUCTION, -scoreDelta, scoreBefore, scoreAfter,
                    relatedViolationId, relatedViolationNo, reason, operator);
            log.info("信用扣分: vesselId={}, before={}, after={}, delta={}, reason={}",
                    targetId, scoreBefore, scoreAfter, -scoreDelta, reason);
            return record;
        }
        return null;
    }

    @Transactional
    public CreditRecord rewardCredit(Integer targetType, Long targetId, String targetNo, String targetName,
                                     int scoreDelta, String reason, String operator) {
        if (targetType == ViolationRecord.TYPE_VESSEL) {
            var vessel = vesselService.getVessel(targetId);
            int scoreBefore = vessel.getCreditScore() != null ? vessel.getCreditScore() : 100;
            int scoreAfter = Math.min(100, scoreBefore + scoreDelta);

            vesselService.updateCreditScore(targetId, scoreDelta);

            CreditRecord record = createCreditRecord(targetType, targetId, targetNo, targetName,
                    CreditRecord.TYPE_REWARD, scoreDelta, scoreBefore, scoreAfter,
                    null, null, reason, operator);
            log.info("信用奖励: vesselId={}, before={}, after={}, delta={}, reason={}",
                    targetId, scoreBefore, scoreAfter, scoreDelta, reason);
            return record;
        }
        return null;
    }

    @Transactional
    public CreditRecord restoreCredit(Integer targetType, Long targetId, String targetNo, String targetName,
                                      int scoreDelta, String reason, String operator) {
        if (targetType == ViolationRecord.TYPE_VESSEL) {
            var vessel = vesselService.getVessel(targetId);
            int scoreBefore = vessel.getCreditScore() != null ? vessel.getCreditScore() : 100;
            int scoreAfter = Math.min(100, scoreBefore + scoreDelta);

            vesselService.updateCreditScore(targetId, scoreDelta);

            CreditRecord record = createCreditRecord(targetType, targetId, targetNo, targetName,
                    CreditRecord.TYPE_RESTORE, scoreDelta, scoreBefore, scoreAfter,
                    null, null, reason, operator);
            log.info("信用恢复: vesselId={}, before={}, after={}, delta={}, reason={}",
                    targetId, scoreBefore, scoreAfter, scoreDelta, reason);
            return record;
        }
        return null;
    }

    private CreditRecord createCreditRecord(Integer targetType, Long targetId, String targetNo, String targetName,
                                            Integer changeType, int scoreChange, int scoreBefore, int scoreAfter,
                                            Long relatedViolationId, String relatedViolationNo,
                                            String reason, String operator) {
        CreditRecord record = new CreditRecord();
        record.setTargetType(targetType);
        record.setTargetId(targetId);
        record.setTargetNo(targetNo);
        record.setTargetName(targetName);
        record.setChangeType(changeType);
        record.setScoreChange(scoreChange);
        record.setScoreBefore(scoreBefore);
        record.setScoreAfter(scoreAfter);
        record.setRelatedViolationId(relatedViolationId);
        record.setRelatedViolationNo(relatedViolationNo);
        record.setReason(reason);
        record.setOperator(operator);
        record.setOperateTime(LocalDateTime.now());
        creditRecordMapper.insert(record);
        return record;
    }

    public List<CreditRecord> listByTarget(Integer targetType, Long targetId) {
        return creditRecordMapper.selectByTargetId(targetType, targetId);
    }

    public int getDefaultDeductionBySeverity(Integer severity) {
        return switch (severity) {
            case ViolationRecord.SEVERITY_MINOR -> 5;
            case ViolationRecord.SEVERITY_MODERATE -> 10;
            case ViolationRecord.SEVERITY_SERIOUS -> 20;
            case ViolationRecord.SEVERITY_CRITICAL -> 40;
            default -> 5;
        };
    }
}
