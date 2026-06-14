package com.fishery.compliance.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fishery.common.exception.BusinessException;
import com.fishery.common.util.PageQuery;
import com.fishery.common.util.PageResult;
import com.fishery.compliance.entity.RectificationRecord;
import com.fishery.compliance.entity.ViolationRecord;
import com.fishery.compliance.mapper.RectificationRecordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RectificationRecordService {

    private final RectificationRecordMapper rectificationMapper;
    private final ViolationRecordService violationService;

    @Transactional
    public Long createRectification(ViolationRecord violation, String operator) {
        RectificationRecord rectification = new RectificationRecord();
        rectification.setViolationId(violation.getId());
        rectification.setViolationNo(violation.getViolationNo());
        rectification.setTargetType(violation.getTargetType());
        rectification.setTargetId(violation.getTargetId());
        rectification.setTargetNo(violation.getTargetNo());
        rectification.setTargetName(violation.getTargetName());
        rectification.setRectificationContent("针对违规[" + violation.getViolationTypeDesc() + "]进行整改");
        rectification.setDeadline(LocalDateTime.now().plusDays(15));
        rectification.setStatus(RectificationRecord.STATUS_IN_PROGRESS);
        rectification.setRemark("由系统自动创建，操作人: " + operator);
        rectificationMapper.insert(rectification);
        log.info("创建整改记录: rectificationId={}, violationNo={}", rectification.getId(), violation.getViolationNo());
        return rectification.getId();
    }

    @Transactional
    public void submitRectification(Long id, String content, String evidence) {
        RectificationRecord rectification = getRectification(id);
        rectification.setStatus(RectificationRecord.STATUS_SUBMITTED);
        rectification.setSubmitTime(LocalDateTime.now());
        rectification.setSubmitContent(content);
        rectification.setSubmitEvidence(evidence);
        rectificationMapper.updateById(rectification);
        log.info("提交整改报告: rectificationId={}", id);
    }

    @Transactional
    public void verifyRectification(Long id, String verifier, boolean passed, String comment) {
        RectificationRecord rectification = getRectification(id);
        rectification.setStatus(passed ? RectificationRecord.STATUS_VERIFIED : RectificationRecord.STATUS_REJECTED);
        rectification.setVerifier(verifier);
        rectification.setVerifyTime(LocalDateTime.now());
        rectification.setVerifyComment(comment);
        rectificationMapper.updateById(rectification);

        if (passed) {
            ViolationRecord violation = violationService.getViolation(rectification.getViolationId());
            if (ViolationRecord.STATUS_RECTIFYING == violation.getStatus()) {
                violationService.completeViolation(rectification.getViolationId(), "整改审核通过");
            }
        }
        log.info("审核整改报告: rectificationId={}, passed={}", id, passed);
    }

    public RectificationRecord getRectification(Long id) {
        RectificationRecord rectification = rectificationMapper.selectById(id);
        if (rectification == null) {
            throw new BusinessException("整改记录不存在");
        }
        return rectification;
    }

    public List<RectificationRecord> listByViolationId(Long violationId) {
        return rectificationMapper.selectByViolationId(violationId);
    }

    public PageResult<RectificationRecord> pageRectifications(PageQuery query, Integer targetType, Long targetId, Integer status) {
        LambdaQueryWrapper<RectificationRecord> wrapper = new LambdaQueryWrapper<>();
        if (targetType != null) {
            wrapper.eq(RectificationRecord::getTargetType, targetType);
        }
        if (targetId != null) {
            wrapper.eq(RectificationRecord::getTargetId, targetId);
        }
        if (status != null) {
            wrapper.eq(RectificationRecord::getStatus, status);
        }
        wrapper.orderByDesc(RectificationRecord::getCreateTime);
        Page<RectificationRecord> page = rectificationMapper.selectPage(Page.of(query.getCurrent(), query.getSize()), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }
}
