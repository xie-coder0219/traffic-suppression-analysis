# traffic-suppression-analysis

项目编号：**R261176K**

项目名称：**基于大数据分析的流量压抑分析优化提升网络效能的研究**

## 项目简介

基于小区级网络与业务指标（RSRP、SINR、PRB 利用率、平均速率、丢包率、套餐饱和度、日均流量），实现流量压抑识别、成因分类、压抑指数评估与潜在释放流量预测。成果用于支撑“识别—预测—优化—评估”闭环及单元测试任务验证。

## 目录结构

```
traffic-suppression-analysis
├── pom.xml
├── README.md
├── .gitignore
└── src
    ├── main/java/com/cmcc/r261176k/traffic
    │   ├── DemoApp.java                         # 演示入口
    │   ├── model
    │   │   ├── AnalysisConfig.java              # 分析门限配置
    │   │   ├── AnalysisSummary.java             # 汇总结果
    │   │   ├── CellMetrics.java                 # 小区指标
    │   │   ├── SuppressionResult.java           # 识别结果
    │   │   └── SuppressionType.java             # 压抑类型枚举
    │   ├── service
    │   │   ├── PotentialTrafficPredictor.java   # 释放潜力预测
    │   │   ├── TrafficSuppressionDetector.java  # 流量压抑识别器
    │   │   └── TrafficSuppressionService.java   # 分析服务（排序/汇总）
    │   └── util
    │       └── MetricsUtil.java                 # 数值工具
    └── test/java/com/cmcc/r261176k/traffic
        ├── service
        │   ├── PotentialTrafficPredictorTest.java
        │   ├── TrafficSuppressionDetectorTest.java
        │   └── TrafficSuppressionServiceTest.java
        └── util
            └── MetricsUtilTest.java
```

## 核心逻辑

| 压抑类型 | 判定条件（默认门限） | 得分范围 |
|---|---|---|
| 覆盖型 COVERAGE | RSRP ≤ -110 dBm 和/或 SINR ≤ 0 dB | 30 ~ 80 |
| 容量型 CAPACITY | PRB 利用率 ≥ 0.75 且平均速率 < 2 Mbps | 40 ~ 80 |
| 质量型 QUALITY | 丢包率 ≥ 0.03，或低速率且未拥塞 | 30 ~ 60 |
| 资费/终端型 TARIFF_TERMINAL | 套餐饱和度 ≥ 0.90 | 30 ~ 50 |

- 压抑指数 = 各维度得分之和，上限 100；指数 ≥ 30 判定为存在流量压抑，取得分最高的维度作为主成因类型。
- 潜在释放流量 = 小区日均流量 ×（0.10 + 0.30 × 压抑指数 / 100）。
- 分析结果按潜在释放流量降序输出，并汇总压抑小区数、压抑占比、当前流量、可释放流量及类型分布。

## 构建与测试

要求：JDK 8 及以上、Maven 3.6 及以上。

```bash
# 运行全部单元测试
mvn test

# 打包
mvn package

# 运行演示入口
mvn -q compile exec:java -Dexec.mainClass=com.cmcc.r261176k.traffic.DemoApp
```

## 单元测试覆盖

- `MetricsUtilTest`：数值截断、四舍五入、均值计算及异常参数校验。
- `TrafficSuppressionDetectorTest`：四类压抑成因识别、健康小区判定、指数上限与主成因选择、自定义门限、空参数校验。
- `PotentialTrafficPredictorTest`：不同压抑指数下的释放潜力预测、未压抑返回 0、上限截断及异常参数校验。
- `TrafficSuppressionServiceTest`：批量分析排序、汇总统计、空输入处理、同潜力值按小区编号排序。
