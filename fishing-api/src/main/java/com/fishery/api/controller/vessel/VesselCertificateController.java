package com.fishery.api.controller.vessel;

import com.fishery.common.result.Result;
import com.fishery.vessel.entity.VesselCertificate;
import com.fishery.vessel.service.VesselCertificateService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/certificates")
@RequiredArgsConstructor
public class VesselCertificateController {

    private final VesselCertificateService certService;

    @PostMapping
    public Result<Long> create(@RequestBody VesselCertificate cert) {
        return Result.success(certService.createCertificate(cert));
    }

    @PutMapping
    public Result<Void> update(@RequestBody VesselCertificate cert) {
        certService.updateCertificate(cert);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<VesselCertificate> getById(@PathVariable Long id) {
        return Result.success(certService.getCertificate(id));
    }

    @GetMapping("/vessel/{vesselId}")
    public Result<List<VesselCertificate>> listByVessel(@PathVariable Long vesselId) {
        return Result.success(certService.listByVesselId(vesselId));
    }

    @GetMapping("/vessel/{vesselId}/type/{certType}")
    public Result<List<VesselCertificate>> listByVesselAndType(@PathVariable Long vesselId,
                                                                @PathVariable Integer certType) {
        return Result.success(certService.listByVesselIdAndType(vesselId, certType));
    }

    @GetMapping("/expiring")
    public Result<List<VesselCertificate>> listExpiring(@RequestParam(defaultValue = "30") int daysBefore) {
        return Result.success(certService.listExpiringCerts(daysBefore));
    }

    @GetMapping("/vessel/{vesselId}/valid")
    public Result<Boolean> checkVesselCertsValid(@PathVariable Long vesselId) {
        return Result.success(certService.hasValidVesselCertificates(vesselId));
    }

    @GetMapping("/crew/{crewId}/valid")
    public Result<Boolean> checkCrewCertsValid(@PathVariable Long crewId) {
        return Result.success(certService.hasValidCrewCertificates(crewId));
    }
}
