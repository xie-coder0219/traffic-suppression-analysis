package com.cmcc.r261176k.traffic.model;

/**
 * 流量压抑分析门限配置。
 */
public class AnalysisConfig {

    /** 弱覆盖 RSRP 门限（dBm），低于等于该值判定为覆盖不足 */
    private double weakRsrpDbm = -110.0;

    /** 弱覆盖 SINR 门限（dB），低于等于该值判定为干扰/质量不足 */
    private double weakSinrDb = 0.0;

    /** PRB 利用率门限（0~1），高于等于该值判定为容量紧张 */
    private double busyPrbThreshold = 0.75;

    /** 低速率门限（Mbps），低于该值判定为体验受限 */
    private double lowThroughputMbps = 2.0;

    /** 丢包率门限（0~1） */
    private double packetLossThreshold = 0.03;

    /** 套餐饱和度门限（0~1） */
    private double packageSaturationThreshold = 0.90;

    /** 判定为存在流量压抑的最低压抑指数（0~100） */
    private double suppressionScoreThreshold = 30.0;

    public static AnalysisConfig defaults() {
        return new AnalysisConfig();
    }

    public double getWeakRsrpDbm() {
        return weakRsrpDbm;
    }

    public void setWeakRsrpDbm(double weakRsrpDbm) {
        this.weakRsrpDbm = weakRsrpDbm;
    }

    public double getWeakSinrDb() {
        return weakSinrDb;
    }

    public void setWeakSinrDb(double weakSinrDb) {
        this.weakSinrDb = weakSinrDb;
    }

    public double getBusyPrbThreshold() {
        return busyPrbThreshold;
    }

    public void setBusyPrbThreshold(double busyPrbThreshold) {
        this.busyPrbThreshold = busyPrbThreshold;
    }

    public double getLowThroughputMbps() {
        return lowThroughputMbps;
    }

    public void setLowThroughputMbps(double lowThroughputMbps) {
        this.lowThroughputMbps = lowThroughputMbps;
    }

    public double getPacketLossThreshold() {
        return packetLossThreshold;
    }

    public void setPacketLossThreshold(double packetLossThreshold) {
        this.packetLossThreshold = packetLossThreshold;
    }

    public double getPackageSaturationThreshold() {
        return packageSaturationThreshold;
    }

    public void setPackageSaturationThreshold(double packageSaturationThreshold) {
        this.packageSaturationThreshold = packageSaturationThreshold;
    }

    public double getSuppressionScoreThreshold() {
        return suppressionScoreThreshold;
    }

    public void setSuppressionScoreThreshold(double suppressionScoreThreshold) {
        this.suppressionScoreThreshold = suppressionScoreThreshold;
    }
}
