package com.fishery.portreturn.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fishery.common.exception.BusinessException;
import com.fishery.common.util.IdempotentKeyGenerator;
import com.fishery.common.util.PageQuery;
import com.fishery.common.util.PageResult;
import com.fishery.portreturn.entity.CatchRecord;
import com.fishery.portreturn.entity.IllegalFishType;
import com.fishery.portreturn.mapper.CatchRecordMapper;
import com.fishery.portreturn.mapper.IllegalFishTypeMapper;
import com.fishery.voyage.entity.VoyageDeclaration;
import com.fishery.voyage.service.VoyageDeclarationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CatchRecordService {

    private final CatchRecordMapper catchRecordMapper;
    private final IllegalFishTypeMapper illegalFishTypeMapper;
    private final VoyageDeclarationService voyageService;

    @Transactional
    public CatchRecord createOrUpdateCatchRecord(CatchRecord record) {
        VoyageDeclaration voyage = voyageService.getDeclaration(record.getVoyageId());
        record.setVesselId(voyage.getVesselId());
        record.setVesselNo(voyage.getVesselNo());

        verifySourceLegality(record, voyage);

        String idempotentKey = IdempotentKeyGenerator.generateCatchRecordKey(
                record.getVoyageId(), record.getFishType(), record.getWeight());
        record.setIdempotentKey(idempotentKey);

        CatchRecord existing = catchRecordMapper.selectByIdempotentKey(idempotentKey);
        if (existing != null) {
            log.info("渔获记录已存在，执行幂等更新: catchRecordId={}, key={}", existing.getId(), idempotentKey);
            copyNonNullFields(record, existing);
            catchRecordMapper.updateById(existing);
            return existing;
        }

        if (record.getStatus() == null) {
            record.setStatus(CatchRecord.STATUS_PENDING);
        }
        if (record.getTotalValue() == null && record.getWeight() != null && record.getUnitPrice() != null) {
            record.setTotalValue(record.getWeight().multiply(record.getUnitPrice()));
        }
        catchRecordMapper.insert(record);
        log.info("创建渔获记录: catchRecordId={}, voyageNo={}, fishType={}",
                record.getId(), record.getVoyageNo(), record.getFishType());
        return record;
    }

    @Transactional
    public List<CatchRecord> batchCreateOrUpdateCatchRecords(List<CatchRecord> records) {
        return records.stream()
                .map(this::createOrUpdateCatchRecord)
                .collect(Collectors.toList());
    }

    private void verifySourceLegality(CatchRecord record, VoyageDeclaration voyage) {
        int legality = CatchRecord.SOURCE_LEGAL;
        StringBuilder comment = new StringBuilder();

        Set<String> illegalFishTypes = illegalFishTypeMapper.selectAllActive().stream()
                .filter(f -> f.getEffectiveDate() == null || !LocalDate.now().isBefore(f.getEffectiveDate()))
                .filter(f -> f.getExpiryDate() == null || !LocalDate.now().isAfter(f.getExpiryDate()))
                .map(IllegalFishType::getFishTypeName)
                .collect(Collectors.toSet());

        if (record.getFishType() != null && illegalFishTypes.contains(record.getFishType())) {
            legality = CatchRecord.SOURCE_ILLEGAL;
            comment.append("渔获品类[")
                    .append(record.getFishType())
                    .append("]属于禁止捕捞品类;");
        }

        if (StringUtils.hasText(voyage.getTargetSeaArea()) && StringUtils.hasText(record.getFishingSeaArea())) {
            if (!record.getFishingSeaArea().contains(voyage.getTargetSeaArea())
                    && !voyage.getTargetSeaArea().contains(record.getFishingSeaArea())) {
                legality = Math.max(legality, CatchRecord.SOURCE_SUSPICIOUS);
                comment.append("捕捞海域[").append(record.getFishingSeaArea())
                        .append("]与申报作业海域[").append(voyage.getTargetSeaArea())
                        .append("]不一致;");
            }
        }

        record.setSourceLegality(legality);
        record.setSourceVerifyComment(comment.length() > 0 ? comment.toString() : null);

        if (legality == CatchRecord.SOURCE_ILLEGAL) {
            log.warn("渔获来源非法: voyageNo={}, fishType={}, comment={}",
                    record.getVoyageNo(), record.getFishType(), comment);
        }
    }

    private void copyNonNullFields(CatchRecord source, CatchRecord target) {
        if (source.getFishType() != null) target.setFishType(source.getFishType());
        if (source.getFishTypeCode() != null) target.setFishTypeCode(source.getFishTypeCode());
        if (source.getWeight() != null) target.setWeight(source.getWeight());
        if (source.getUnitPrice() != null) target.setUnitPrice(source.getUnitPrice());
        if (source.getTotalValue() != null) target.setTotalValue(source.getTotalValue());
        if (source.getFishingSeaArea() != null) target.setFishingSeaArea(source.getFishingSeaArea());
        if (source.getFishingSeaAreaCode() != null) target.setFishingSeaAreaCode(source.getFishingSeaAreaCode());
        if (source.getSourceLegality() != null) target.setSourceLegality(source.getSourceLegality());
        if (source.getRemark() != null) target.setRemark(source.getRemark());
    }

    @Transactional
    public void verifyCatchRecord(Long recordId, boolean passed, String comment) {
        CatchRecord record = getCatchRecord(recordId);
        record.setStatus(passed ? CatchRecord.STATUS_VERIFIED : CatchRecord.STATUS_REJECTED);
        if (record.getSourceVerifyComment() == null) {
            record.setSourceVerifyComment(comment);
        } else {
            record.setSourceVerifyComment(record.getSourceVerifyComment() + "; 审核:" + comment);
        }
        catchRecordMapper.updateById(record);
    }

    public CatchRecord getCatchRecord(Long id) {
        CatchRecord record = catchRecordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException("渔获记录不存在");
        }
        return record;
    }

    public List<CatchRecord> listByRegistrationId(Long registrationId) {
        return catchRecordMapper.selectByRegistrationId(registrationId);
    }

    public List<CatchRecord> listByVoyageId(Long voyageId) {
        return catchRecordMapper.selectByVoyageId(voyageId);
    }

    public PageResult<CatchRecord> pageCatchRecords(PageQuery query, Long voyageId, Integer sourceLegality, Integer status, String keyword) {
        LambdaQueryWrapper<CatchRecord> wrapper = new LambdaQueryWrapper<>();
        if (voyageId != null) {
            wrapper.eq(CatchRecord::getVoyageId, voyageId);
        }
        if (sourceLegality != null) {
            wrapper.eq(CatchRecord::getSourceLegality, sourceLegality);
        }
        if (status != null) {
            wrapper.eq(CatchRecord::getStatus, status);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(CatchRecord::getFishType, keyword)
                    .or().like(CatchRecord::getRegistrationNo, keyword));
        }
        wrapper.orderByDesc(CatchRecord::getCreateTime);
        Page<CatchRecord> page = catchRecordMapper.selectPage(Page.of(query.getCurrent(), query.getSize()), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    public BigDecimal sumWeightByVoyageId(Long voyageId) {
        BigDecimal result = catchRecordMapper.sumWeightByVoyageId(voyageId);
        return result != null ? result : BigDecimal.ZERO;
    }

    public BigDecimal sumWeightByTimeRange(java.time.LocalDateTime startTime, java.time.LocalDateTime endTime) {
        BigDecimal result = catchRecordMapper.sumWeightByTimeRange(startTime, endTime);
        return result != null ? result : BigDecimal.ZERO;
    }
}
