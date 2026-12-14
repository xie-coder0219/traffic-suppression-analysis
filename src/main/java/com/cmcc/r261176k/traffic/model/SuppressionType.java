package com.cmcc.r261176k.traffic.model;

/**
 * 流量压抑成因类型。
 */
public enum SuppressionType {

    NONE("无压抑"),
    COVERAGE("覆盖型压抑"),
    CAPACITY("容量型压抑"),
    QUALITY("质量型压抑"),
    TARIFF_TERMINAL("资费/终端型压抑");

    private final String label;

    SuppressionType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
