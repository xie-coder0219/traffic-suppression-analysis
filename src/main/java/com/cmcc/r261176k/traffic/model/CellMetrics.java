package com.cmcc.r261176k.traffic.model;

/**
 * 小区级网络与业务指标（来源于 O 域 MR/性能数据与 B 域套餐数据）。
 */
public class CellMetrics {

    private final String cellId;
    /** 参考信号接收功率 RSRP，单位 dBm */
    private final double rsrp;
    /** 信噪比 SINR，单位 dB */
    private final double sinr;
    /** 下行 PRB 利用率，范围 0~1 */
    private final double prbUtilization;
    /** 平均下载速率，单位 Mbps */
    private final double avgThroughputMbps;
    /** 丢包率，范围 0~1 */
    private final double packetLossRate;
    /** 套餐饱和度，范围 0~1 */
    private final double packageSaturation;
    /** 小区日均流量，单位 GB */
    private final double dailyTrafficGb;

    public CellMetrics(String cellId,
                       double rsrp,
                       double sinr,
                       double prbUtilization,
                       double avgThroughputMbps,
                       double packetLossRate,
                       double packageSaturation,
                       double dailyTrafficGb) {
        this.cellId = cellId;
        this.rsrp = rsrp;
        this.sinr = sinr;
        this.prbUtilization = prbUtilization;
        this.avgThroughputMbps = avgThroughputMbps;
        this.packetLossRate = packetLossRate;
        this.packageSaturation = packageSaturation;
        this.dailyTrafficGb = dailyTrafficGb;
    }

    public String getCellId() {
        return cellId;
    }

    public double getRsrp() {
        return rsrp;
    }

    public double getSinr() {
        return sinr;
    }

    public double getPrbUtilization() {
        return prbUtilization;
    }

    public double getAvgThroughputMbps() {
        return avgThroughputMbps;
    }

    public double getPacketLossRate() {
        return packetLossRate;
    }

    public double getPackageSaturation() {
        return packageSaturation;
    }

    public double getDailyTrafficGb() {
        return dailyTrafficGb;
    }
}
