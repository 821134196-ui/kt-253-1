package com.fishery.voyage.rules;

import com.fishery.common.exception.ErrorCode;
import com.fishery.common.rule.Rule;
import com.fishery.common.rule.RuleContext;
import com.fishery.common.rule.RuleConfigurationManager;
import com.fishery.voyage.entity.VoyageDeclaration;
import com.fishery.vessel.entity.Blacklist;
import com.fishery.vessel.service.BlacklistService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BlacklistRule implements Rule {

    public static final String RULE_NAME = "BlacklistRule";
    public static final String SCENE = "VOYAGE_ADMISSION";

    private final BlacklistService blacklistService;
    private final RuleConfigurationManager configManager;

    @Override
    public String getName() {
        return RULE_NAME;
    }

    @Override
    public String getDescription() {
        return "黑名单校验 - 校验渔船和船员是否在黑名单中";
    }

    @Override
    public boolean isEnabled() {
        return configManager.isEnabled(RULE_NAME, true);
    }

    @Override
    public int getOrder() {
        return configManager.getOrder(RULE_NAME, 20);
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

        Blacklist vesselBlack = blacklistService.getActiveBlacklist(Blacklist.TYPE_VESSEL, vesselId);
        if (vesselBlack != null) {
            context.fail(getName(), "渔船已被列入黑名单，原因: " + vesselBlack.getReason(), ErrorCode.BLACKLIST_BLOCKED.getCode());
            return;
        }

        String crewIdsStr = declaration.getCrewIds();
        if (crewIdsStr != null && !crewIdsStr.isEmpty()) {
            String[] crewIdArr = crewIdsStr.split(",");
            for (String crewIdStr : crewIdArr) {
                Long crewId = Long.parseLong(crewIdStr.trim());
                Blacklist crewBlack = blacklistService.getActiveBlacklist(Blacklist.TYPE_CREW, crewId);
                if (crewBlack != null) {
                    context.fail(getName(), "船员(ID:" + crewId + ")已被列入黑名单，原因: " + crewBlack.getReason(),
                            ErrorCode.BLACKLIST_BLOCKED.getCode());
                    return;
                }
            }
        }
    }
}
