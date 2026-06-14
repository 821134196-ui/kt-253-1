package com.fishery.api.controller.sea;

import com.fishery.common.result.Result;
import com.fishery.common.util.PageQuery;
import com.fishery.common.util.PageResult;
import com.fishery.sea.entity.BorderAlert;
import com.fishery.sea.entity.SensitiveSeaArea;
import com.fishery.sea.entity.VesselPosition;
import com.fishery.sea.service.SensitiveSeaAreaService;
import com.fishery.sea.service.VesselPositionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/sea")
@RequiredArgsConstructor
public class SeaMonitorController {

    private final VesselPositionService positionService;
    private final SensitiveSeaAreaService areaService;

    @PostMapping("/position/report")
    public Result<Long> reportPosition(@RequestBody VesselPosition position) {
        return Result.success(positionService.reportPosition(position));
    }

    @GetMapping("/position/vessel/{vesselId}/latest")
    public Result<VesselPosition> getLatestPosition(@PathVariable Long vesselId) {
        return Result.success(positionService.getLatestPosition(vesselId));
    }

    @GetMapping("/position/voyage/{voyageId}")
    public Result<List<VesselPosition>> listPositionHistory(@PathVariable Long voyageId) {
        return Result.success(positionService.listPositionHistory(voyageId));
    }

    @GetMapping("/position/vessel/{vesselId}/history")
    public Result<List<VesselPosition>> listPositionByTime(@PathVariable Long vesselId,
                                                            @RequestParam LocalDateTime startTime,
                                                            @RequestParam LocalDateTime endTime) {
        return Result.success(positionService.listPositionByTime(vesselId, startTime, endTime));
    }

    @GetMapping("/alerts/page")
    public Result<PageResult<BorderAlert>> pageAlerts(PageQuery query,
                                                      @RequestParam(required = false) Long vesselId,
                                                      @RequestParam(required = false) Integer alertType,
                                                      @RequestParam(required = false) Integer status) {
        return Result.success(positionService.pageBorderAlerts(query, vesselId, alertType, status));
    }

    @PostMapping("/alerts/{id}/acknowledge")
    public Result<Void> acknowledgeAlert(@PathVariable Long id, @RequestParam String handler) {
        positionService.acknowledgeAlert(id, handler);
        return Result.success();
    }

    @PostMapping("/alerts/{id}/handle")
    public Result<Void> handleAlert(@PathVariable Long id,
                                    @RequestParam String handler,
                                    @RequestParam(required = false) String remark,
                                    @RequestParam(defaultValue = "false") boolean falseAlarm) {
        positionService.handleAlert(id, handler, remark, falseAlarm);
        return Result.success();
    }

    @GetMapping("/alerts/pending/count")
    public Result<Long> countPendingAlerts() {
        return Result.success(positionService.countPendingAlerts());
    }

    @PostMapping("/areas")
    public Result<Long> createArea(@RequestBody SensitiveSeaArea area) {
        return Result.success(areaService.createArea(area));
    }

    @PutMapping("/areas")
    public Result<Void> updateArea(@RequestBody SensitiveSeaArea area) {
        areaService.updateArea(area);
        return Result.success();
    }

    @GetMapping("/areas/{id}")
    public Result<SensitiveSeaArea> getArea(@PathVariable Long id) {
        return Result.success(areaService.getArea(id));
    }

    @GetMapping("/areas/active")
    public Result<List<SensitiveSeaArea>> listActiveAreas() {
        return Result.success(areaService.listAllActive());
    }

    @GetMapping("/areas/page")
    public Result<PageResult<SensitiveSeaArea>> pageAreas(PageQuery query,
                                                           @RequestParam(required = false) Integer areaType,
                                                           @RequestParam(required = false) Integer status) {
        return Result.success(areaService.pageAreas(query, areaType, status));
    }
}
