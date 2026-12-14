package com.cmcc.r261176k.traffic.model;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * 批量分析汇总结果。
 */
public class AnalysisSummary {

    private final int totalCells;
    private final int suppressedCells;
    private final double totalCurrentTrafficGb;
    private final double totalPotentialTrafficGb;
    private final Map<SuppressionType, Integer> typeCounts;

    public AnalysisSummary(int totalCells,
                           int suppressedCells,
                           double totalCurrentTrafficGb,
                           double totalPotentialTrafficGb,
                           Map<SuppressionType, Integer> typeCounts) {
        this.totalCells = totalCells;
        this.suppressedCells = suppressedCells;
        this.totalCurrentTrafficGb = totalCurrentTrafficGb;
        this.totalPotentialTrafficGb = totalPotentialTrafficGb;
        this.typeCounts = typeCounts == null || typeCounts.isEmpty()
                ? Collections.<SuppressionType, Integer>emptyMap()
                : Collections.unmodifiableMap(new EnumMap<SuppressionType, Integer>(typeCounts));
    }

    public int getTotalCells() {
        return totalCells;
    }

    public int getSuppressedCells() {
        return suppressedCells;
    }

    public double getSuppressedRatio() {
        if (totalCells == 0) {
            return 0.0;
        }
        return (double) suppressedCells / totalCells;
    }

    public double getTotalCurrentTrafficGb() {
        return totalCurrentTrafficGb;
    }

    public double getTotalPotentialTrafficGb() {
        return totalPotentialTrafficGb;
    }

    public Map<SuppressionType, Integer> getTypeCounts() {
        return typeCounts;
    }
}
