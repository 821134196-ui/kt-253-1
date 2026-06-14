package com.fishery.voyage.rules;

import com.fishery.common.exception.ErrorCode;
import com.fishery.common.rule.Rule;
import com.fishery.common.rule.RuleContext;
import com.fishery.common.rule.RuleConfigurationManager;
import com.fishery.voyage.entity.VoyageDeclaration;
import com.fishery.vessel.entity.CrewMember;
import com.fishery.vessel.service.CrewMemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class CrewQualificationRule implements Rule {

    public static final String RULE_NAME = "CrewQualificationRule";
    public static final String SCENE = "VOYAGE_ADMISSION";

    private final CrewMemberService crewMemberService;
    private final RuleConfigurationManager configManager;

    @Override
    public String getName() {
        return RULE_NAME;
    }

    @Override
    public String getDescription() {
        return "船员资质校验 - 校验随船船员的资质等级、岗位配置是否符合要求";
    }

    @Override
    public boolean isEnabled() {
        return configManager.isEnabled(RULE_NAME, true);
    }

    @Override
    public int getOrder() {
        return configManager.getOrder(RULE_NAME, 60);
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
        String crewIdsStr = declaration.getCrewIds();

        if (crewIdsStr == null || crewIdsStr.isEmpty()) {
            context.fail(getName(), "随船船员不能为空", ErrorCode.QUALIFICATION_NOT_MATCH.getCode());
            return;
        }

        List<Long> crewIds = Arrays.stream(crewIdsStr.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Long::parseLong)
                .collect(Collectors.toList());

        List<CrewMember> crews = crewMemberService.listByIds(crewIds);

        if (crews.size() != crewIds.size()) {
            context.fail(getName(), "部分船员不存在", ErrorCode.QUALIFICATION_NOT_MATCH.getCode());
            return;
        }

        boolean hasCaptain = crews.stream()
                .anyMatch(c -> "船长".equals(c.getPosition()) || "轮机长".equals(c.getPosition()));
        if (!hasCaptain) {
            context.fail(getName(), "随船必须配备船长或轮机长", ErrorCode.QUALIFICATION_NOT_MATCH.getCode());
            return;
        }

        if (declaration.getPlanCrewCount() != null && crews.size() != declaration.getPlanCrewCount()) {
            context.fail(getName(),
                    String.format("实际随船人数(%d)与申报人数(%d)不一致", crews.size(), declaration.getPlanCrewCount()),
                    ErrorCode.QUALIFICATION_NOT_MATCH.getCode());
        }
    }
}
