package com.fishery.api.controller.voyage;

import com.fishery.common.result.Result;
import com.fishery.common.util.PageQuery;
import com.fishery.common.util.PageResult;
import com.fishery.voyage.entity.VoyageApprovalLog;
import com.fishery.voyage.entity.VoyageCrew;
import com.fishery.voyage.entity.VoyageDeclaration;
import com.fishery.voyage.service.VoyageDeclarationService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/voyages")
@RequiredArgsConstructor
public class VoyageDeclarationController {

    private final VoyageDeclarationService voyageService;

    @Data
    public static class CreateDraftRequest {
        private VoyageDeclaration declaration;
        private List<Long> crewIds;
    }

    @PostMapping("/draft")
    public Result<Long> createDraft(@RequestBody CreateDraftRequest request) {
        return Result.success(voyageService.createDraft(request.getDeclaration(), request.getCrewIds()));
    }

    @PostMapping("/{id}/submit")
    public Result<Void> submit(@PathVariable Long id) {
        voyageService.submitDeclaration(id);
        return Result.success();
    }

    @PostMapping("/{id}/review-start")
    public Result<Void> startReview(@PathVariable Long id, @RequestParam String reviewer) {
        voyageService.startReview(id, reviewer);
        return Result.success();
    }

    @PostMapping("/{id}/approve")
    public Result<Void> approve(@PathVariable Long id,
                                @RequestParam String approver,
                                @RequestParam(required = false) String comment) {
        voyageService.approve(id, approver, comment);
        return Result.success();
    }

    @PostMapping("/{id}/reject")
    public Result<Void> reject(@PathVariable Long id,
                               @RequestParam String reviewer,
                               @RequestParam String comment) {
        voyageService.reject(id, reviewer, comment);
        return Result.success();
    }

    @PostMapping("/{id}/resubmit")
    public Result<Void> resubmit(@PathVariable Long id) {
        voyageService.resubmit(id);
        return Result.success();
    }

    @PostMapping("/{id}/depart")
    public Result<Void> depart(@PathVariable Long id) {
        voyageService.confirmDeparture(id);
        return Result.success();
    }

    @PostMapping("/{id}/return-start")
    public Result<Void> startReturn(@PathVariable Long id) {
        voyageService.startReturn(id);
        return Result.success();
    }

    @PostMapping("/{id}/arrive")
    public Result<Void> arrivePort(@PathVariable Long id, @RequestParam String returnPort) {
        voyageService.arrivePort(id, returnPort);
        return Result.success();
    }

    @PostMapping("/{id}/complete")
    public Result<Void> complete(@PathVariable Long id) {
        voyageService.completeVoyage(id);
        return Result.success();
    }

    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id,
                               @RequestParam String operator,
                               @RequestParam(required = false) String reason) {
        voyageService.cancelVoyage(id, operator, reason);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<VoyageDeclaration> getById(@PathVariable Long id) {
        return Result.success(voyageService.getDeclaration(id));
    }

    @GetMapping("/no/{voyageNo}")
    public Result<VoyageDeclaration> getByNo(@PathVariable String voyageNo) {
        return Result.success(voyageService.getDeclarationByNo(voyageNo));
    }

    @GetMapping("/vessel/{vesselId}/active")
    public Result<List<VoyageDeclaration>> listActiveByVessel(@PathVariable Long vesselId) {
        return Result.success(voyageService.getActiveVoyagesByVessel(vesselId));
    }

    @GetMapping("/page")
    public Result<PageResult<VoyageDeclaration>> page(PageQuery query,
                                                      @RequestParam(required = false) Long vesselId,
                                                      @RequestParam(required = false) Integer status,
                                                      @RequestParam(required = false) String keyword) {
        return Result.success(voyageService.pageDeclarations(query, vesselId, status, keyword));
    }

    @GetMapping("/{id}/crews")
    public Result<List<VoyageCrew>> listCrews(@PathVariable Long id) {
        return Result.success(voyageService.listVoyageCrews(id));
    }

    @GetMapping("/{id}/logs")
    public Result<List<VoyageApprovalLog>> listApprovalLogs(@PathVariable Long id) {
        return Result.success(voyageService.listApprovalLogs(id));
    }
}
