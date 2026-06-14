package com.fishery.api.controller.vessel;

import com.fishery.common.result.Result;
import com.fishery.common.util.PageQuery;
import com.fishery.common.util.PageResult;
import com.fishery.vessel.entity.CrewMember;
import com.fishery.vessel.service.CrewMemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/crews")
@RequiredArgsConstructor
public class CrewMemberController {

    private final CrewMemberService crewService;

    @PostMapping
    public Result<Long> create(@RequestBody CrewMember crew) {
        return Result.success(crewService.createCrew(crew));
    }

    @PutMapping
    public Result<Void> update(@RequestBody CrewMember crew) {
        crewService.updateCrew(crew);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<CrewMember> getById(@PathVariable Long id) {
        return Result.success(crewService.getCrew(id));
    }

    @GetMapping("/page")
    public Result<PageResult<CrewMember>> page(PageQuery query,
                                                @RequestParam(required = false) String keyword,
                                                @RequestParam(required = false) String vesselNo,
                                                @RequestParam(required = false) Integer positionLevel) {
        return Result.success(crewService.pageCrews(query, keyword, vesselNo, positionLevel));
    }

    @GetMapping("/vessel/{vesselNo}")
    public Result<List<CrewMember>> listByVessel(@PathVariable String vesselNo) {
        return Result.success(crewService.listByVesselNo(vesselNo));
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        crewService.updateStatus(id, status);
        return Result.success();
    }
}
