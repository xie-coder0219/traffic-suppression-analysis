package com.cmcc.r261176k.traffic.service;

import com.cmcc.r261176k.traffic.model.SuppressionResult;
import com.cmcc.r261176k.traffic.util.MetricsUtil;

/**
 * 压抑流量释放潜力预测：根据压抑指数估算可释放流量。
 */
public class PotentialTrafficPredictor {

    private static final double BASE_RELEASE_RATIO = 0.10;
    private static final double SCORE_BONUS_RATIO = 0.30;

    public double predictGb(double currentDailyTrafficGb, SuppressionResult result) {
        if (currentDailyTrafficGb < 0.0) {
            throw new IllegalArgumentException("currentDailyTrafficGb must be >= 0");
        }
        if (result == null) {
            throw new IllegalArgumentException("result must not be null");
        }
        if (!result.isSuppressed()) {
            return 0.0;
        }
        double score = MetricsUtil.clamp(result.getSuppressionScore(), 0.0, 100.0);
        double releaseRatio = BASE_RELEASE_RATIO + SCORE_BONUS_RATIO * (score / 100.0);
        return MetricsUtil.round(currentDailyTrafficGb * releaseRatio, 2);
    }
}
