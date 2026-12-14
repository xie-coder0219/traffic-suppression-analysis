package com.cmcc.r261176k.traffic.service;

import com.cmcc.r261176k.traffic.model.SuppressionResult;
import com.cmcc.r261176k.traffic.model.SuppressionType;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.assertEquals;

public class PotentialTrafficPredictorTest {

    private final PotentialTrafficPredictor predictor = new PotentialTrafficPredictor();

    private SuppressionResult result(boolean suppressed, double score) {
        return new SuppressionResult("CELL-001", suppressed,
                suppressed ? SuppressionType.COVERAGE : SuppressionType.NONE,
                score, 0.0, Collections.<String>emptyList());
    }

    @Test
    public void shouldPredictPotentialTrafficByScore() {
        // 压抑指数 50：释放比例 = 0.10 + 0.30 * 0.5 = 0.25，100GB * 0.25 = 25GB
        assertEquals(25.0, predictor.predictGb(100.0, result(true, 50.0)), 1e-9);
    }

    @Test
    public void shouldPredictMaximumRatioWhenScoreIsHundred() {
        // 压抑指数 100：释放比例 = 0.40，200GB * 0.40 = 80GB
        assertEquals(80.0, predictor.predictGb(200.0, result(true, 100.0)), 1e-9);
    }

    @Test
    public void shouldReturnZeroWhenNotSuppressed() {
        assertEquals(0.0, predictor.predictGb(150.0, result(false, 80.0)), 1e-9);
    }

    @Test
    public void shouldClampScoreAboveHundred() {
        assertEquals(40.0, predictor.predictGb(100.0, result(true, 150.0)), 1e-9);
    }

    @Test
    public void shouldReturnZeroWhenTrafficIsZero() {
        assertEquals(0.0, predictor.predictGb(0.0, result(true, 60.0)), 1e-9);
    }

    @Test(expected = IllegalArgumentException.class)
    public void shouldRejectNegativeTraffic() {
        predictor.predictGb(-1.0, result(true, 50.0));
    }

    @Test(expected = IllegalArgumentException.class)
    public void shouldRejectNullResult() {
        predictor.predictGb(100.0, null);
    }
}
