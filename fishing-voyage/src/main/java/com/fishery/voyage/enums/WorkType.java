package com.fishery.voyage.enums;

import lombok.Getter;

@Getter
public enum WorkType {

    TRAWL(1, "拖网作业"),
    SEINE(2, "围网作业"),
    GILL_NET(3, "流刺网作业"),
    LONGLINE(4, "钓业作业"),
    TRAP(5, "陷阱作业"),
    DIVING(6, "潜水捕捞"),
    AQUACULTURE(7, "养殖作业"),
    OTHER(99, "其他作业");

    private final Integer code;
    private final String description;

    WorkType(Integer code, String description) {
        this.code = code;
        this.description = description;
    }
}
