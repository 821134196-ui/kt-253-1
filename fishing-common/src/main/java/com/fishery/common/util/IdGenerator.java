package com.fishery.common.util;

import cn.hutool.core.util.IdUtil;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class IdGenerator {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    public static Long nextId() {
        return IdUtil.getSnowflakeNextId();
    }

    public static String nextStrId() {
        return IdUtil.getSnowflakeNextIdStr();
    }

    public static String generateBizNo(String prefix) {
        String dateStr = LocalDate.now().format(DATE_FORMATTER);
        String seq = String.format("%06d", (int) (Math.random() * 1000000));
        return prefix + dateStr + seq;
    }
}
