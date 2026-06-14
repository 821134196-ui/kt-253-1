package com.fishery.common.statemachine;

import lombok.Data;

import java.util.function.Consumer;
import java.util.function.Predicate;

@Data
public class Transition<S, E> {

    private S source;
    private S target;
    private E event;
    private Predicate<StateContext<S, E>> condition;
    private Consumer<StateContext<S, E>> action;
}
