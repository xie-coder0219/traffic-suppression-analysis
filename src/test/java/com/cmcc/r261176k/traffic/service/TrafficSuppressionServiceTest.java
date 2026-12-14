package com.cmcc.r261176k.traffic.service;

import com.cmcc.r261176k.traffic.model.AnalysisSummary;
import com.cmcc.r261176k.traffic.model.CellMetrics;
import com.cmcc.r261176k.traffic.model.SuppressionResult;
import com.cmcc.r261176k.traffic.model.SuppressionType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class TrafficSuppressionServiceTest {

    private final TrafficSuppressionService service = new TrafficSuppressionService();

    private List<CellMetrics> sampleCells() {
        return new ArrayList<CellMetrics>(Arrays.asList(
                new CellMetrics("CELL-001", -120.0, 5.0, 0.30, 20.0, 0.001, 0.30, 100.0),
                new CellMetrics("CELL-002", -90.0, 15.0, 0.90, 1.0, 0.01, 0.50, 200.0),
                new CellMetrics("CELL-003", -95.0, 10.0, 0.40, 5.0, 0.001, 0.50, 50.0),
                new CellMetrics("CELL-004", -90.0, 15.0, 0.30, 25.0, 0.002, 0.95, 100.0)
        ));
    }

    @Test
    public void shouldSortResultsByPotentialTrafficDescending() {
        List<SuppressionResult> results = service.analyze(sampleCells());

        assertEquals(4, results.size());
        assertEquals("CELL-002", results.get(0).getCellId());
        assertEquals(57.2, results.get(0).getEstimatedPotentialTrafficGb(), 1e-9);
        assertEquals("CELL-001", results.get(1).getCellId());
        assertEquals(25.0, results.get(1).getEstimatedPotentialTrafficGb(), 1e-9);
        assertEquals("CELL-004", results.get(2).getCellId());
        assertEquals(22.0, results.get(2).getEstimatedPotentialTrafficGb(), 1e-9);
        assertEquals("CELL-003", results.get(3).getCellId());
        assertFalse(results.get(3).isSuppressed());
        assertEquals(0.0, results.get(3).getEstimatedPotentialTrafficGb(), 1e-9);
    }

    @Test
    public void shouldSummarizeAnalysisResult() {
        AnalysisSummary summary = service.analyzeAndSummarize(sampleCells());

        assertEquals(4, summary.getTotalCells());
        assertEquals(3, summary.getSuppressedCells());
        assertEquals(0.75, summary.getSuppressedRatio(), 1e-9);
        assertEquals(450.0, summary.getTotalCurrentTrafficGb(), 1e-9);
        assertEquals(104.2, summary.getTotalPotentialTrafficGb(), 1e-9);
        assertEquals(Integer.valueOf(1), summary.getTypeCounts().get(SuppressionType.COVERAGE));
        assertEquals(Integer.valueOf(1), summary.getTypeCounts().get(SuppressionType.CAPACITY));
        assertEquals(Integer.valueOf(1), summary.getTypeCounts().get(SuppressionType.TARIFF_TERMINAL));
        assertEquals(3, summary.getTypeCounts().size());
    }

    @Test
    public void shouldHandleEmptyAndNullInput() {
        assertTrue(service.analyze(null).isEmpty());
        assertTrue(service.analyze(new ArrayList<CellMetrics>()).isEmpty());

        AnalysisSummary summary = service.analyzeAndSummarize(new ArrayList<CellMetrics>());
        assertEquals(0, summary.getTotalCells());
        assertEquals(0, summary.getSuppressedCells());
        assertEquals(0.0, summary.getSuppressedRatio(), 1e-9);
        assertEquals(0.0, summary.getTotalPotentialTrafficGb(), 1e-9);
        assertTrue(summary.getTypeCounts().isEmpty());
    }

    @Test
    public void shouldBreakTieByCellId() {
        List<CellMetrics> cells = new ArrayList<CellMetrics>(Arrays.asList(
                new CellMetrics("CELL-B", -120.0, 5.0, 0.30, 20.0, 0.001, 0.30, 100.0),
                new CellMetrics("CELL-A", -120.0, 5.0, 0.30, 20.0, 0.001, 0.30, 100.0)
        ));
        List<SuppressionResult> results = service.analyze(cells);

        assertEquals("CELL-A", results.get(0).getCellId());
        assertEquals("CELL-B", results.get(1).getCellId());
    }
}
