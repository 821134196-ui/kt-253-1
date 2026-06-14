package com.fishery.sea.service;

import com.fishery.sea.entity.SensitiveSeaArea;
import com.fishery.sea.entity.VesselPosition;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class BorderDetectionService {

    private final SensitiveSeaAreaService areaService;

    public Optional<SensitiveSeaArea> detectBorderCrossing(VesselPosition position) {
        List<SensitiveSeaArea> activeAreas = areaService.listAllActive();
        for (SensitiveSeaArea area : activeAreas) {
            if (isInsideArea(position, area)) {
                log.warn("检测到船舶越界: vesselId={}, vesselName={}, area={}, lon={}, lat={}",
                        position.getVesselId(), position.getVesselName(),
                        area.getAreaName(), position.getLongitude(), position.getLatitude());
                return Optional.of(area);
            }
        }
        return Optional.empty();
    }

    private boolean isInsideArea(VesselPosition position, SensitiveSeaArea area) {
        if (area.getRadius() != null && area.getCenterLongitude() != null && area.getCenterLatitude() != null) {
            return isInsideCircle(position.getLongitude(), position.getLatitude(),
                    area.getCenterLongitude(), area.getCenterLatitude(), area.getRadius());
        }
        if (area.getBoundaryPoints() != null && !area.getBoundaryPoints().isEmpty()) {
            return isInsidePolygon(position.getLongitude(), position.getLatitude(), area.getBoundaryPoints());
        }
        return false;
    }

    private boolean isInsideCircle(BigDecimal lon, BigDecimal lat,
                                   BigDecimal centerLon, BigDecimal centerLat, BigDecimal radius) {
        double distance = calculateDistance(lon.doubleValue(), lat.doubleValue(),
                centerLon.doubleValue(), centerLat.doubleValue());
        return distance <= radius.doubleValue();
    }

    private double calculateDistance(double lon1, double lat1, double lon2, double lat2) {
        double earthRadius = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return earthRadius * c;
    }

    private boolean isInsidePolygon(BigDecimal lon, BigDecimal lat, String boundaryPoints) {
        String[] points = boundaryPoints.split(";");
        int n = points.length;
        if (n < 3) return false;

        double[] polyLons = new double[n];
        double[] polyLats = new double[n];
        for (int i = 0; i < n; i++) {
            String[] coords = points[i].split(",");
            polyLons[i] = Double.parseDouble(coords[0]);
            polyLats[i] = Double.parseDouble(coords[1]);
        }

        return rayCasting(lon.doubleValue(), lat.doubleValue(), polyLons, polyLats, n);
    }

    private boolean rayCasting(double x, double y, double[] polyX, double[] polyY, int n) {
        boolean inside = false;
        for (int i = 0, j = n - 1; i < n; j = i++) {
            if (((polyY[i] > y) != (polyY[j] > y)) &&
                    (x < (polyX[j] - polyX[i]) * (y - polyY[i]) / (polyY[j] - polyY[i]) + polyX[i])) {
                inside = !inside;
            }
        }
        return inside;
    }
}
