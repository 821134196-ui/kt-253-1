package com.fishery.voyage.rules;

import com.fishery.common.exception.ErrorCode;
import com.fishery.common.rule.Rule;
import com.fishery.common.rule.RuleContext;
import com.fishery.common.rule.RuleConfigurationManager;
import com.fishery.voyage.entity.VoyageDeclaration;
import com.fishery.vessel.entity.FishingVessel;
import com.fishery.vessel.service.FishingVesselService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CreditScoreRule implements Rule {

    public static final String RULE_NAME = "CreditScoreRule";
    public static final String SCENE = "VOYAGE_ADMISSION";
    private static final int DEFAULT_MIN_SCORE = 60;

    private final FishingVesselService vesselService;
    private final RuleConfigurationManager configManager;

    @Override
    public String getName() {
        return RULE_NAME;
    }

    @Override
    public String getDescription() {
        return "信用分校验 - 校验渔船信用分是否满足最低出海要求";
    }

    @Override
    public boolean isEnabled() {
        return configManager.isEnabled(RULE_NAME, true);
    }

    @Override
    public int getOrder() {
        return configManager.getOrder(RULE_NAME, 50);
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
        FishingVessel vessel = vesselService.getVessel(declaration.getVesselId());

        int minScore = configManager.getParam(RULE_NAME, "minCreditScore", DEFAULT_MIN_SCORE);
        Integer currentScore = vessel.getCreditScore();

        if (currentScore == null || currentScore < minScore) {
            context.fail(getName(),
                    String.format("渔船信用分不足，当前分数:%d，最低要求:%d", currentScore == null ? 0 : currentScore, minScore),
                    ErrorCode.CREDIT_INSUFFICIENT.getCode());
        }
    }
}
