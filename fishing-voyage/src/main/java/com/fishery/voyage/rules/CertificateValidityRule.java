package com.fishery.voyage.rules;

import com.fishery.common.exception.ErrorCode;
import com.fishery.common.rule.Rule;
import com.fishery.common.rule.RuleContext;
import com.fishery.common.rule.RuleConfigurationManager;
import com.fishery.voyage.entity.VoyageDeclaration;
import com.fishery.vessel.service.VesselCertificateService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CertificateValidityRule implements Rule {

    public static final String RULE_NAME = "CertificateValidityRule";
    public static final String SCENE = "VOYAGE_ADMISSION";

    private final VesselCertificateService certificateService;
    private final RuleConfigurationManager configManager;

    @Override
    public String getName() {
        return RULE_NAME;
    }

    @Override
    public String getDescription() {
        return "证书有效期校验 - 校验渔船和船员的捕捞许可、检验证书、保险等是否过期或无效";
    }

    @Override
    public boolean isEnabled() {
        return configManager.isEnabled(RULE_NAME, true);
    }

    @Override
    public int getOrder() {
        return configManager.getOrder(RULE_NAME, 10);
    }

    @Override
    public boolean supports(RuleContext context) {
        if (context == null || context.getData() == null) {
            return false;
        }
        if (!(context.getData() instanceof VoyageDeclaration)) {
            return false;
        }
        String scene = context.getAttribute("scene", String.class);
        return SCENE.equals(scene);
    }

    @Override
    public void evaluate(RuleContext context) {
        VoyageDeclaration declaration = context.getDataAs(VoyageDeclaration.class);
        Long vesselId = declaration.getVesselId();

        if (!certificateService.hasValidVesselCertificates(vesselId)) {
            var expiredCerts = certificateService.getExpiredVesselCerts(vesselId);
            String certNames = expiredCerts.stream()
                    .map(c -> c.getCertName())
                    .reduce((a, b) -> a + "、" + b)
                    .orElse("渔船证书");
            context.fail(getName(), "渔船证书已过期或无效: " + certNames, ErrorCode.CERTIFICATE_EXPIRED.getCode());
            return;
        }

        String crewIdsStr = declaration.getCrewIds();
        if (crewIdsStr != null && !crewIdsStr.isEmpty()) {
            String[] crewIdArr = crewIdsStr.split(",");
            for (String crewIdStr : crewIdArr) {
                Long crewId = Long.parseLong(crewIdStr.trim());
                if (!certificateService.hasValidCrewCertificates(crewId)) {
                    context.fail(getName(), "船员(ID:" + crewId + ")证书已过期或无效", ErrorCode.CERTIFICATE_EXPIRED.getCode());
                    return;
                }
            }
        }
    }
}
