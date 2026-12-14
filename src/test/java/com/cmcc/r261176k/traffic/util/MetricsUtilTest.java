package com.cmcc.r261176k.traffic.util;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class MetricsUtilTest {

    @Test
    public void clampShouldLimitValueWithinRange() {
        assertEquals(0.0, MetricsUtil.clamp(-5.0, 0.0, 1.0), 1e-9);
        assertEquals(1.0, MetricsUtil.clamp(8.0, 0.0, 1.0), 1e-9);
        assertEquals(0.4, MetricsUtil.clamp(0.4, 0.0, 1.0), 1e-9);
    }

    @Test
    public void clamp01ShouldLimitValueWithinZeroAndOne() {
        assertEquals(0.0, MetricsUtil.clamp01(-0.1), 1e-9);
        assertEquals(1.0, MetricsUtil.clamp01(1.1), 1e-9);
        assertEquals(0.75, MetricsUtil.clamp01(0.75), 1e-9);
    }

    @Test
    public void roundShouldKeepSpecifiedScale() {
        assertEquals(12.35, MetricsUtil.round(12.3456, 2), 1e-9);
        assertEquals(3.0, MetricsUtil.round(3.0, 0), 1e-9);
    }

    @Test(expected = IllegalArgumentException.class)
    public void roundShouldRejectNegativeScale() {
        MetricsUtil.round(1.0, -1);
    }

    @Test
    public void meanShouldHandleNormalAndEmptyArrays() {
        assertEquals(2.0, MetricsUtil.mean(new double[]{1.0, 2.0, 3.0}), 1e-9);
        assertEquals(0.0, MetricsUtil.mean(new double[]{}), 1e-9);
        assertEquals(0.0, MetricsUtil.mean(null), 1e-9);
    }
}
