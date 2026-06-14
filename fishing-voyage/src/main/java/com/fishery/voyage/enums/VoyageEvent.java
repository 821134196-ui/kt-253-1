package com.fishery.voyage.enums;

import lombok.Getter;

@Getter
public enum VoyageEvent {

    SUBMIT("SUBMIT", "提交申报"),
    START_REVIEW("START_REVIEW", "开始审核"),
    APPROVE("APPROVE", "审核通过"),
    REJECT("REJECT", "审核驳回"),
    DEPART("DEPART", "确认出海"),
    START_RETURN("START_RETURN", "开始返航"),
    ARRIVE_PORT("ARRIVE_PORT", "到达港口"),
    COMPLETE("COMPLETE", "完成航次"),
    CANCEL("CANCEL", "取消航次"),
    RESUBMIT("RESUBMIT", "重新提交");

    private final String code;
    private final String description;

    VoyageEvent(String code, String description) {
        this.code = code;
        this.description = description;
    }
}
