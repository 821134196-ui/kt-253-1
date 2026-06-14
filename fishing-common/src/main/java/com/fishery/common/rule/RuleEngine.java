package com.fishery.common.rule;

import com.fishery.common.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
public class RuleEngine {

    private final List<Rule> rules;

    @Autowired
    public RuleEngine(List<Rule> rules) {
        this.rules = rules.stream()
                .sorted(Comparator.comparingInt(Rule::getOrder))
                .collect(Collectors.toList());
        log.info("规则引擎初始化完成，已加载规则数: {}", this.rules.size());
        this.rules.forEach(r -> log.info("  - [{}] order={} enabled={}", r.getName(), r.getOrder(), r.isEnabled()));
    }

    public RuleContext execute(RuleContext context) {
        for (Rule rule : rules) {
            if (!rule.isEnabled()) {
                log.debug("规则[{}]已禁用，跳过", rule.getName());
                continue;
            }
            if (!rule.supports(context)) {
                log.debug("规则[{}]不支持当前上下文，跳过", rule.getName());
                continue;
            }
            try {
                log.debug("执行规则: {}", rule.getName());
                rule.evaluate(context);
                if (!context.isPassed()) {
                    log.warn("规则[{}]校验失败: {}", rule.getName(), context.getFailedMessage());
                    return context;
                }
            } catch (Exception e) {
                log.error("规则[{}]执行异常", rule.getName(), e);
                context.fail(rule.getName(), "规则执行异常: " + e.getMessage(), 6001);
                return context;
            }
        }
        return context;
    }

    public RuleContext executeAndThrow(RuleContext context) {
        RuleContext result = execute(context);
        if (!result.isPassed()) {
            throw new BusinessException(result.getFailedCode(), result.getFailedMessage());
        }
        return result;
    }
}
