package com.cmcc.r261176k.traffic.util;

/**
 * 数值处理工具。
 */
public final class MetricsUtil {

    private MetricsUtil() {
    }

    /** 将数值限制在 [min, max] 区间内 */
    public static double clamp(double value, double min, double max) {
        if (value < min) {
            return min;
        }
        if (value > max) {
            return max;
        }
        return value;
    }

    /** 将数值限制在 [0, 1] 区间内 */
    public static double clamp01(double value) {
        return clamp(value, 0.0, 1.0);
    }

    /** 四舍五入保留指定小数位 */
    public static double round(double value, int scale) {
        if (scale < 0) {
            throw new IllegalArgumentException("scale must be >= 0");
        }
        double factor = Math.pow(10, scale);
        return Math.round(value * factor) / factor;
    }

    /** 计算平均值，空数组返回 0 */
    public static double mean(double[] values) {
        if (values == null || values.length == 0) {
            return 0.0;
        }
        double sum = 0.0;
        for (double v : values) {
            sum += v;
        }
        return sum / values.length;
    }
}
