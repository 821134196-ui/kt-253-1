package com.fishery.api.controller.vessel;

import com.fishery.common.result.Result;
import com.fishery.common.util.PageQuery;
import com.fishery.common.util.PageResult;
import com.fishery.vessel.entity.Blacklist;
import com.fishery.vessel.service.BlacklistService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/blacklist")
@RequiredArgsConstructor
public class BlacklistController {

    private final BlacklistService blacklistService;

    @PostMapping
    public Result<Long> add(@RequestBody Blacklist blacklist) {
        return Result.success(blacklistService.addToBlacklist(blacklist));
    }

    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id,
                               @RequestParam String operator,
                               @RequestParam String reason) {
        blacklistService.removeFromBlacklist(id, operator, reason);
        return Result.success();
    }

    @GetMapping("/check")
    public Result<Boolean> checkBlacklisted(@RequestParam Integer type, @RequestParam Long targetId) {
        return Result.success(blacklistService.isBlacklisted(type, targetId));
    }

    @GetMapping("/active")
    public Result<Blacklist> getActive(@RequestParam Integer type, @RequestParam Long targetId) {
        return Result.success(blacklistService.getActiveBlacklist(type, targetId));
    }

    @GetMapping("/page")
    public Result<PageResult<Blacklist>> page(PageQuery query,
                                              @RequestParam(required = false) Integer type,
                                              @RequestParam(required = false) Integer status,
                                              @RequestParam(required = false) String keyword) {
        return Result.success(blacklistService.pageBlacklist(query, type, status, keyword));
    }
}
