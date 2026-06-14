package com.fishery.common.statemachine;

import com.fishery.common.exception.BusinessException;
import com.fishery.common.exception.ErrorCode;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

@Slf4j
public class StateMachine<S, E> {

    @Getter
    private final String name;
    private final Map<S, Map<E, Transition<S, E>>> transitions = new HashMap<>();
    private final Map<String, Consumer<StateContext<S, E>>> globalListeners = new HashMap<>();

    public StateMachine(String name) {
        this.name = name;
    }

    public TransitionBuilder<S, E> from(S sourceState) {
        return new TransitionBuilder<>(this, sourceState);
    }

    void addTransition(Transition<S, E> transition) {
        transitions
                .computeIfAbsent(transition.getSource(), k -> new HashMap<>())
                .put(transition.getEvent(), transition);
    }

    public void addGlobalListener(String listenerName, Consumer<StateContext<S, E>> listener) {
        globalListeners.put(listenerName, listener);
    }

    public S fireEvent(S currentState, E event, Object payload) {
        log.info("[状态机-{}] 触发事件: 当前状态={}, 事件={}", name, currentState, event);

        Map<E, Transition<S, E>> eventMap = transitions.get(currentState);
        if (eventMap == null) {
            throw new BusinessException(ErrorCode.VOYAGE_TRANSITION_INVALID.getCode(),
                    String.format("当前状态[%s]无任何可转移事件", currentState));
        }

        Transition<S, E> transition = eventMap.get(event);
        if (transition == null) {
            throw new BusinessException(ErrorCode.VOYAGE_TRANSITION_INVALID.getCode(),
                    String.format("状态[%s]下不允许触发事件[%s]", currentState, event));
        }

        StateContext<S, E> context = new StateContext<>(currentState, transition.getTarget(), event, payload);

        if (transition.getCondition() != null && !transition.getCondition().test(context)) {
            throw new BusinessException(ErrorCode.VOYAGE_TRANSITION_INVALID.getCode(),
                    "状态流转条件不满足");
        }

        if (transition.getAction() != null) {
            transition.getAction().accept(context);
        }

        globalListeners.values().forEach(listener -> listener.accept(context));

        log.info("[状态机-{}] 状态转移成功: {} --[{}]--> {}", name, currentState, event, transition.getTarget());
        return transition.getTarget();
    }

    public boolean canFire(S currentState, E event) {
        Map<E, Transition<S, E>> eventMap = transitions.get(currentState);
        return eventMap != null && eventMap.containsKey(event);
    }
}
