package com.cmcc.r261176k.traffic.model;

import java.util.Collections;
import java.util.List;

/**
 * 单个小区的流量压抑识别结果。
 */
public class SuppressionResult {

    private final String cellId;
    private final boolean suppressed;
    private final SuppressionType type;
    private final double suppressionScore;
    private final double estimatedPotentialTrafficGb;
    private final List<String> reasons;

    public SuppressionResult(String cellId,
                             boolean suppressed,
                             SuppressionType type,
                             double suppressionScore,
                             double estimatedPotentialTrafficGb,
                             List<String> reasons) {
        this.cellId = cellId;
        this.suppressed = suppressed;
        this.type = type;
        this.suppressionScore = suppressionScore;
        this.estimatedPotentialTrafficGb = estimatedPotentialTrafficGb;
        this.reasons = reasons == null
                ? Collections.<String>emptyList()
                : Collections.unmodifiableList(reasons);
    }

    public String getCellId() {
        return cellId;
    }

    public boolean isSuppressed() {
        return suppressed;
    }

    public SuppressionType getType() {
        return type;
    }

    public double getSuppressionScore() {
        return suppressionScore;
    }

    public double getEstimatedPotentialTrafficGb() {
        return estimatedPotentialTrafficGb;
    }

    public List<String> getReasons() {
        return reasons;
    }
}
