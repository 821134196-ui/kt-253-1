package com.fishery.portreturn.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fishery.common.exception.BusinessException;
import com.fishery.common.util.IdGenerator;
import com.fishery.common.util.IdempotentKeyGenerator;
import com.fishery.common.util.PageQuery;
import com.fishery.common.util.PageResult;
import com.fishery.portreturn.entity.PortReturnRegistration;
import com.fishery.portreturn.mapper.PortReturnRegistrationMapper;
import com.fishery.voyage.entity.VoyageDeclaration;
import com.fishery.voyage.enums.VoyageStatus;
import com.fishery.voyage.service.VoyageDeclarationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
@RequiredArgsConstructor
public class PortReturnRegistrationService {

    private final PortReturnRegistrationMapper registrationMapper;
    private final VoyageDeclarationService voyageService;
    private final CatchRecordService catchRecordService;

    @Transactional
    public PortReturnRegistration createOrUpdateRegistration(PortReturnRegistration registration) {
        Long voyageId = registration.getVoyageId();
        VoyageDeclaration voyage = voyageService.getDeclaration(voyageId);

        if (!VoyageStatus.AT_SEA.getCode().equals(voyage.getStatus())
                && !VoyageStatus.RETURNING.getCode().equals(voyage.getStatus())
                && !VoyageStatus.RETURNED.getCode().equals(voyage.getStatus())) {
            throw new BusinessException("航次状态不允许回港登记，当前状态: " + voyage.getStatus());
        }

        String idempotentKey = generateIdempotentKey(registration);
        registration.setIdempotentKey(idempotentKey);

        PortReturnRegistration existing = registrationMapper.selectByIdempotentKey(idempotentKey);
        if (existing != null) {
            log.info("回港登记已存在，执行幂等更新: registrationId={}, key={}", existing.getId(), idempotentKey);
            copyNonNullFields(registration, existing);
            registrationMapper.updateById(existing);
            return existing;
        }

        PortReturnRegistration existingByVoyage = registrationMapper.selectByVoyageId(voyageId);
        if (existingByVoyage != null) {
            log.info("该航次已存在回港登记，执行幂等更新: registrationId={}, voyageId={}",
                    existingByVoyage.getId(), voyageId);
            copyNonNullFields(registration, existingByVoyage);
            registrationMapper.updateById(existingByVoyage);
            return existingByVoyage;
        }

        registration.setRegistrationNo(IdGenerator.generateBizNo("RT"));
        registration.setVesselId(voyage.getVesselId());
        registration.setVesselNo(voyage.getVesselNo());
        registration.setVesselName(voyage.getVesselName());
        if (registration.getReturnTime() == null) {
            registration.setReturnTime(LocalDateTime.now());
        }
        if (registration.getActualDepartTime() == null) {
            registration.setActualDepartTime(voyage.getActualDepartTime());
        }
        if (registration.getStatus() == null) {
            registration.setStatus(PortReturnRegistration.STATUS_DRAFT);
        }
        registrationMapper.insert(registration);
        log.info("创建回港登记: registrationId={}, voyageNo={}", registration.getId(), registration.getVoyageNo());
        return registration;
    }

    private String generateIdempotentKey(PortReturnRegistration registration) {
        String dateStr = registration.getReturnTime() != null
                ? registration.getReturnTime().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                : LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return IdempotentKeyGenerator.generatePortReturnKey(registration.getVesselId(), dateStr);
    }

    private void copyNonNullFields(PortReturnRegistration source, PortReturnRegistration target) {
        if (source.getReturnPort() != null) target.setReturnPort(source.getReturnPort());
        if (source.getReturnTime() != null) target.setReturnTime(source.getReturnTime());
        if (source.getActualCrewCount() != null) target.setActualCrewCount(source.getActualCrewCount());
        if (source.getTotalCatchWeight() != null) target.setTotalCatchWeight(source.getTotalCatchWeight());
        if (source.getCatchSpeciesCount() != null) target.setCatchSpeciesCount(source.getCatchSpeciesCount());
        if (source.getOperator() != null) target.setOperator(source.getOperator());
        if (source.getRemark() != null) target.setRemark(source.getRemark());
    }

    @Transactional
    public void submitRegistration(Long registrationId) {
        PortReturnRegistration registration = getRegistration(registrationId);
        registration.setStatus(PortReturnRegistration.STATUS_SUBMITTED);
        registrationMapper.updateById(registration);
        log.info("提交回港登记: registrationId={}", registrationId);
    }

    @Transactional
    public void verifyRegistration(Long registrationId, String verifier, String comment, boolean passed) {
        PortReturnRegistration registration = getRegistration(registrationId);
        registration.setStatus(passed ? PortReturnRegistration.STATUS_VERIFIED : PortReturnRegistration.STATUS_DRAFT);
        registration.setVerifier(verifier);
        registration.setVerifyTime(LocalDateTime.now());
        registration.setVerifyComment(comment);
        registrationMapper.updateById(registration);

        if (passed) {
            VoyageDeclaration voyage = voyageService.getDeclaration(registration.getVoyageId());
            if (!VoyageStatus.RETURNED.getCode().equals(voyage.getStatus())) {
                voyageService.arrivePort(registration.getVoyageId(), registration.getReturnPort());
            }
        }
        log.info("审核回港登记: registrationId={}, passed={}", registrationId, passed);
    }

    @Transactional
    public void completeRegistration(Long registrationId) {
        PortReturnRegistration registration = getRegistration(registrationId);
        registration.setStatus(PortReturnRegistration.STATUS_COMPLETED);
        registrationMapper.updateById(registration);

        VoyageDeclaration voyage = voyageService.getDeclaration(registration.getVoyageId());
        if (VoyageStatus.RETURNED.getCode().equals(voyage.getStatus())) {
            voyageService.completeVoyage(registration.getVoyageId());
        }
        log.info("完成回港登记: registrationId={}", registrationId);
    }

    public PortReturnRegistration getRegistration(Long id) {
        PortReturnRegistration registration = registrationMapper.selectById(id);
        if (registration == null) {
            throw new BusinessException("回港登记不存在");
        }
        return registration;
    }

    public PortReturnRegistration getByVoyageId(Long voyageId) {
        return registrationMapper.selectByVoyageId(voyageId);
    }

    public PageResult<PortReturnRegistration> pageRegistrations(PageQuery query, Long vesselId, Integer status, String keyword) {
        LambdaQueryWrapper<PortReturnRegistration> wrapper = new LambdaQueryWrapper<>();
        if (vesselId != null) {
            wrapper.eq(PortReturnRegistration::getVesselId, vesselId);
        }
        if (status != null) {
            wrapper.eq(PortReturnRegistration::getStatus, status);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(PortReturnRegistration::getRegistrationNo, keyword)
                    .or().like(PortReturnRegistration::getVoyageNo, keyword)
                    .or().like(PortReturnRegistration::getVesselName, keyword));
        }
        wrapper.orderByDesc(PortReturnRegistration::getReturnTime);
        Page<PortReturnRegistration> page = registrationMapper.selectPage(Page.of(query.getCurrent(), query.getSize()), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    public long countByStatus(Integer status) {
        return registrationMapper.countByStatus(status);
    }
}
