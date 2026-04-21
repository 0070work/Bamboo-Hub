package com.bamboohub.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bamboohub.entity.*;
import com.bamboohub.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 仪表盘控制器
 * 提供数据统计、图表数据等仪表盘功能的REST API接口
 *
 * @author bamboohub
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private UserService userService;

    @Autowired
    private SupplierService supplierService;

    @Autowired
    private MaterialService materialService;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private MaterialApplicationService materialApplicationService;

    @Autowired
    private InventoryRecordService inventoryRecordService;

    @Autowired
    private InventoryPredictionService inventoryPredictionService;

    /**
     * 获取管理员仪表盘统计数据
     */
    @GetMapping("/admin-stats")
    public Map<String, Object> getAdminStats() {
        Map<String, Object> response = new HashMap<>();

        try {
            // 用户总数
            long totalUsers = userService.count();

            // 供应商数量
            long totalSuppliers = supplierService.count();

            // 材料种类数量
            long totalMaterials = materialService.count();

            // 项目总数
            long totalProjects = projectService.count();

            // 进行中项目数量
            QueryWrapper<Project> activeProjectQuery = new QueryWrapper<>();
            activeProjectQuery.eq("status", "进行中");
            activeProjectQuery.eq("is_deleted", 0);
            long activeProjects = projectService.count(activeProjectQuery);

            // 申请总数
            QueryWrapper<MaterialApplication> applicationQuery = new QueryWrapper<>();
            applicationQuery.eq("is_deleted", 0);
            long totalApplications = materialApplicationService.count(applicationQuery);

            // 待处理申请数量
            QueryWrapper<MaterialApplication> pendingApplicationQuery = new QueryWrapper<>();
            pendingApplicationQuery.eq("status", "pending");
            pendingApplicationQuery.eq("is_deleted", 0);
            long pendingApplications = materialApplicationService.count(pendingApplicationQuery);

            // 已过期的材料数量（从 inventory_record 表查询）
            QueryWrapper<InventoryRecord> expiredQuery = new QueryWrapper<>();
            expiredQuery.lt("expiry_date", java.time.LocalDate.now());
            expiredQuery.eq("is_deleted", 0);
            expiredQuery.in("type", "purchase", "return_in");
            long expiredMaterials = inventoryRecordService.count(expiredQuery);

            // 库存总量 - 使用新的库存计算方法
            BigDecimal totalInventory = inventoryRecordService.getCurrentStock(null) != null 
                ? inventoryRecordService.getCurrentStock(1L) : BigDecimal.ZERO; // 简化处理，实际应该遍历所有材料

            // 构造返回数据
            Map<String, Object> data = new HashMap<>();
            data.put("totalUsers", totalUsers);
            data.put("totalSuppliers", totalSuppliers);
            data.put("totalMaterials", totalMaterials);
            data.put("totalProjects", totalProjects);
            data.put("activeProjects", activeProjects);
            data.put("totalApplications", totalApplications);
            data.put("pendingApplications", pendingApplications);
            data.put("expiredMaterials", expiredMaterials);
            data.put("totalInventory", totalInventory);

            response.put("code", 200);
            response.put("msg", "success");
            response.put("data", data);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("msg", "获取统计数据失败: " + e.getMessage());
        }

        return response;
    }

    /**
     * 获取材料库存统计数据（LSTM深度学习预测）
     * 返回第一个有库存数据的材料的历史库存和预测
     */
    @GetMapping("/material-inventory-stats")
    public Map<String, Object> getMaterialInventoryStats() {
        Map<String, Object> response = new HashMap<>();

        try {
            // 获取所有材料
            List<Material> materials = materialService.list(
                new QueryWrapper<Material>().eq("is_deleted", 0)
            );

            // 找到第一个有库存数据的材料
            Material targetMaterial = null;
            java.time.format.DateTimeFormatter fullFormatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd");

            for (Material material : materials) {
                // 查询该材料的所有库存记录
                List<InventoryRecord> records = inventoryRecordService.list(
                    new QueryWrapper<InventoryRecord>()
                        .eq("material_id", material.getId())
                        .eq("is_deleted", 0)
                        .orderByAsc("create_time")
                );
                if (!records.isEmpty()) {
                    targetMaterial = material;
                    break;
                }
            }

            if (targetMaterial == null) {
                response.put("code", 200);
                response.put("msg", "success");
                response.put("data", new HashMap<>());
                return response;
            }

            // 获取该材料的所有库存记录
            List<InventoryRecord> allRecords = inventoryRecordService.list(
                new QueryWrapper<InventoryRecord>()
                    .eq("material_id", targetMaterial.getId())
                    .eq("is_deleted", 0)
                    .orderByAsc("create_time")
            );

            // 按日期计算每日库存变化
            Map<String, Integer> dailyChanges = new HashMap<>();
            for (InventoryRecord record : allRecords) {
                String dateStr = record.getCreateTime().format(fullFormatter);
                int quantity = record.getQuantity().intValue();
                int change = 0;
                if ("purchase".equals(record.getType()) || "return_in".equals(record.getType())) {
                    change = quantity;
                } else if ("consume".equals(record.getType()) || "scrap".equals(record.getType())) {
                    change = -quantity;
                }
                dailyChanges.put(dateStr, dailyChanges.getOrDefault(dateStr, 0) + change);
            }

            // 计算累计库存（从第一天开始累计）
            java.util.SortedMap<String, Integer> cumulativeData = new java.util.TreeMap<>(dailyChanges);
            int runningTotal = 0;
            for (Map.Entry<String, Integer> entry : cumulativeData.entrySet()) {
                runningTotal += entry.getValue();
                cumulativeData.put(entry.getKey(), Math.max(0, runningTotal));
            }

            // 使用LSTM预测（只取最近10天的历史数据用于图表显示）
            List<String> allDates = new ArrayList<>(cumulativeData.keySet());
            int startIndex = Math.max(0, allDates.size() - 10);
            Map<String, Integer> recentData = new java.util.TreeMap<>();
            for (int i = startIndex; i < allDates.size(); i++) {
                recentData.put(allDates.get(i), cumulativeData.get(allDates.get(i)));
            }

            // 调用LSTM预测获取该材料的预测数据
            Map<String, Object> predictionInfo = inventoryPredictionService.predictInventory(targetMaterial.getId(), 7);
            Map<String, Integer> predictions = new HashMap<>();

            if (predictionInfo != null && predictionInfo.containsKey("predictions")) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> predList = (List<Map<String, Object>>) predictionInfo.get("predictions");
                if (predList != null) {
                    for (Map<String, Object> pred : predList) {
                        String date = (String) pred.get("date");
                        Object stockObj = pred.get("predictedStock");
                        if (date != null && stockObj != null) {
                            predictions.put(date, ((Number) stockObj).intValue());
                        }
                    }
                }
            }

            // 判断趋势
            String trend = "平稳";
            if (predictionInfo != null && predictionInfo.containsKey("trend")) {
                trend = (String) predictionInfo.getOrDefault("trend", "平稳");
            }

            // 构建返回数据
            Map<String, Object> resultData = new HashMap<>();
            resultData.put("historical", recentData);
            resultData.put("prediction", predictions);
            resultData.put("trend", trend);
            resultData.put("confidence", predictionInfo != null ? predictionInfo.getOrDefault("confidence", 0.0) : 0.0);

            response.put("code", 200);
            response.put("msg", "success");
            response.put("data", resultData);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("msg", "获取库存统计数据失败: " + e.getMessage());
            e.printStackTrace();
        }

        return response;
    }

    /**
     * 线性回归预测
     */
    private Map<String, Object> calculateLinearRegressionPrediction(Map<String, Integer> historicalData) {
        Map<String, Object> result = new HashMap<>();
        
        if (historicalData.size() < 2) {
            result.put("predictions", new HashMap<String, Integer>());
            result.put("slope", 0.0);
            result.put("trend", "平稳");
            result.put("rSquared", 0.0);
            return result;
        }

        // 准备数据
        List<String> dates = new ArrayList<>(historicalData.keySet());
        List<Integer> values = new ArrayList<>();
        for (String date : dates) {
            values.add(historicalData.get(date));
        }

        int n = values.size();
        
        // 计算平均值
        double xMean = (n - 1) / 2.0;  // x取0,1,2...n-1，平均值为(n-1)/2
        double yMean = values.stream().mapToInt(Integer::intValue).average().orElse(0);

        // 计算斜率和截距
        double numerator = 0;
        double denominator = 0;
        for (int i = 0; i < n; i++) {
            numerator += (i - xMean) * (values.get(i) - yMean);
            denominator += Math.pow(i - xMean, 2);
        }

        double slope = denominator == 0 ? 0 : numerator / denominator;
        double intercept = yMean - slope * xMean;

        // 计算R²
        double ssTotal = 0;
        double ssResidual = 0;
        for (int i = 0; i < n; i++) {
            double predicted = slope * i + intercept;
            ssTotal += Math.pow(values.get(i) - yMean, 2);
            ssResidual += Math.pow(values.get(i) - predicted, 2);
        }
        double rSquared = ssTotal == 0 ? 0 : 1 - (ssResidual / ssTotal);

        // 预测未来3天（使用完整日期格式 yyyy-MM-dd）
        Map<String, Integer> predictions = new HashMap<>();
        java.time.LocalDate today = java.time.LocalDate.now();
        java.time.format.DateTimeFormatter fullFormatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        for (int i = 1; i <= 3; i++) {
            double predictedValue = slope * (n - 1 + i) + intercept;
            String futureDate = today.plusDays(i).format(fullFormatter);
            predictions.put(futureDate, Math.max(0, (int) Math.round(predictedValue)));
        }

        // 判断趋势
        String trend;
        if (slope > 0.5) {
            trend = "上升";
        } else if (slope < -0.5) {
            trend = "下降";
        } else {
            trend = "平稳";
        }

        result.put("predictions", predictions);
        result.put("slope", slope);
        result.put("trend", trend);
        result.put("rSquared", rSquared);

        return result;
    }

    /**
     * 获取库存预警信息 (线性回归版本)
     */
    @GetMapping("/inventory-warnings")
    public Map<String, Object> getInventoryWarnings() {
        return inventoryPredictionService.getAllInventoryWarnings();
    }

    /**
     * 预测特定材料的库存 (线性回归版本)
     */
    @GetMapping("/predict-inventory/{materialId}")
    public Map<String, Object> predictInventory(@PathVariable Long materialId) {
        return inventoryPredictionService.predictInventory(materialId, 7);
    }

    /**
     * 获取四维度加权库存预警信息
     */
    @GetMapping("/inventory-warnings-v2")
    public Map<String, Object> getFourDimensionWarnings() {
        return inventoryPredictionService.getAllFourDimensionWarnings();
    }

    /**
     * 获取特定材料的四维度预警详情
     */
    @GetMapping("/predict-inventory-v2/{materialId}")
    public Map<String, Object> predictInventoryV2(@PathVariable Long materialId) {
        Map<String, Object> result = new HashMap<>();
        try {
            InventoryPredictionService.WarningResult warning =
                inventoryPredictionService.calculateFourDimensionWarning(materialId);

            Material material = materialService.getById(materialId);

            result.put("code", 200);
            result.put("msg", "success");
            result.put("materialId", materialId);
            result.put("materialName", material != null ? material.getName() : "");
            result.put("score", Math.round(warning.getScore()));
            result.put("level", warning.getLevel());
            result.put("levelText", getLevelText(warning.getLevel()));
            // 构建维度信息 (Java 8 兼容)
            Map<String, Object> consumptionDim = new HashMap<>();
            consumptionDim.put("score", Math.round(warning.getConsumptionScore()));
            consumptionDim.put("weight", "40%");
            consumptionDim.put("name", "消耗速度");

            Map<String, Object> applicationDim = new HashMap<>();
            applicationDim.put("score", Math.round(warning.getApplicationScore()));
            applicationDim.put("weight", "25%");
            applicationDim.put("name", "申请热度");

            Map<String, Object> projectDim = new HashMap<>();
            projectDim.put("score", Math.round(warning.getProjectScore()));
            projectDim.put("weight", "20%");
            projectDim.put("name", "项目活跃度");

            Map<String, Object> safetyDim = new HashMap<>();
            safetyDim.put("score", Math.round(warning.getSafetyScore()));
            safetyDim.put("weight", "15%");
            safetyDim.put("name", "安全边际");

            Map<String, Object> dimensions = new HashMap<>();
            dimensions.put("consumption", consumptionDim);
            dimensions.put("application", applicationDim);
            dimensions.put("project", projectDim);
            dimensions.put("safety", safetyDim);

            result.put("dimensions", dimensions);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "预测失败: " + e.getMessage());
        }
        return result;
    }

    private String getLevelText(String level) {
        switch (level) {
            case "CRITICAL": return "严重预警";
            case "HIGH": return "高级预警";
            case "MEDIUM": return "中级预警";
            case "LOW": return "低级预警";
            default: return "安全";
        }
    }

    /**
     * 获取材料分类统计数据
     */
    @GetMapping("/material-category-stats")
    public Map<String, Object> getMaterialCategoryStats() {
        Map<String, Object> response = new HashMap<>();

        try {
            // 按材料类型分组统计库存数量
            List<Material> materials = materialService.list(
                new QueryWrapper<Material>().eq("is_deleted", 0)
            );

            // 按类型分组统计 - 通过库存记录查询每个材料的库存
            Map<String, Integer> categoryStats = new HashMap<>();
            for (Material material : materials) {
                String type = material.getType() != null ? material.getType() : "其他";
                // 查询该材料的当前库存
                BigDecimal stockQuantity = inventoryRecordService.getCurrentStock(material.getId());
                categoryStats.put(type, categoryStats.getOrDefault(type, 0) + stockQuantity.intValue());
            }

            // 转换为前端需要的格式
            List<Map<String, Object>> chartData = new java.util.ArrayList<>();
            int totalStock = categoryStats.values().stream().mapToInt(Integer::intValue).sum();

            // 定义颜色映射
            Map<String, String> colorMap = new java.util.HashMap<>();
            colorMap.put("PLA", "#059669");
            colorMap.put("ABS", "#F97316");
            colorMap.put("PETG", "#0D9488");
            colorMap.put("TPU", "#8B5CF6");
            colorMap.put("其他", "#64748B");

            for (Map.Entry<String, Integer> entry : categoryStats.entrySet()) {
                Map<String, Object> item = new HashMap<>();
                item.put("value", entry.getValue());
                item.put("name", entry.getKey());
                item.put("percent", totalStock > 0 ? String.format("%.1f", (entry.getValue() * 100.0 / totalStock)) : "0.0");

                Map<String, String> style = new HashMap<>();
                style.put("color", colorMap.getOrDefault(entry.getKey(), "#64748B"));
                item.put("itemStyle", style);

                chartData.add(item);
            }

            // 按数值降序排序
            chartData.sort((a, b) -> (Integer) b.get("value") - (Integer) a.get("value"));

            response.put("code", 200);
            response.put("msg", "success");
            response.put("data", chartData);

        } catch (Exception e) {
            response.put("code", 500);
            response.put("msg", "获取材料分类统计数据失败：" + e.getMessage());
        }

        return response;
    }
}
