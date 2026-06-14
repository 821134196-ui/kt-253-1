package com.fishery.compliance.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fishery.common.exception.BusinessException;
import com.fishery.common.util.IdGenerator;
import com.fishery.common.util.PageQuery;
import com.fishery.common.util.PageResult;
import com.fishery.compliance.entity.PenaltyDecision;
import com.fishery.compliance.entity.ViolationRecord;
import com.fishery.compliance.mapper.PenaltyDecisionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PenaltyDecisionService {

    private final PenaltyDecisionMapper penaltyMapper;

    @Transactional
    public Long createPenalty(PenaltyDecision penalty) {
        penalty.setPenaltyNo(IdGenerator.generateBizNo("PN"));
        if (penalty.getStatus() == null) {
            penalty.setStatus(PenaltyDecision.STATUS_PENDING);
        }
        if (penalty.getDecisionTime() == null) {
            penalty.setDecisionTime(LocalDateTime.now());
        }
        if (penalty.getEffectiveDate() == null) {
            penalty.setEffectiveDate(LocalDateTime.now());
        }
        penaltyMapper.insert(penalty);
        log.info("创建处罚决定: penaltyNo={}, target={}", penalty.getPenaltyNo(), penalty.getTargetName());
        return penalty.getId();
    }

    @Transactional
    public void makeEffective(Long penaltyId) {
        PenaltyDecision penalty = getPenalty(penaltyId);
        penalty.setStatus(PenaltyDecision.STATUS_EFFECTIVE);
        penalty.setEffectiveDate(LocalDateTime.now());
        penaltyMapper.updateById(penalty);
    }

    @Transactional
    public void markExecuted(Long penaltyId) {
        PenaltyDecision penalty = getPenalty(penaltyId);
        penalty.setStatus(PenaltyDecision.STATUS_EXECUTED);
        penaltyMapper.updateById(penalty);
    }

    @Transactional
    public void appealPenalty(Long penaltyId, String appealReason) {
        PenaltyDecision penalty = getPenalty(penaltyId);
        penalty.setStatus(PenaltyDecision.STATUS_APPEALED);
        penalty.setRemark((penalty.getRemark() == null ? "" : penalty.getRemark() + "; ") + "申诉: " + appealReason);
        penaltyMapper.updateById(penalty);
    }

    @Transactional
    public void overrulePenalty(Long penaltyId, String reason) {
        PenaltyDecision penalty = getPenalty(penaltyId);
        penalty.setStatus(PenaltyDecision.STATUS_OVERRULED);
        penalty.setRemark((penalty.getRemark() == null ? "" : penalty.getRemark() + "; ") + "撤销: " + reason);
        penaltyMapper.updateById(penalty);
    }

    public PenaltyDecision getPenalty(Long id) {
        PenaltyDecision penalty = penaltyMapper.selectById(id);
        if (penalty == null) {
            throw new BusinessException("处罚决定不存在");
        }
        return penalty;
    }

    public List<PenaltyDecision> listByViolationId(Long violationId) {
        return penaltyMapper.selectByViolationId(violationId);
    }

    public PageResult<PenaltyDecision> pagePenalties(PageQuery query, Integer targetType, Long targetId, Integer status) {
        LambdaQueryWrapper<PenaltyDecision> wrapper = new LambdaQueryWrapper<>();
        if (targetType != null) {
            wrapper.eq(PenaltyDecision::getTargetType, targetType);
        }
        if (targetId != null) {
            wrapper.eq(PenaltyDecision::getTargetId, targetId);
        }
        if (status != null) {
            wrapper.eq(PenaltyDecision::getStatus, status);
        }
        wrapper.orderByDesc(PenaltyDecision::getDecisionTime);
        Page<PenaltyDecision> page = penaltyMapper.selectPage(Page.of(query.getCurrent(), query.getSize()), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }
}
