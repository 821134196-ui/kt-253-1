package com.fishery.statistics.service;

import com.fishery.portreturn.service.CatchRecordService;
import com.fishery.sea.service.SosSignalService;
import com.fishery.sea.service.VesselPositionService;
import com.fishery.statistics.dto.*;
import com.fishery.vessel.service.CrewMemberService;
import com.fishery.vessel.service.FishingVesselService;
import com.fishery.voyage.enums.VoyageStatus;
import com.fishery.voyage.service.VoyageDeclarationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final FishingVesselService vesselService;
    private final CrewMemberService crewService;
    private final VoyageDeclarationService voyageService;
    private final VesselPositionService positionService;
    private final SosSignalService sosService;
    private final CatchRecordService catchRecordService;

    public OverallStatistics getOverallStatistics() {
        OverallStatistics stats = new OverallStatistics();
        stats.setStatisticsTime(LocalDateTime.now());

        stats.setTotalVessels((long) vesselService.listAll().size());

        stats.setDepartedCount(voyageService.countByStatus(VoyageStatus.APPROVED.getCode()));
        stats.setAtSeaCount(voyageService.countByStatus(VoyageStatus.AT_SEA.getCode()));
        stats.setReturningCount(voyageService.countByStatus(VoyageStatus.RETURNING.getCode()));
        stats.setReturnedCount(voyageService.countByStatus(VoyageStatus.RETURNED.getCode()));
        stats.setCompletedCount(voyageService.countByStatus(VoyageStatus.COMPLETED.getCode()));

        stats.setPendingBorderAlerts(positionService.countPendingAlerts());
        stats.setPendingSosSignals(sosService.countPending());

        LocalDate today = LocalDate.now();
        stats.setTodayCatchWeight(catchRecordService.sumWeightByTimeRange(
                today.atStartOfDay(), today.atTime(LocalTime.MAX)));

        LocalDate weekStart = today.minusDays(7);
        stats.setWeekCatchWeight(catchRecordService.sumWeightByTimeRange(
                weekStart.atStartOfDay(), today.atTime(LocalTime.MAX)));

        LocalDate monthStart = today.withDayOfMonth(1);
        stats.setMonthCatchWeight(catchRecordService.sumWeightByTimeRange(
                monthStart.atStartOfDay(), today.atTime(LocalTime.MAX)));

        List<VoyageStatusCount> breakdown = new ArrayList<>();
        for (VoyageStatus status : VoyageStatus.values()) {
            VoyageStatusCount count = new VoyageStatusCount();
            count.setStatus(status.getCode());
            count.setStatusName(status.getDescription());
            count.setCount(voyageService.countByStatus(status.getCode()));
            breakdown.add(count);
        }
        stats.setVoyageStatusBreakdown(breakdown);

        return stats;
    }

    public List<DailyVoyageCount> getDailyStatistics(int days) {
        List<DailyVoyageCount> result = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            LocalDateTime start = date.atStartOfDay();
            LocalDateTime end = date.atTime(LocalTime.MAX);

            DailyVoyageCount daily = new DailyVoyageCount();
            daily.setDate(date);
            daily.setDepartedCount(voyageService.countByStatusAndTimeRange(VoyageStatus.APPROVED.getCode(), start, end));
            daily.setAtSeaCount(voyageService.countByStatusAndTimeRange(VoyageStatus.AT_SEA.getCode(), start, end));
            daily.setReturnedCount(voyageService.countByStatusAndTimeRange(VoyageStatus.RETURNED.getCode(), start, end));
            daily.setCompletedCount(voyageService.countByStatusAndTimeRange(VoyageStatus.COMPLETED.getCode(), start, end));
            daily.setTotalCatchWeight(catchRecordService.sumWeightByTimeRange(start, end));
            result.add(daily);
        }
        return result;
    }

    public List<CatchStatistics> getCatchStatistics(StatisticsQuery query) {
        return List.of();
    }

    public Long countByStatus(Integer status) {
        return voyageService.countByStatus(status);
    }

    public BigDecimal sumCatchWeight(LocalDateTime start, LocalDateTime end) {
        return catchRecordService.sumWeightByTimeRange(start, end);
    }
}
