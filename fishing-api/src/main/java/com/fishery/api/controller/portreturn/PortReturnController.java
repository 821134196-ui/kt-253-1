package com.fishery.api.controller.portreturn;

import com.fishery.common.result.Result;
import com.fishery.common.util.PageQuery;
import com.fishery.common.util.PageResult;
import com.fishery.portreturn.entity.CatchRecord;
import com.fishery.portreturn.entity.IllegalFishType;
import com.fishery.portreturn.entity.PortReturnRegistration;
import com.fishery.portreturn.service.CatchRecordService;
import com.fishery.portreturn.service.IllegalFishTypeService;
import com.fishery.portreturn.service.PortReturnRegistrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/port-return")
@RequiredArgsConstructor
public class PortReturnController {

    private final PortReturnRegistrationService registrationService;
    private final CatchRecordService catchRecordService;
    private final IllegalFishTypeService illegalFishTypeService;

    @PostMapping("/registration")
    public Result<PortReturnRegistration> createOrUpdateRegistration(@RequestBody PortReturnRegistration registration) {
        return Result.success(registrationService.createOrUpdateRegistration(registration));
    }

    @PostMapping("/registration/{id}/submit")
    public Result<Void> submitRegistration(@PathVariable Long id) {
        registrationService.submitRegistration(id);
        return Result.success();
    }

    @PostMapping("/registration/{id}/verify")
    public Result<Void> verifyRegistration(@PathVariable Long id,
                                           @RequestParam String verifier,
                                           @RequestParam(required = false) String comment,
                                           @RequestParam boolean passed) {
        registrationService.verifyRegistration(id, verifier, comment, passed);
        return Result.success();
    }

    @PostMapping("/registration/{id}/complete")
    public Result<Void> completeRegistration(@PathVariable Long id) {
        registrationService.completeRegistration(id);
        return Result.success();
    }

    @GetMapping("/registration/{id}")
    public Result<PortReturnRegistration> getRegistration(@PathVariable Long id) {
        return Result.success(registrationService.getRegistration(id));
    }

    @GetMapping("/registration/voyage/{voyageId}")
    public Result<PortReturnRegistration> getByVoyage(@PathVariable Long voyageId) {
        return Result.success(registrationService.getByVoyageId(voyageId));
    }

    @GetMapping("/registration/page")
    public Result<PageResult<PortReturnRegistration>> pageRegistrations(PageQuery query,
                                                                        @RequestParam(required = false) Long vesselId,
                                                                        @RequestParam(required = false) Integer status,
                                                                        @RequestParam(required = false) String keyword) {
        return Result.success(registrationService.pageRegistrations(query, vesselId, status, keyword));
    }

    @PostMapping("/catch")
    public Result<CatchRecord> createOrUpdateCatch(@RequestBody CatchRecord record) {
        return Result.success(catchRecordService.createOrUpdateCatchRecord(record));
    }

    @PostMapping("/catch/batch")
    public Result<List<CatchRecord>> batchCreateOrUpdateCatch(@RequestBody List<CatchRecord> records) {
        return Result.success(catchRecordService.batchCreateOrUpdateCatchRecords(records));
    }

    @PostMapping("/catch/{id}/verify")
    public Result<Void> verifyCatch(@PathVariable Long id,
                                    @RequestParam boolean passed,
                                    @RequestParam(required = false) String comment) {
        catchRecordService.verifyCatchRecord(id, passed, comment);
        return Result.success();
    }

    @GetMapping("/catch/{id}")
    public Result<CatchRecord> getCatch(@PathVariable Long id) {
        return Result.success(catchRecordService.getCatchRecord(id));
    }

    @GetMapping("/catch/registration/{registrationId}")
    public Result<List<CatchRecord>> listByRegistration(@PathVariable Long registrationId) {
        return Result.success(catchRecordService.listByRegistrationId(registrationId));
    }

    @GetMapping("/catch/voyage/{voyageId}")
    public Result<List<CatchRecord>> listByVoyage(@PathVariable Long voyageId) {
        return Result.success(catchRecordService.listByVoyageId(voyageId));
    }

    @GetMapping("/catch/page")
    public Result<PageResult<CatchRecord>> pageCatches(PageQuery query,
                                                       @RequestParam(required = false) Long voyageId,
                                                       @RequestParam(required = false) Integer sourceLegality,
                                                       @RequestParam(required = false) Integer status,
                                                       @RequestParam(required = false) String keyword) {
        return Result.success(catchRecordService.pageCatchRecords(query, voyageId, sourceLegality, status, keyword));
    }

    @GetMapping("/catch/voyage/{voyageId}/total-weight")
    public Result<BigDecimal> sumCatchWeight(@PathVariable Long voyageId) {
        return Result.success(catchRecordService.sumWeightByVoyageId(voyageId));
    }

    @PostMapping("/illegal-fish")
    public Result<Long> createIllegalFish(@RequestBody IllegalFishType fishType) {
        return Result.success(illegalFishTypeService.create(fishType));
    }

    @PutMapping("/illegal-fish")
    public Result<Void> updateIllegalFish(@RequestBody IllegalFishType fishType) {
        illegalFishTypeService.update(fishType);
        return Result.success();
    }

    @GetMapping("/illegal-fish/{id}")
    public Result<IllegalFishType> getIllegalFish(@PathVariable Long id) {
        return Result.success(illegalFishTypeService.getById(id));
    }

    @GetMapping("/illegal-fish/active")
    public Result<List<IllegalFishType>> listActiveIllegalFish() {
        return Result.success(illegalFishTypeService.listAllActive());
    }

    @GetMapping("/illegal-fish/page")
    public Result<PageResult<IllegalFishType>> pageIllegalFish(PageQuery query,
                                                               @RequestParam(required = false) Integer status,
                                                               @RequestParam(required = false) Integer severity) {
        return Result.success(illegalFishTypeService.page(query, status, severity));
    }
}
