package com.cmcc.r261176k.traffic;

import com.cmcc.r261176k.traffic.model.AnalysisSummary;
import com.cmcc.r261176k.traffic.model.CellMetrics;
import com.cmcc.r261176k.traffic.model.SuppressionResult;
import com.cmcc.r261176k.traffic.model.SuppressionType;
import com.cmcc.r261176k.traffic.service.TrafficSuppressionService;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 演示入口：加载示例小区指标，输出流量压抑识别与释放潜力结果。
 */
public final class DemoApp {

    private DemoApp() {
    }

    public static void main(String[] args) {
        List<CellMetrics> cells = new ArrayList<CellMetrics>();
        cells.add(new CellMetrics("CELL-001", -118.0, -2.0, 0.45, 8.5, 0.01, 0.50, 180.0));
        cells.add(new CellMetrics("CELL-002", -92.0, 12.0, 0.92, 1.2, 0.02, 0.60, 260.0));
        cells.add(new CellMetrics("CELL-003", -95.0, 10.0, 0.40, 1.0, 0.06, 0.55, 150.0));
        cells.add(new CellMetrics("CELL-004", -90.0, 15.0, 0.35, 25.0, 0.005, 0.97, 120.0));
        cells.add(new CellMetrics("CELL-005", -85.0, 18.0, 0.30, 30.0, 0.002, 0.40, 200.0));

        TrafficSuppressionService service = new TrafficSuppressionService();
        List<SuppressionResult> results = service.analyze(cells);
        AnalysisSummary summary = service.analyzeAndSummarize(cells);

        System.out.println("===== R261176K 流量压抑分析结果 =====");
        for (SuppressionResult r : results) {
            System.out.println(String.format(
                    "%s | 压抑=%s | 类型=%s | 指数=%.2f | 可释放流量=%.2fGB | 原因=%s",
                    r.getCellId(), r.isSuppressed(), r.getType().getLabel(),
                    r.getSuppressionScore(), r.getEstimatedPotentialTrafficGb(), r.getReasons()));
        }
        System.out.println("------------------------------------");
        System.out.println(String.format(
                "小区总数=%d，压抑小区数=%d（占比=%.1f%%），当前日均流量=%.2fGB，可释放流量=%.2fGB",
                summary.getTotalCells(), summary.getSuppressedCells(),
                summary.getSuppressedRatio() * 100.0,
                summary.getTotalCurrentTrafficGb(), summary.getTotalPotentialTrafficGb()));
        StringBuilder typeDesc = new StringBuilder();
        for (Map.Entry<SuppressionType, Integer> e : summary.getTypeCounts().entrySet()) {
            typeDesc.append(e.getKey().getLabel()).append("=").append(e.getValue()).append(" ");
        }
        System.out.println("压抑类型分布: " + typeDesc.toString().trim());
    }
}
