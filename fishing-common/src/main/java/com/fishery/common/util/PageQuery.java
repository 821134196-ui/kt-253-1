package com.fishery.common.util;

import lombok.Data;

import java.io.Serializable;

@Data
public class PageQuery implements Serializable {

    private long current = 1;
    private long size = 20;
    private String orderBy;
    private Boolean orderAsc = true;

    public long getCurrent() {
        return current <= 0 ? 1 : current;
    }

    public long getSize() {
        return size <= 0 ? 20 : Math.min(size, 500);
    }
}
