package com.lsg.yongyou.common;

import cn.hutool.core.util.StrUtil;

/**
 * 销售订单单据来源标识（用于区分好业财拉取单与多端手工建单）
 */
public class DocumentOrigin {
    public static final String HYC_PULL = "HYC_PULL";
    public static final String MANUAL_WEB = "MANUAL_WEB";
    public static final String MANUAL_ANDROID = "MANUAL_ANDROID";

    public static boolean isManual(String origin) {
        return MANUAL_WEB.equals(origin) || MANUAL_ANDROID.equals(origin);
    }

    public static String fromSourceChannel(String sourceChannel) {
        if (!StrUtil.isEmptyIfStr(sourceChannel) && "ANDROID".equalsIgnoreCase(sourceChannel.trim())) {
            return MANUAL_ANDROID;
        }
        return MANUAL_WEB;
    }
}
