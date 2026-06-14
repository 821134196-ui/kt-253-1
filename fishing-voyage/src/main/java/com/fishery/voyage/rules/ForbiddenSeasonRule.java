package com.fishery.voyage.rules;

import com.fishery.common.exception.ErrorCode;
import com.fishery.common.rule.Rule;
import com.fishery.common.rule.RuleContext;
import com.fishery.common.rule.RuleConfigurationManager;
import com.fishery.voyage.entity.VoyageDeclaration;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class ForbiddenSeasonRule implements Rule {

    public static final String RULE_NAME = "ForbiddenSeasonRule";
    public static final String SCENE = "VOYAGE_ADMISSION";

    private static final int DEFAULT_FORBIDDEN_START_MONTH = 5;
    private static final int DEFAULT_FORBIDDEN_START_DAY = 1;
    private static final int DEFAULT_FORBIDDEN_END_MONTH = 8;
    private static final int DEFAULT_FORBIDDEN_END_DAY = 16;

    private static final Set<Integer> EXEMPT_WORK_TYPES = Set.of(7);

    private final RuleConfigurationManager configManager;

    @Override
    public String getName() {
        return RULE_NAME;
    }

    @Override
    public String getDescription() {
        return "禁渔期校验 - 校验出海时间是否处于禁渔期内（可配置禁渔期起止日期）";
    }

    @Override
    public boolean isEnabled() {
        return configManager.isEnabled(RULE_NAME, true);
    }

    @Override
    public int getOrder() {
        return configManager.getOrder(RULE_NAME, 30);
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

        if (declaration.getWorkType() != null && EXEMPT_WORK_TYPES.contains(declaration.getWorkType())) {
            log.debug("作业类型 {} 属于豁免类型，跳过禁渔期校验", declaration.getWorkType());
            return;
        }

        int startMonth = configManager.getParam(RULE_NAME, "forbiddenStartMonth", DEFAULT_FORBIDDEN_START_MONTH);
        int startDay = configManager.getParam(RULE_NAME, "forbiddenStartDay", DEFAULT_FORBIDDEN_START_DAY);
        int endMonth = configManager.getParam(RULE_NAME, "forbiddenEndMonth", DEFAULT_FORBIDDEN_END_MONTH);
        int endDay = configManager.getParam(RULE_NAME, "forbiddenEndDay", DEFAULT_FORBIDDEN_END_DAY);

        LocalDateTime departTime = declaration.getPlanDepartTime() != null
                ? declaration.getPlanDepartTime()
                : LocalDateTime.now();
        LocalDate checkDate = departTime.toLocalDate();

        LocalDate forbiddenStart = LocalDate.of(checkDate.getYear(), startMonth, startDay);
        LocalDate forbiddenEnd = LocalDate.of(checkDate.getYear(), endMonth, endDay);

        if (!checkDate.isBefore(forbiddenStart) && !checkDate.isAfter(forbiddenEnd)) {
            context.fail(getName(),
                    String.format("当前处于禁渔期(%s-%s)，禁止出海作业", forbiddenStart, forbiddenEnd),
                    ErrorCode.FORBIDDEN_SEASON.getCode());
        }
    }
}
