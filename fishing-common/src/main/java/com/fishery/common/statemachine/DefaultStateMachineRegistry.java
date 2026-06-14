package com.fishery.common.statemachine;

import com.fishery.common.exception.BusinessException;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@SuppressWarnings("unchecked")
public class DefaultStateMachineRegistry implements StateMachineRegistry {

    private final Map<String, StateMachine<?, ?>> registry = new ConcurrentHashMap<>();

    @Override
    public <S, E> StateMachine<S, E> getStateMachine(String name) {
        StateMachine<?, ?> sm = registry.get(name);
        if (sm == null) {
            throw new BusinessException("状态机不存在: " + name);
        }
        return (StateMachine<S, E>) sm;
    }

    @Override
    public <S, E> void registerStateMachine(StateMachine<S, E> stateMachine) {
        registry.put(stateMachine.getName(), stateMachine);
    }
}
