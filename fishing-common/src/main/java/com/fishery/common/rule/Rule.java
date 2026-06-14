package com.fishery.common.rule;

public interface Rule {

    String getName();

    String getDescription();

    default boolean isEnabled() {
        return true;
    }

    default int getOrder() {
        return 100;
    }

    boolean supports(RuleContext context);

    void evaluate(RuleContext context);
}
