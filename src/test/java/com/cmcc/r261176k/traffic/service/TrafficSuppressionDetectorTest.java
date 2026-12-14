package com.cmcc.r261176k.traffic.service;

import com.cmcc.r261176k.traffic.model.AnalysisConfig;
import com.cmcc.r261176k.traffic.model.CellMetrics;
import com.cmcc.r261176k.traffic.model.SuppressionResult;
import com.cmcc.r261176k.traffic.model.SuppressionType;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class TrafficSuppressionDetectorTest {

    private final TrafficSuppressionDetector detector = new TrafficSuppressionDetector();

    @Test
    public void shouldDetectCoverageSuppression() {
        CellMetrics cell = new CellMetrics("CELL-001", -120.0, 5.0, 0.30, 20.0, 0.001, 0.30, 100.0);
        SuppressionResult result = detector.detect(cell);

        assertTrue(result.isSuppressed());
        assertEquals(SuppressionType.COVERAGE, result.getType());
        assertEquals(50.0, result.getSuppressionScore(), 1e-9);
        assertEquals(1, result.getReasons().size());
        assertEquals("CELL-001", result.getCellId());
    }

    @Test
    public void shouldDetectCapacitySuppression() {
        CellMetrics cell = new CellMetrics("CELL-002", -90.0, 15.0, 0.90, 1.0, 0.01, 0.50, 200.0);
        SuppressionResult result = detector.detect(cell);

        assertTrue(result.isSuppressed());
        assertEquals(SuppressionType.CAPACITY, result.getType());
        assertEquals(62.0, result.getSuppressionScore(), 1e-9);
        assertEquals(1, result.getReasons().size());
    }

    @Test
    public void shouldDetectQualitySuppressionByPacketLoss() {
        CellMetrics cell = new CellMetrics("CELL-003", -95.0, 10.0, 0.40, 5.0, 0.10, 0.50, 100.0);
        SuppressionResult result = detector.detect(cell);

        assertTrue(result.isSuppressed());
        assertEquals(SuppressionType.QUALITY, result.getType());
        assertEquals(60.0, result.getSuppressionScore(), 1e-9);
    }

    @Test
    public void shouldDetectQualitySuppressionByLowSpeedWithoutCongestion() {
        CellMetrics cell = new CellMetrics("CELL-003B", -95.0, 10.0, 0.40, 1.0, 0.01, 0.50, 100.0);
        SuppressionResult result = detector.detect(cell);

        assertTrue(result.isSuppressed());
        assertEquals(SuppressionType.QUALITY, result.getType());
        assertEquals(30.0, result.getSuppressionScore(), 1e-9);
    }

    @Test
    public void shouldDetectTariffTerminalSuppression() {
        CellMetrics cell = new CellMetrics("CELL-004", -90.0, 15.0, 0.30, 25.0, 0.002, 0.95, 100.0);
        SuppressionResult result = detector.detect(cell);

        assertTrue(result.isSuppressed());
        assertEquals(SuppressionType.TARIFF_TERMINAL, result.getType());
        assertEquals(40.0, result.getSuppressionScore(), 1e-9);
    }

    @Test
    public void shouldReturnNoneForHealthyCell() {
        CellMetrics cell = new CellMetrics("CELL-005", -85.0, 18.0, 0.30, 30.0, 0.002, 0.40, 100.0);
        SuppressionResult result = detector.detect(cell);

        assertFalse(result.isSuppressed());
        assertEquals(SuppressionType.NONE, result.getType());
        assertEquals(0.0, result.getSuppressionScore(), 1e-9);
        assertTrue(result.getReasons().isEmpty());
    }

    @Test
    public void scoreShouldBeCappedAtHundredAndPickDominantType() {
        CellMetrics cell = new CellMetrics("CELL-006", -120.0, 5.0, 0.95, 0.5, 0.001, 0.30, 100.0);
        SuppressionResult result = detector.detect(cell);

        assertTrue(result.isSuppressed());
        assertEquals(SuppressionType.CAPACITY, result.getType());
        assertEquals(100.0, result.getSuppressionScore(), 1e-9);
    }

    @Test
    public void shouldRespectCustomThresholds() {
        AnalysisConfig config = new AnalysisConfig();
        config.setWeakRsrpDbm(-100.0);
        config.setSuppressionScoreThreshold(40.0);

        CellMetrics weakCell = new CellMetrics("CELL-007", -102.0, 10.0, 0.20, 30.0, 0.001, 0.30, 80.0);
        SuppressionResult result = detector.detect(weakCell, config);

        // RSRP 低于 -100 门限，严重度 (100-102 的差值 2 / 10) = 0.2，得分 30 + 20*0.2 = 34 < 40
        assertFalse(result.isSuppressed());
        assertEquals(SuppressionType.NONE, result.getType());
        assertEquals(34.0, result.getSuppressionScore(), 1e-9);
    }

    @Test(expected = IllegalArgumentException.class)
    public void shouldRejectNullMetrics() {
        detector.detect(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void shouldRejectNullConfig() {
        detector.detect(new CellMetrics("CELL-008", -90.0, 15.0, 0.30, 25.0, 0.002, 0.40, 100.0), null);
    }
}
