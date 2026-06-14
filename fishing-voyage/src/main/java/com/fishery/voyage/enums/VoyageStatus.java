package com.fishery.voyage.enums;

import lombok.Getter;

@Getter
public enum VoyageStatus {

    DRAFT(1, "草稿"),
    SUBMITTED(2, "已提交待审核"),
    APPROVING(3, "审核中"),
    APPROVED(4, "审核通过待出海"),
    REJECTED(5, "审核驳回"),
    AT_SEA(6, "在海中"),
    RETURNING(7, "返航中"),
    RETURNED(8, "已回港"),
    COMPLETED(9, "已完成"),
    CANCELLED(10, "已取消");

    private final Integer code;
    private final String description;

    VoyageStatus(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public static VoyageStatus fromCode(Integer code) {
        for (VoyageStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("未知的航次状态: " + code);
    }
}
