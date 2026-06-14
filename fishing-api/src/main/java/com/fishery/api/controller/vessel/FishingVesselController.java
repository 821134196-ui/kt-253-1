package com.fishery.api.controller.vessel;

import com.fishery.common.result.Result;
import com.fishery.common.util.PageQuery;
import com.fishery.common.util.PageResult;
import com.fishery.vessel.entity.FishingVessel;
import com.fishery.vessel.service.FishingVesselService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/vessels")
@RequiredArgsConstructor
public class FishingVesselController {

    private final FishingVesselService vesselService;

    @PostMapping
    public Result<Long> create(@RequestBody FishingVessel vessel) {
        return Result.success(vesselService.createVessel(vessel));
    }

    @PutMapping
    public Result<Void> update(@RequestBody FishingVessel vessel) {
        vesselService.updateVessel(vessel);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<FishingVessel> getById(@PathVariable Long id) {
        return Result.success(vesselService.getVessel(id));
    }

    @GetMapping("/no/{vesselNo}")
    public Result<FishingVessel> getByNo(@PathVariable String vesselNo) {
        return Result.success(vesselService.getVesselByNo(vesselNo));
    }

    @GetMapping("/page")
    public Result<PageResult<FishingVessel>> page(PageQuery query,
                                                  @RequestParam(required = false) String keyword,
                                                  @RequestParam(required = false) Integer status) {
        return Result.success(vesselService.pageVessels(query, keyword, status));
    }

    @PutMapping("/{id}/credit")
    public Result<Void> updateCredit(@PathVariable Long id, @RequestParam int delta) {
        vesselService.updateCreditScore(id, delta);
        return Result.success();
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        vesselService.updateStatus(id, status);
        return Result.success();
    }
}
