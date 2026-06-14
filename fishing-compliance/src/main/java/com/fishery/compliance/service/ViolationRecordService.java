package com.fishery.compliance.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fishery.common.exception.BusinessException;
import com.fishery.common.util.IdGenerator;
import com.fishery.common.util.PageQuery;
import com.fishery.common.util.PageResult;
import com.fishery.compliance.entity.ViolationRecord;
import com.fishery.compliance.mapper.ViolationRecordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ViolationRecordService {

    private final ViolationRecordMapper violationMapper;
    private final CreditRecordService creditRecordService;
    private final PenaltyDecisionService penaltyService;
    private final RectificationRecordService rectificationService;

    @Transactional
    public Long createViolation(ViolationRecord violation) {
        violation.setViolationNo(IdGenerator.generateBizNo("VL"));
        if (violation.getStatus() == null) {
            violation.setStatus(ViolationRecord.STATUS_PENDING);
        }
        if (violation.getViolationTime() == null) {
            violation.setViolationTime(LocalDateTime.now());
        }
        if (violation.getSeverity() != null && violation.getCreditDeduction() == null) {
            violation.setCreditDeduction(creditRecordService.getDefaultDeductionBySeverity(violation.getSeverity()));
        }
        violationMapper.insert(violation);
        log.info("创建违规记录: violationNo={}, target={}, type={}",
                violation.getViolationNo(), violation.getTargetName(), violation.getViolationTypeDesc());
        return violation.getId();
    }

    @Transactional
    public void penalizeAndDeduct(Long violationId, String operator) {
        ViolationRecord violation = getViolation(violationId);

        if (violation.getCreditDeduction() != null && violation.getCreditDeduction() > 0) {
            creditRecordService.deductCredit(
                    violation.getTargetType(),
                    violation.getTargetId(),
                    violation.getTargetNo(),
                    violation.getTargetName(),
                    violation.getCreditDeduction(),
                    violation.getId(),
                    violation.getViolationNo(),
                    "违规扣分: " + violation.getViolationTypeDesc(),
                    operator
            );
        }

        violation.setStatus(ViolationRecord.STATUS_PENALIZED);
        violationMapper.updateById(violation);

        if (violation.getSeverity() != null && violation.getSeverity() >= ViolationRecord.SEVERITY_MODERATE) {
            rectificationService.createRectification(violation, operator);
            violation.setStatus(ViolationRecord.STATUS_RECTIFYING);
            violationMapper.updateById(violation);
        }

        log.info("违规处罚执行: violationId={}, deduction={}", violationId, violation.getCreditDeduction());
    }

    @Transactional
    public void completeViolation(Long violationId, String remark) {
        ViolationRecord violation = getViolation(violationId);
        violation.setStatus(ViolationRecord.STATUS_COMPLETED);
        if (remark != null) {
            violation.setRemark(remark);
        }
        violationMapper.updateById(violation);
        log.info("违规处理完成: violationId={}", violationId);
    }

    @Transactional
    public void appealViolation(Long violationId, String appealReason) {
        ViolationRecord violation = getViolation(violationId);
        violation.setStatus(ViolationRecord.STATUS_APPEALING);
        violation.setRemark((violation.getRemark() == null ? "" : violation.getRemark() + "; ") + "申诉: " + appealReason);
        violationMapper.updateById(violation);
    }

    @Transactional
    public void cancelViolation(Long violationId, String reason, String operator) {
        ViolationRecord violation = getViolation(violationId);
        if (violation.getCreditDeduction() != null && violation.getCreditDeduction() > 0) {
            creditRecordService.restoreCredit(
                    violation.getTargetType(),
                    violation.getTargetId(),
                    violation.getTargetNo(),
                    violation.getTargetName(),
                    violation.getCreditDeduction(),
                    "撤销违规恢复信用: " + reason,
                    operator
            );
        }
        violation.setStatus(ViolationRecord.STATUS_CANCELLED);
        violation.setRemark((violation.getRemark() == null ? "" : violation.getRemark() + "; ") + "撤销原因: " + reason);
        violationMapper.updateById(violation);
        log.info("撤销违规记录: violationId={}", violationId);
    }

    public ViolationRecord getViolation(Long id) {
        ViolationRecord violation = violationMapper.selectById(id);
        if (violation == null) {
            throw new BusinessException("违规记录不存在");
        }
        return violation;
    }

    public PageResult<ViolationRecord> pageViolations(PageQuery query, Integer targetType, Long targetId,
                                                      Integer status, Integer severity, String keyword) {
        LambdaQueryWrapper<ViolationRecord> wrapper = new LambdaQueryWrapper<>();
        if (targetType != null) {
            wrapper.eq(ViolationRecord::getTargetType, targetType);
        }
        if (targetId != null) {
            wrapper.eq(ViolationRecord::getTargetId, targetId);
        }
        if (status != null) {
            wrapper.eq(ViolationRecord::getStatus, status);
        }
        if (severity != null) {
            wrapper.eq(ViolationRecord::getSeverity, severity);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(ViolationRecord::getViolationNo, keyword)
                    .or().like(ViolationRecord::getTargetName, keyword)
                    .or().like(ViolationRecord::getTargetNo, keyword));
        }
        wrapper.orderByDesc(ViolationRecord::getViolationTime);
        Page<ViolationRecord> page = violationMapper.selectPage(Page.of(query.getCurrent(), query.getSize()), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    public List<ViolationRecord> listPendingByVesselId(Long vesselId) {
        return violationMapper.selectPendingByVesselId(vesselId);
    }

    public boolean hasUnresolvedViolation(Long targetId, Integer targetType) {
        List<ViolationRecord> records = violationMapper.selectByTargetId(targetType, targetId);
        return records.stream().anyMatch(v ->
                ViolationRecord.STATUS_PENDING == v.getStatus()
                        || ViolationRecord.STATUS_PENALIZED == v.getStatus()
                        || ViolationRecord.STATUS_RECTIFYING == v.getStatus()
                        || ViolationRecord.STATUS_APPEALING == v.getStatus()
        );
    }
}
