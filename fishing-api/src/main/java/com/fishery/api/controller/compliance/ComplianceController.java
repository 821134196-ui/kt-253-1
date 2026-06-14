package com.fishery.api.controller.compliance;

import com.fishery.common.result.Result;
import com.fishery.common.util.PageQuery;
import com.fishery.common.util.PageResult;
import com.fishery.compliance.entity.CreditRecord;
import com.fishery.compliance.entity.PenaltyDecision;
import com.fishery.compliance.entity.RectificationRecord;
import com.fishery.compliance.entity.ViolationRecord;
import com.fishery.compliance.service.CreditRecordService;
import com.fishery.compliance.service.PenaltyDecisionService;
import com.fishery.compliance.service.RectificationRecordService;
import com.fishery.compliance.service.ViolationRecordService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/compliance")
@RequiredArgsConstructor
public class ComplianceController {

    private final ViolationRecordService violationService;
    private final PenaltyDecisionService penaltyService;
    private final RectificationRecordService rectificationService;
    private final CreditRecordService creditService;

    @PostMapping("/violations")
    public Result<Long> createViolation(@RequestBody ViolationRecord violation) {
        return Result.success(violationService.createViolation(violation));
    }

    @PostMapping("/violations/{id}/penalize")
    public Result<Void> penalize(@PathVariable Long id, @RequestParam String operator) {
        violationService.penalizeAndDeduct(id, operator);
        return Result.success();
    }

    @PostMapping("/violations/{id}/complete")
    public Result<Void> completeViolation(@PathVariable Long id, @RequestParam(required = false) String remark) {
        violationService.completeViolation(id, remark);
        return Result.success();
    }

    @PostMapping("/violations/{id}/appeal")
    public Result<Void> appealViolation(@PathVariable Long id, @RequestParam String reason) {
        violationService.appealViolation(id, reason);
        return Result.success();
    }

    @PostMapping("/violations/{id}/cancel")
    public Result<Void> cancelViolation(@PathVariable Long id,
                                        @RequestParam String reason,
                                        @RequestParam String operator) {
        violationService.cancelViolation(id, reason, operator);
        return Result.success();
    }

    @GetMapping("/violations/{id}")
    public Result<ViolationRecord> getViolation(@PathVariable Long id) {
        return Result.success(violationService.getViolation(id));
    }

    @GetMapping("/violations/page")
    public Result<PageResult<ViolationRecord>> pageViolations(PageQuery query,
                                                               @RequestParam(required = false) Integer targetType,
                                                               @RequestParam(required = false) Long targetId,
                                                               @RequestParam(required = false) Integer status,
                                                               @RequestParam(required = false) Integer severity,
                                                               @RequestParam(required = false) String keyword) {
        return Result.success(violationService.pageViolations(query, targetType, targetId, status, severity, keyword));
    }

    @GetMapping("/violations/vessel/{vesselId}/pending")
    public Result<List<ViolationRecord>> listPendingByVessel(@PathVariable Long vesselId) {
        return Result.success(violationService.listPendingByVesselId(vesselId));
    }

    @PostMapping("/penalties")
    public Result<Long> createPenalty(@RequestBody PenaltyDecision penalty) {
        return Result.success(penaltyService.createPenalty(penalty));
    }

    @PostMapping("/penalties/{id}/effective")
    public Result<Void> makeEffective(@PathVariable Long id) {
        penaltyService.makeEffective(id);
        return Result.success();
    }

    @PostMapping("/penalties/{id}/executed")
    public Result<Void> markExecuted(@PathVariable Long id) {
        penaltyService.markExecuted(id);
        return Result.success();
    }

    @PostMapping("/penalties/{id}/appeal")
    public Result<Void> appealPenalty(@PathVariable Long id, @RequestParam String reason) {
        penaltyService.appealPenalty(id, reason);
        return Result.success();
    }

    @PostMapping("/penalties/{id}/overrule")
    public Result<Void> overrulePenalty(@PathVariable Long id, @RequestParam String reason) {
        penaltyService.overrulePenalty(id, reason);
        return Result.success();
    }

    @GetMapping("/penalties/{id}")
    public Result<PenaltyDecision> getPenalty(@PathVariable Long id) {
        return Result.success(penaltyService.getPenalty(id));
    }

    @GetMapping("/penalties/violation/{violationId}")
    public Result<List<PenaltyDecision>> listPenaltiesByViolation(@PathVariable Long violationId) {
        return Result.success(penaltyService.listByViolationId(violationId));
    }

    @GetMapping("/penalties/page")
    public Result<PageResult<PenaltyDecision>> pagePenalties(PageQuery query,
                                                              @RequestParam(required = false) Integer targetType,
                                                              @RequestParam(required = false) Long targetId,
                                                              @RequestParam(required = false) Integer status) {
        return Result.success(penaltyService.pagePenalties(query, targetType, targetId, status));
    }

    @PostMapping("/rectifications/{id}/submit")
    public Result<Void> submitRectification(@PathVariable Long id,
                                            @RequestParam String content,
                                            @RequestParam(required = false) String evidence) {
        rectificationService.submitRectification(id, content, evidence);
        return Result.success();
    }

    @PostMapping("/rectifications/{id}/verify")
    public Result<Void> verifyRectification(@PathVariable Long id,
                                            @RequestParam String verifier,
                                            @RequestParam boolean passed,
                                            @RequestParam(required = false) String comment) {
        rectificationService.verifyRectification(id, verifier, passed, comment);
        return Result.success();
    }

    @GetMapping("/rectifications/{id}")
    public Result<RectificationRecord> getRectification(@PathVariable Long id) {
        return Result.success(rectificationService.getRectification(id));
    }

    @GetMapping("/rectifications/violation/{violationId}")
    public Result<List<RectificationRecord>> listRectificationsByViolation(@PathVariable Long violationId) {
        return Result.success(rectificationService.listByViolationId(violationId));
    }

    @GetMapping("/rectifications/page")
    public Result<PageResult<RectificationRecord>> pageRectifications(PageQuery query,
                                                                       @RequestParam(required = false) Integer targetType,
                                                                       @RequestParam(required = false) Long targetId,
                                                                       @RequestParam(required = false) Integer status) {
        return Result.success(rectificationService.pageRectifications(query, targetType, targetId, status));
    }

    @Data
    public static class CreditChangeRequest {
        private Integer targetType;
        private Long targetId;
        private String targetNo;
        private String targetName;
        private int scoreDelta;
        private String reason;
        private String operator;
    }

    @PostMapping("/credit/deduct")
    public Result<CreditRecord> deductCredit(@RequestBody CreditChangeRequest request) {
        return Result.success(creditService.deductCredit(
                request.getTargetType(), request.getTargetId(), request.getTargetNo(),
                request.getTargetName(), request.getScoreDelta(), null, null,
                request.getReason(), request.getOperator()
        ));
    }

    @PostMapping("/credit/reward")
    public Result<CreditRecord> rewardCredit(@RequestBody CreditChangeRequest request) {
        return Result.success(creditService.rewardCredit(
                request.getTargetType(), request.getTargetId(), request.getTargetNo(),
                request.getTargetName(), request.getScoreDelta(),
                request.getReason(), request.getOperator()
        ));
    }

    @GetMapping("/credit/records")
    public Result<List<CreditRecord>> listCreditRecords(@RequestParam Integer targetType,
                                                        @RequestParam Long targetId) {
        return Result.success(creditService.listByTarget(targetType, targetId));
    }
}
