package com.cmcc.r261176k.traffic.service;

import com.cmcc.r261176k.traffic.model.AnalysisConfig;
import com.cmcc.r261176k.traffic.model.AnalysisSummary;
import com.cmcc.r261176k.traffic.model.CellMetrics;
import com.cmcc.r261176k.traffic.model.SuppressionResult;
import com.cmcc.r261176k.traffic.model.SuppressionType;
import com.cmcc.r261176k.traffic.util.MetricsUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * 流量压抑分析服务：识别、预测并按释放潜力排序输出。
 */
public class TrafficSuppressionService {

    private final TrafficSuppressionDetector detector;
    private final PotentialTrafficPredictor predictor;

    public TrafficSuppressionService() {
        this(new TrafficSuppressionDetector(), new PotentialTrafficPredictor());
    }

    public TrafficSuppressionService(TrafficSuppressionDetector detector,
                                     PotentialTrafficPredictor predictor) {
        this.detector = detector;
        this.predictor = predictor;
    }

    public List<SuppressionResult> analyze(List<CellMetrics> cells) {
        return analyze(cells, AnalysisConfig.defaults());
    }

    public List<SuppressionResult> analyze(List<CellMetrics> cells, AnalysisConfig config) {
        List<SuppressionResult> results = new ArrayList<SuppressionResult>();
        if (cells == null) {
            return results;
        }
        for (CellMetrics cell : cells) {
            SuppressionResult base = detector.detect(cell, config);
            double potential = predictor.predictGb(cell.getDailyTrafficGb(), base);
            SuppressionResult full = new SuppressionResult(
                    base.getCellId(),
                    base.isSuppressed(),
                    base.getType(),
                    base.getSuppressionScore(),
                    potential,
                    base.getReasons());
            results.add(full);
        }
        Collections.sort(results, new Comparator<SuppressionResult>() {
            @Override
            public int compare(SuppressionResult a, SuppressionResult b) {
                int cmp = Double.compare(b.getEstimatedPotentialTrafficGb(),
                        a.getEstimatedPotentialTrafficGb());
                if (cmp != 0) {
                    return cmp;
                }
                return a.getCellId().compareTo(b.getCellId());
            }
        });
        return results;
    }

    public AnalysisSummary analyzeAndSummarize(List<CellMetrics> cells) {
        return analyzeAndSummarize(cells, AnalysisConfig.defaults());
    }

    public AnalysisSummary analyzeAndSummarize(List<CellMetrics> cells, AnalysisConfig config) {
        List<SuppressionResult> results = analyze(cells, config);
        int totalCells = results.size();
        int suppressedCells = 0;
        double totalCurrent = 0.0;
        double totalPotential = 0.0;
        Map<SuppressionType, Integer> typeCounts = new EnumMap<SuppressionType, Integer>(SuppressionType.class);

        for (CellMetrics cell : cells) {
            totalCurrent += cell.getDailyTrafficGb();
        }
        for (SuppressionResult r : results) {
            if (r.isSuppressed()) {
                suppressedCells++;
                totalPotential += r.getEstimatedPotentialTrafficGb();
                Integer count = typeCounts.get(r.getType());
                typeCounts.put(r.getType(), count == null ? 1 : count + 1);
            }
        }
        return new AnalysisSummary(
                totalCells,
                suppressedCells,
                MetricsUtil.round(totalCurrent, 2),
                MetricsUtil.round(totalPotential, 2),
                typeCounts);
    }
}
