package com.fishery.common.rule;

import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RuleConfig {

    String scene();

    boolean enabled() default true;

    int order() default 100;
}
