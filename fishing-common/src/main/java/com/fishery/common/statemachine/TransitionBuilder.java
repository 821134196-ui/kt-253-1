package com.fishery.common.statemachine;

import java.util.function.Consumer;
import java.util.function.Predicate;

public class TransitionBuilder<S, E> {

    private final StateMachine<S, E> stateMachine;
    private final S sourceState;
    private E event;
    private S targetState;
    private Predicate<StateContext<S, E>> condition;
    private Consumer<StateContext<S, E>> action;

    public TransitionBuilder(StateMachine<S, E> stateMachine, S sourceState) {
        this.stateMachine = stateMachine;
        this.sourceState = sourceState;
    }

    public TransitionBuilder<S, E> on(E event) {
        this.event = event;
        return this;
    }

    public TransitionBuilder<S, E> when(Predicate<StateContext<S, E>> condition) {
        this.condition = condition;
        return this;
    }

    public TransitionBuilder<S, E> then(Consumer<StateContext<S, E>> action) {
        this.action = action;
        return this;
    }

    public void to(S targetState) {
        this.targetState = targetState;
        Transition<S, E> transition = new Transition<>();
        transition.setSource(sourceState);
        transition.setTarget(targetState);
        transition.setEvent(event);
        transition.setCondition(condition);
        transition.setAction(action);
        stateMachine.addTransition(transition);
    }
}
