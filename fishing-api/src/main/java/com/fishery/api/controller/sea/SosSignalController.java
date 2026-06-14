package com.fishery.api.controller.sea;

import com.fishery.common.result.Result;
import com.fishery.common.util.PageQuery;
import com.fishery.common.util.PageResult;
import com.fishery.sea.entity.SosSignal;
import com.fishery.sea.service.SosSignalService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/sos")
@RequiredArgsConstructor
public class SosSignalController {

    private final SosSignalService sosService;

    @PostMapping("/trigger")
    public Result<Long> triggerSos(@RequestBody SosSignal signal) {
        return Result.success(sosService.triggerSos(signal));
    }

    @PostMapping("/{id}/respond")
    public Result<Void> respond(@PathVariable Long id,
                                @RequestParam String responder,
                                @RequestParam String content) {
        sosService.respondToSos(id, responder, content);
        return Result.success();
    }

    @PostMapping("/{id}/rescue")
    public Result<Void> startRescue(@PathVariable Long id, @RequestParam String responder) {
        sosService.startRescue(id, responder);
        return Result.success();
    }

    @PostMapping("/{id}/resolve")
    public Result<Void> resolve(@PathVariable Long id,
                                @RequestParam(required = false) String remark,
                                @RequestParam(defaultValue = "false") boolean falseAlarm) {
        sosService.resolveSos(id, remark, falseAlarm);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<SosSignal> getById(@PathVariable Long id) {
        return Result.success(sosService.getSos(id));
    }

    @GetMapping("/page")
    public Result<PageResult<SosSignal>> page(PageQuery query,
                                              @RequestParam(required = false) Long vesselId,
                                              @RequestParam(required = false) Integer status,
                                              @RequestParam(required = false) Integer signalType) {
        return Result.success(sosService.pageSosSignals(query, vesselId, status, signalType));
    }

    @GetMapping("/voyage/{voyageId}")
    public Result<List<SosSignal>> listByVoyage(@PathVariable Long voyageId) {
        return Result.success(sosService.listByVoyageId(voyageId));
    }

    @GetMapping("/pending/count")
    public Result<Long> countPending() {
        return Result.success(sosService.countPending());
    }
}
