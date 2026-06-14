package com.fishery.common.rule;

import com.fishery.common.exception.BusinessException;
import com.fishery.common.exception.ErrorCode;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class RuleConfigurationManager {

    private final Map<String, RuleSetting> settings = new ConcurrentHashMap<>();

    @Data
    public static class RuleSetting {
        private String ruleName;
        private boolean enabled;
        private int order;
        private Map<String, Object> params;
    }

    public void updateSetting(String ruleName, RuleSetting setting) {
        settings.put(ruleName, setting);
        log.info("规则配置已更新: ruleName={}, enabled={}, order={}", ruleName, setting.isEnabled(), setting.getOrder());
    }

    public RuleSetting getSetting(String ruleName) {
        return settings.get(ruleName);
    }

    public boolean isEnabled(String ruleName, boolean defaultValue) {
        RuleSetting setting = settings.get(ruleName);
        return setting == null ? defaultValue : setting.isEnabled();
    }

    public int getOrder(String ruleName, int defaultOrder) {
        RuleSetting setting = settings.get(ruleName);
        return setting == null ? defaultOrder : setting.getOrder();
    }

    @SuppressWarnings("unchecked")
    public <T> T getParam(String ruleName, String paramKey, T defaultValue) {
        RuleSetting setting = settings.get(ruleName);
        if (setting == null || setting.getParams() == null) {
            return defaultValue;
        }
        Object value = setting.getParams().get(paramKey);
        if (value == null) {
            return defaultValue;
        }
        return (T) value;
    }

    public void validateRuleExists(String ruleName, Collection<Rule> allRules) {
        boolean exists = allRules.stream().anyMatch(r -> r.getName().equals(ruleName));
        if (!exists) {
            throw new BusinessException(ErrorCode.RULE_NOT_FOUND);
        }
    }
}
