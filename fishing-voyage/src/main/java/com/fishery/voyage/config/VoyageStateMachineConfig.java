package com.fishery.voyage.config;

import com.fishery.common.statemachine.StateMachine;
import com.fishery.common.statemachine.StateMachineRegistry;
import com.fishery.voyage.enums.VoyageEvent;
import com.fishery.voyage.enums.VoyageStatus;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class VoyageStateMachineConfig {

    public static final String VOYAGE_STATE_MACHINE = "VOYAGE_STATE_MACHINE";

    private final StateMachineRegistry registry;

    @PostConstruct
    public void init() {
        StateMachine<VoyageStatus, VoyageEvent> sm = new StateMachine<>(VOYAGE_STATE_MACHINE);

        sm.from(VoyageStatus.DRAFT)
                .on(VoyageEvent.SUBMIT)
                .to(VoyageStatus.SUBMITTED);

        sm.from(VoyageStatus.SUBMITTED)
                .on(VoyageEvent.START_REVIEW)
                .to(VoyageStatus.APPROVING);

        sm.from(VoyageStatus.SUBMITTED)
                .on(VoyageEvent.CANCEL)
                .to(VoyageStatus.CANCELLED);

        sm.from(VoyageStatus.APPROVING)
                .on(VoyageEvent.APPROVE)
                .to(VoyageStatus.APPROVED);

        sm.from(VoyageStatus.APPROVING)
                .on(VoyageEvent.REJECT)
                .to(VoyageStatus.REJECTED);

        sm.from(VoyageStatus.REJECTED)
                .on(VoyageEvent.RESUBMIT)
                .to(VoyageStatus.SUBMITTED);

        sm.from(VoyageStatus.REJECTED)
                .on(VoyageEvent.CANCEL)
                .to(VoyageStatus.CANCELLED);

        sm.from(VoyageStatus.APPROVED)
                .on(VoyageEvent.DEPART)
                .to(VoyageStatus.AT_SEA);

        sm.from(VoyageStatus.APPROVED)
                .on(VoyageEvent.CANCEL)
                .to(VoyageStatus.CANCELLED);

        sm.from(VoyageStatus.AT_SEA)
                .on(VoyageEvent.START_RETURN)
                .to(VoyageStatus.RETURNING);

        sm.from(VoyageStatus.RETURNING)
                .on(VoyageEvent.ARRIVE_PORT)
                .to(VoyageStatus.RETURNED);

        sm.from(VoyageStatus.RETURNED)
                .on(VoyageEvent.COMPLETE)
                .to(VoyageStatus.COMPLETED);

        registry.registerStateMachine(sm);
        log.info("出海航次状态机初始化完成");
    }
}
