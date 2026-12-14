package com.cmcc.r261176k.traffic.service;

import com.cmcc.r261176k.traffic.model.AnalysisConfig;
import com.cmcc.r261176k.traffic.model.CellMetrics;
import com.cmcc.r261176k.traffic.model.SuppressionResult;
import com.cmcc.r261176k.traffic.model.SuppressionType;
import com.cmcc.r261176k.traffic.util.MetricsUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * 流量压抑识别器：基于覆盖、容量、质量、资费/终端四类指标
 * 计算压抑指数并判定压抑成因类型。
 */
public class TrafficSuppressionDetector {

    public SuppressionResult detect(CellMetrics metrics) {
        return detect(metrics, AnalysisConfig.defaults());
    }

    public SuppressionResult detect(CellMetrics metrics, AnalysisConfig config) {
        if (metrics == null) {
            throw new IllegalArgumentException("metrics must not be null");
        }
        if (config == null) {
            throw new IllegalArgumentException("config must not be null");
        }

        List<String> reasons = new ArrayList<String>();
        double coveragePts = evaluateCoverage(metrics, config, reasons);
        double capacityPts = evaluateCapacity(metrics, config, reasons);
        double qualityPts = evaluateQuality(metrics, config, reasons);
        double tariffPts = evaluateTariffTerminal(metrics, config, reasons);

        double totalPts = coveragePts + capacityPts + qualityPts + tariffPts;
        double score = MetricsUtil.round(MetricsUtil.clamp(totalPts, 0.0, 100.0), 2);
        boolean suppressed = score >= config.getSuppressionScoreThreshold();

        SuppressionType type;
        if (!suppressed) {
            type = SuppressionType.NONE;
        } else {
            type = dominantType(coveragePts, capacityPts, qualityPts, tariffPts);
        }

        return new SuppressionResult(metrics.getCellId(), suppressed, type, score, 0.0, reasons);
    }

    private double evaluateCoverage(CellMetrics m, AnalysisConfig c, List<String> reasons) {
        double pts = 0.0;
        if (m.getRsrp() <= c.getWeakRsrpDbm()) {
            double severity = MetricsUtil.clamp01((c.getWeakRsrpDbm() - m.getRsrp()) / 10.0);
            pts += 30.0 + 20.0 * severity;
            reasons.add("RSRP " + m.getRsrp() + "dBm 低于门限 " + c.getWeakRsrpDbm() + "dBm，存在弱覆盖");
        }
        if (m.getSinr() <= c.getWeakSinrDb()) {
            double severity = MetricsUtil.clamp01((c.getWeakSinrDb() - m.getSinr()) / 5.0);
            pts += 15.0 + 15.0 * severity;
            reasons.add("SINR " + m.getSinr() + "dB 低于门限 " + c.getWeakSinrDb() + "dB，存在干扰/覆盖质量问题");
        }
        return pts;
    }

    private double evaluateCapacity(CellMetrics m, AnalysisConfig c, List<String> reasons) {
        if (m.getPrbUtilization() >= c.getBusyPrbThreshold()
                && m.getAvgThroughputMbps() < c.getLowThroughputMbps()) {
            double utilRange = 1.0 - c.getBusyPrbThreshold();
            double utilSeverity = utilRange <= 0.0
                    ? 1.0
                    : MetricsUtil.clamp01((m.getPrbUtilization() - c.getBusyPrbThreshold()) / utilRange);
            double thrSeverity = MetricsUtil.clamp01(
                    (c.getLowThroughputMbps() - m.getAvgThroughputMbps()) / c.getLowThroughputMbps());
            reasons.add("PRB利用率 " + m.getPrbUtilization() + " 高于门限 " + c.getBusyPrbThreshold()
                    + " 且平均速率 " + m.getAvgThroughputMbps() + "Mbps 低于门限 "
                    + c.getLowThroughputMbps() + "Mbps，存在容量不足");
            return 40.0 + 20.0 * utilSeverity + 20.0 * thrSeverity;
        }
        return 0.0;
    }

    private double evaluateQuality(CellMetrics m, AnalysisConfig c, List<String> reasons) {
        if (m.getPacketLossRate() >= c.getPacketLossThreshold()) {
            double severity = MetricsUtil.clamp01((m.getPacketLossRate() - c.getPacketLossThreshold()) / 0.07);
            reasons.add("丢包率 " + m.getPacketLossRate() + " 高于门限 " + c.getPacketLossThreshold()
                    + "，存在质量型压抑");
            return 35.0 + 25.0 * severity;
        }
        boolean lowSpeedWithoutCongestion = m.getAvgThroughputMbps() < c.getLowThroughputMbps()
                && m.getPrbUtilization() < c.getBusyPrbThreshold()
                && m.getSinr() > c.getWeakSinrDb();
        if (lowSpeedWithoutCongestion) {
            reasons.add("平均速率 " + m.getAvgThroughputMbps() + "Mbps 低于门限 "
                    + c.getLowThroughputMbps() + "Mbps 且无线资源未拥塞，存在质量型压抑");
            return 30.0;
        }
        return 0.0;
    }

    private double evaluateTariffTerminal(CellMetrics m, AnalysisConfig c, List<String> reasons) {
        if (m.getPackageSaturation() >= c.getPackageSaturationThreshold()) {
            double range = 1.0 - c.getPackageSaturationThreshold();
            double severity = range <= 0.0
                    ? 1.0
                    : MetricsUtil.clamp01((m.getPackageSaturation() - c.getPackageSaturationThreshold()) / range);
            reasons.add("套餐饱和度 " + m.getPackageSaturation() + " 高于门限 "
                    + c.getPackageSaturationThreshold() + "，存在资费/终端型压抑");
            return 30.0 + 20.0 * severity;
        }
        return 0.0;
    }

    private SuppressionType dominantType(double coveragePts, double capacityPts,
                                         double qualityPts, double tariffPts) {
        double max = coveragePts;
        SuppressionType type = coveragePts > 0.0 ? SuppressionType.COVERAGE : SuppressionType.NONE;
        if (capacityPts > max) {
            max = capacityPts;
            type = SuppressionType.CAPACITY;
        }
        if (qualityPts > max) {
            max = qualityPts;
            type = SuppressionType.QUALITY;
        }
        if (tariffPts > max) {
            type = SuppressionType.TARIFF_TERMINAL;
        }
        return type;
    }
}
