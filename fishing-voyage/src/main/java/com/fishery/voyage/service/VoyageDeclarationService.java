package com.fishery.voyage.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fishery.common.exception.BusinessException;
import com.fishery.common.rule.RuleContext;
import com.fishery.common.rule.RuleEngine;
import com.fishery.common.statemachine.StateMachine;
import com.fishery.common.statemachine.StateContext;
import com.fishery.common.statemachine.StateMachineRegistry;
import com.fishery.common.util.IdGenerator;
import com.fishery.common.util.PageQuery;
import com.fishery.common.util.PageResult;
import com.fishery.voyage.config.VoyageStateMachineConfig;
import com.fishery.voyage.entity.VoyageApprovalLog;
import com.fishery.voyage.entity.VoyageCrew;
import com.fishery.voyage.entity.VoyageDeclaration;
import com.fishery.voyage.enums.VoyageEvent;
import com.fishery.voyage.enums.VoyageStatus;
import com.fishery.voyage.mapper.VoyageApprovalLogMapper;
import com.fishery.voyage.mapper.VoyageCrewMapper;
import com.fishery.voyage.mapper.VoyageDeclarationMapper;
import com.fishery.vessel.entity.CrewMember;
import com.fishery.vessel.service.CrewMemberService;
import com.fishery.vessel.service.FishingVesselService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class VoyageDeclarationService {

    private final VoyageDeclarationMapper declarationMapper;
    private final VoyageCrewMapper voyageCrewMapper;
    private final VoyageApprovalLogMapper approvalLogMapper;
    private final StateMachineRegistry stateMachineRegistry;
    private final RuleEngine ruleEngine;
    private final FishingVesselService vesselService;
    private final CrewMemberService crewMemberService;

    @Transactional
    public Long createDraft(VoyageDeclaration declaration, List<Long> crewIds) {
        var vessel = vesselService.getVessel(declaration.getVesselId());
        declaration.setVesselNo(vessel.getVesselNo());
        declaration.setVesselName(vessel.getVesselName());
        declaration.setVoyageNo(IdGenerator.generateBizNo("VY"));
        declaration.setStatus(VoyageStatus.DRAFT.getCode());
        if (crewIds != null && !crewIds.isEmpty()) {
            declaration.setCrewIds(crewIds.stream().map(String::valueOf).collect(Collectors.joining(",")));
            declaration.setPlanCrewCount(crewIds.size());
        }
        declarationMapper.insert(declaration);

        if (crewIds != null) {
            saveVoyageCrews(declaration.getId(), declaration.getVoyageNo(), crewIds);
        }
        log.info("创建出海申报草稿: voyageNo={}, vesselId={}", declaration.getVoyageNo(), declaration.getVesselId());
        return declaration.getId();
    }

    @Transactional
    public void submitDeclaration(Long voyageId) {
        VoyageDeclaration declaration = getDeclaration(voyageId);
        validateDraftStatus(declaration);

        admissionCheck(declaration);

        transitionState(declaration, VoyageEvent.SUBMIT, "申报人", null);
        log.info("提交出海申报: voyageNo={}", declaration.getVoyageNo());
    }

    public RuleContext admissionCheck(VoyageDeclaration declaration) {
        RuleContext context = new RuleContext();
        context.setData(declaration);
        context.setAttribute("scene", "VOYAGE_ADMISSION");
        return ruleEngine.executeAndThrow(context);
    }

    @Transactional
    public void startReview(Long voyageId, String reviewer) {
        VoyageDeclaration declaration = getDeclaration(voyageId);
        transitionState(declaration, VoyageEvent.START_REVIEW, reviewer, null);
        log.info("开始审核: voyageNo={}, reviewer={}", declaration.getVoyageNo(), reviewer);
    }

    @Transactional
    public void approve(Long voyageId, String approver, String comment) {
        VoyageDeclaration declaration = getDeclaration(voyageId);
        declaration.setApprover(approver);
        declaration.setApproveTime(LocalDateTime.now());
        declaration.setApproveComment(comment);
        declarationMapper.updateById(declaration);
        transitionState(declaration, VoyageEvent.APPROVE, approver, comment);
        log.info("审核通过: voyageNo={}, approver={}", declaration.getVoyageNo(), approver);
    }

    @Transactional
    public void reject(Long voyageId, String reviewer, String comment) {
        VoyageDeclaration declaration = getDeclaration(voyageId);
        transitionState(declaration, VoyageEvent.REJECT, reviewer, comment);
        log.info("审核驳回: voyageNo={}, reviewer={}", declaration.getVoyageNo(), reviewer);
    }

    @Transactional
    public void resubmit(Long voyageId) {
        VoyageDeclaration declaration = getDeclaration(voyageId);
        admissionCheck(declaration);
        transitionState(declaration, VoyageEvent.RESUBMIT, "申报人", null);
        log.info("重新提交申报: voyageNo={}", declaration.getVoyageNo());
    }

    @Transactional
    public void confirmDeparture(Long voyageId) {
        VoyageDeclaration declaration = getDeclaration(voyageId);
        declaration.setActualDepartTime(LocalDateTime.now());
        declarationMapper.updateById(declaration);
        transitionState(declaration, VoyageEvent.DEPART, "系统", null);
        log.info("确认出海: voyageNo={}, departTime={}", declaration.getVoyageNo(), declaration.getActualDepartTime());
    }

    @Transactional
    public void startReturn(Long voyageId) {
        VoyageDeclaration declaration = getDeclaration(voyageId);
        transitionState(declaration, VoyageEvent.START_RETURN, "系统", null);
        log.info("开始返航: voyageNo={}", declaration.getVoyageNo());
    }

    @Transactional
    public void arrivePort(Long voyageId, String returnPort) {
        VoyageDeclaration declaration = getDeclaration(voyageId);
        declaration.setActualReturnTime(LocalDateTime.now());
        declaration.setReturnPort(returnPort);
        declarationMapper.updateById(declaration);
        transitionState(declaration, VoyageEvent.ARRIVE_PORT, "系统", null);
        log.info("到达港口: voyageNo={}, port={}", declaration.getVoyageNo(), returnPort);
    }

    @Transactional
    public void completeVoyage(Long voyageId) {
        VoyageDeclaration declaration = getDeclaration(voyageId);
        transitionState(declaration, VoyageEvent.COMPLETE, "系统", null);
        log.info("完成航次: voyageNo={}", declaration.getVoyageNo());
    }

    @Transactional
    public void cancelVoyage(Long voyageId, String operator, String reason) {
        VoyageDeclaration declaration = getDeclaration(voyageId);
        transitionState(declaration, VoyageEvent.CANCEL, operator, reason);
        log.info("取消航次: voyageNo={}, operator={}", declaration.getVoyageNo(), operator);
    }

    public VoyageDeclaration getDeclaration(Long id) {
        VoyageDeclaration declaration = declarationMapper.selectById(id);
        if (declaration == null) {
            throw new BusinessException("航次申报不存在");
        }
        return declaration;
    }

    public VoyageDeclaration getDeclarationByNo(String voyageNo) {
        VoyageDeclaration declaration = declarationMapper.selectByVoyageNo(voyageNo);
        if (declaration == null) {
            throw new BusinessException("航次申报不存在");
        }
        return declaration;
    }

    public List<VoyageDeclaration> getActiveVoyagesByVessel(Long vesselId) {
        return declarationMapper.selectActiveByVesselId(vesselId);
    }

    public PageResult<VoyageDeclaration> pageDeclarations(PageQuery query, Long vesselId, Integer status, String keyword) {
        LambdaQueryWrapper<VoyageDeclaration> wrapper = new LambdaQueryWrapper<>();
        if (vesselId != null) {
            wrapper.eq(VoyageDeclaration::getVesselId, vesselId);
        }
        if (status != null) {
            wrapper.eq(VoyageDeclaration::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(VoyageDeclaration::getVoyageNo, keyword)
                    .or().like(VoyageDeclaration::getVesselName, keyword)
                    .or().like(VoyageDeclaration::getVesselNo, keyword));
        }
        wrapper.orderByDesc(VoyageDeclaration::getCreateTime);
        Page<VoyageDeclaration> page = declarationMapper.selectPage(Page.of(query.getCurrent(), query.getSize()), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    public List<VoyageCrew> listVoyageCrews(Long voyageId) {
        return voyageCrewMapper.selectByVoyageId(voyageId);
    }

    public List<VoyageApprovalLog> listApprovalLogs(Long voyageId) {
        return approvalLogMapper.selectByVoyageId(voyageId);
    }

    public long countByStatus(Integer status) {
        return declarationMapper.countByStatus(status);
    }

    public long countByStatusAndTimeRange(Integer status, LocalDateTime startTime, LocalDateTime endTime) {
        return declarationMapper.countByStatusAndTimeRange(status, startTime, endTime);
    }

    private void validateDraftStatus(VoyageDeclaration declaration) {
        if (!VoyageStatus.DRAFT.getCode().equals(declaration.getStatus())) {
            throw new BusinessException("仅草稿状态可提交");
        }
    }

    private void saveVoyageCrews(Long voyageId, String voyageNo, List<Long> crewIds) {
        List<CrewMember> crews = crewMemberService.listByIds(crewIds);
        Map<Long, CrewMember> crewMap = crews.stream()
                .collect(Collectors.toMap(CrewMember::getId, c -> c));

        for (Long crewId : crewIds) {
            CrewMember crew = crewMap.get(crewId);
            if (crew == null) {
                throw new BusinessException("船员不存在: " + crewId);
            }
            VoyageCrew vc = new VoyageCrew();
            vc.setVoyageId(voyageId);
            vc.setVoyageNo(voyageNo);
            vc.setCrewId(crewId);
            vc.setCrewNo(crew.getCrewNo());
            vc.setCrewName(crew.getName());
            vc.setPosition(crew.getPosition());
            vc.setIdCard(crew.getIdCard());
            voyageCrewMapper.insert(vc);
        }
    }

    private void transitionState(VoyageDeclaration declaration, VoyageEvent event, String operator, String comment) {
        StateMachine<VoyageStatus, VoyageEvent> sm = stateMachineRegistry.getStateMachine(VoyageStateMachineConfig.VOYAGE_STATE_MACHINE);
        VoyageStatus currentStatus = VoyageStatus.fromCode(declaration.getStatus());
        VoyageStatus newStatus = sm.fireEvent(currentStatus, event, declaration);

        saveApprovalLog(declaration.getId(), declaration.getVoyageNo(),
                declaration.getStatus(), newStatus.getCode(), event.getCode(), operator, comment);

        declaration.setStatus(newStatus.getCode());
        declarationMapper.updateById(declaration);
    }

    private void saveApprovalLog(Long voyageId, String voyageNo,
                                 Integer fromStatus, Integer toStatus,
                                 String event, String operator, String comment) {
        VoyageApprovalLog log = new VoyageApprovalLog();
        log.setVoyageId(voyageId);
        log.setVoyageNo(voyageNo);
        log.setFromStatus(fromStatus);
        log.setToStatus(toStatus);
        log.setEvent(event);
        log.setOperator(operator);
        log.setOperateTime(LocalDateTime.now());
        log.setComment(comment);
        approvalLogMapper.insert(log);
    }
}
