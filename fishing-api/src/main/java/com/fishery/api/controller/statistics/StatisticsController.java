package com.fishery.api.controller.statistics;

import com.fishery.common.result.Result;
import com.fishery.statistics.dto.DailyVoyageCount;
import com.fishery.statistics.dto.OverallStatistics;
import com.fishery.statistics.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping("/overall")
    public Result<OverallStatistics> getOverall() {
        return Result.success(statisticsService.getOverallStatistics());
    }

    @GetMapping("/daily")
    public Result<List<DailyVoyageCount>> getDaily(@RequestParam(defaultValue = "7") int days) {
        return Result.success(statisticsService.getDailyStatistics(days));
    }

    @GetMapping("/voyage/count")
    public Result<Long> countByStatus(@RequestParam Integer status) {
        return Result.success(statisticsService.countByStatus(status));
    }

    @GetMapping("/catch/weight")
    public Result<BigDecimal> sumCatchWeight(@RequestParam LocalDateTime startTime,
                                             @RequestParam LocalDateTime endTime) {
        return Result.success(statisticsService.sumCatchWeight(startTime, endTime));
    }
}
