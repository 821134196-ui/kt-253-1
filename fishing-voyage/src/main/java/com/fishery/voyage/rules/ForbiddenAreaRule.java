package com.fishery.voyage.rules;

import com.fishery.common.exception.ErrorCode;
import com.fishery.common.rule.Rule;
import com.fishery.common.rule.RuleContext;
import com.fishery.common.rule.RuleConfigurationManager;
import com.fishery.voyage.entity.VoyageDeclaration;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class ForbiddenAreaRule implements Rule {

    public static final String RULE_NAME = "ForbiddenAreaRule";
    public static final String SCENE = "VOYAGE_ADMISSION";

    private static final Set<String> DEFAULT_FORBIDDEN_AREAS = Set.of(
            "禁渔区-A1", "禁渔区-A2", "禁渔区-B1", "军事禁区", "境外水域"
    );

    private final RuleConfigurationManager configManager;

    @Override
    public String getName() {
        return RULE_NAME;
    }

    @Override
    public String getDescription() {
        return "禁渔区校验 - 校验目的海域是否为禁渔区或敏感水域";
    }

    @Override
    public boolean isEnabled() {
        return configManager.isEnabled(RULE_NAME, true);
    }

    @Override
    public int getOrder() {
        return configManager.getOrder(RULE_NAME, 40);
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
        String targetArea = declaration.getTargetSeaArea();
        String targetAreaCode = declaration.getTargetSeaAreaCode();

        @SuppressWarnings("unchecked")
        Set<String> forbiddenAreas = configManager.getParam(RULE_NAME, "forbiddenAreas", DEFAULT_FORBIDDEN_AREAS);

        if (targetArea != null) {
            for (String forbidden : forbiddenAreas) {
                if (targetArea.contains(forbidden)) {
                    context.fail(getName(), "目的海域[" + targetArea + "]属于禁渔区，禁止前往作业",
                            ErrorCode.FORBIDDEN_AREA.getCode());
                    return;
                }
            }
        }

        if (targetAreaCode != null) {
            for (String forbidden : forbiddenAreas) {
                if (targetAreaCode.contains(forbidden)) {
                    context.fail(getName(), "目的海域编码[" + targetAreaCode + "]属于禁渔区，禁止前往作业",
                            ErrorCode.FORBIDDEN_AREA.getCode());
                    return;
                }
            }
        }
    }
}
