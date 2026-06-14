package com.fishery.common.statemachine;

public interface StateMachineRegistry {

    <S, E> StateMachine<S, E> getStateMachine(String name);

    <S, E> void registerStateMachine(StateMachine<S, E> stateMachine);
}
