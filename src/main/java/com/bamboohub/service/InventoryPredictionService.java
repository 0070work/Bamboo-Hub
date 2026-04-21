package com.bamboohub.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bamboohub.entity.InventoryRecord;
import com.bamboohub.entity.Material;
import com.bamboohub.entity.MaterialApplication;
import com.bamboohub.entity.Project;
import com.bamboohub.service.LSTMPredictionService.LSTMPredictionResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class InventoryPredictionService {

    @Autowired
    private InventoryRecordService inventoryRecordService;

    @Autowired
    private MaterialService materialService;

    @Autowired
    private MaterialApplicationService materialApplicationService;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private LSTMPredictionService lstmPredictionService;

    /**
     * 使用LSTM深度学习预测材料未来库存
     * @param materialId 材料ID
     * @param days 预测天数
     * @return 预测结果
     */
    public Map<String, Object> predictInventory(Long materialId, int days) {
        Map<String, Object> result = new HashMap<>();

        try {
            Material material = materialService.getById(materialId);
            if (material == null) {
                result.put("code", 404);
                result.put("msg", "材料不存在");
                return result;
            }

            LSTMPredictionResult lstmResult = lstmPredictionService.predict(materialId);

            if (lstmResult.getErrorMessage() != null) {
                result.put("code", 500);
                result.put("msg", "预测失败: " + lstmResult.getErrorMessage());
                return result;
            }

            BigDecimal currentStockDecimal = inventoryRecordService.getCurrentStock(materialId);
            int currentStock = currentStockDecimal != null ? currentStockDecimal.intValue() : 0;

            List<Map<String, Object>> predictions = new ArrayList<>();
            for (Map.Entry<String, BigDecimal> entry : lstmResult.getPredictions().entrySet()) {
                Map<String, Object> prediction = new HashMap<>();
                prediction.put("date", entry.getKey());
                prediction.put("predictedStock", Math.max(0, entry.getValue().intValue()));
                prediction.put("day", Integer.parseInt(entry.getKey().substring(8)));
                predictions.add(prediction);
            }

            double minPrediction = lstmResult.getPredictions().values().stream()
                .mapToDouble(BigDecimal::doubleValue)
                .min()
                .orElse(0);

            boolean warning = currentStock < 10 || minPrediction <= 0;

            result.put("code", 200);
            result.put("msg", "success");
            result.put("materialName", material.getName());
            result.put("currentStock", currentStock);
            result.put("avgDailyConsumption", 0);
            result.put("trend", lstmResult.getTrend());
            result.put("rSquared", lstmResult.getConfidence());
            result.put("predictions", predictions);
            result.put("warning", warning);
            result.put("confidence", lstmResult.getConfidence());
            result.put("warningLevel", lstmResult.getWarningLevel());
            result.put("deepLearningUsed", lstmResult.isDeepLearningUsed());

        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "预测失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 获取所有材料的库存预警信息
     */
    public Map<String, Object> getAllInventoryWarnings() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 获取所有材料
            QueryWrapper<Material> materialQuery = new QueryWrapper<>();
            materialQuery.eq("is_deleted", 0);
            List<Material> materials = materialService.list(materialQuery);

            List<Map<String, Object>> warnings = new ArrayList<>();

            for (Material material : materials) {
                Map<String, Object> prediction = predictInventory(material.getId(), 7);
                if ((Boolean) prediction.getOrDefault("warning", false)) {
                    Map<String, Object> warningInfo = new HashMap<>();
                    warningInfo.put("materialId", material.getId());
                    warningInfo.put("materialName", material.getName());
                    warningInfo.put("type", material.getType());
                    warningInfo.put("brand", material.getBrand());
                    warningInfo.put("currentStock", prediction.get("currentStock"));
                    warningInfo.put("trend", prediction.get("trend"));
                    warningInfo.put("rSquared", prediction.get("rSquared"));
                    warningInfo.put("predictions", prediction.get("predictions"));
                    warnings.add(warningInfo);
                }
            }

            result.put("code", 200);
            result.put("msg", "success");
            result.put("warnings", warnings);
            result.put("warningCount", warnings.size());

        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取预警信息失败: " + e.getMessage());
        }

        return result;
    }

    // ==================== 四维度加权预警系统 ====================

    /**
     * 四维度加权预警计算
     * @param materialId 材料ID
     * @return 预警结果
     */
    public WarningResult calculateFourDimensionWarning(Long materialId) {
        // 获取当前库存
        BigDecimal currentStockDecimal = inventoryRecordService.getCurrentStock(materialId);
        double currentStock = currentStockDecimal != null ? currentStockDecimal.doubleValue() : 0;

        // 获取材料信息
        Material material = materialService.getById(materialId);

        // 四维度计算 (权重: 消耗40% + 申请25% + 项目20% + 安全15%)
        double consumptionScore = calculateConsumptionDimension(materialId, currentStock);
        double applicationScore = calculateApplicationDimension(materialId);
        double projectScore = calculateProjectDimension(materialId);
        double safetyScore = calculateSafetyDimension(material, currentStock);

        // 加权汇总 (分数0-100，越低越危险)
        double finalScore = consumptionScore * 0.40
                      + applicationScore * 0.25
                      + projectScore * 0.20
                      + safetyScore * 0.15;

        return new WarningResult(finalScore, getWarningLevel(finalScore),
            consumptionScore, applicationScore, projectScore, safetyScore);
    }

    /**
     * 维度1: 近期消耗速度 (权重40%)
     * 计算逻辑: 当前库存可支撑天数 / 7天 * 100
     */
    private double calculateConsumptionDimension(Long materialId, double currentStock) {
        // 获取近7天消耗总量
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        QueryWrapper<InventoryRecord> query = new QueryWrapper<>();
        query.eq("material_id", materialId);
        query.eq("type", "consume");
        query.ge("create_time", sevenDaysAgo);
        query.eq("is_deleted", 0);

        List<InventoryRecord> records = inventoryRecordService.list(query);
        double totalConsumption = records.stream()
            .mapToDouble(r -> r.getQuantity().doubleValue())
            .sum();

        // 计算日均消耗
        double dailyConsumption = totalConsumption / 7.0;
        if (dailyConsumption <= 0) {
            dailyConsumption = 0.1; // 避免除零，假设最小消耗
        }

        // 可支撑天数转分数 (支撑7天以上得满分)
        double daysCanSupport = currentStock / dailyConsumption;
        double score = Math.min(daysCanSupport / 7.0, 1.0) * 100;

        return Math.max(score, 0);
    }

    /**
     * 维度2: 申请热度 (权重25%)
     * 计算逻辑: 100 - (近7天申请次数 + 待审批数*2) * 10
     */
    private double calculateApplicationDimension(Long materialId) {
        // 近7天申请次数
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        QueryWrapper<MaterialApplication> recentQuery = new QueryWrapper<>();
        recentQuery.eq("material_id", materialId);
        recentQuery.ge("create_time", sevenDaysAgo);
        recentQuery.eq("is_deleted", 0);
        long recentCount = materialApplicationService.count(recentQuery);

        // 待审批申请数
        QueryWrapper<MaterialApplication> pendingQuery = new QueryWrapper<>();
        pendingQuery.eq("material_id", materialId);
        pendingQuery.eq("status", "pending");
        pendingQuery.eq("is_deleted", 0);
        long pendingCount = materialApplicationService.count(pendingQuery);

        // 热度分数 (热度越高，分数越低)
        double heatValue = recentCount + pendingCount * 2.0;
        double score = 100 - heatValue * 10;

        return Math.max(score, 0);
    }

    /**
     * 维度3: 项目活跃度 (权重20%)
     * 计算逻辑: (1 - 活跃项目占比) * 100
     */
    private double calculateProjectDimension(Long materialId) {
        // 获取使用该材料的所有项目ID
        QueryWrapper<MaterialApplication> query = new QueryWrapper<>();
        query.eq("material_id", materialId);
        query.eq("is_deleted", 0);
        query.isNotNull("project_id");

        List<MaterialApplication> applications = materialApplicationService.list(query);
        Set<Long> projectIds = new HashSet<>();
        for (MaterialApplication app : applications) {
            if (app.getProjectId() != null) {
                projectIds.add(app.getProjectId());
            }
        }

        if (projectIds.isEmpty()) {
            return 100; // 无项目使用，安全
        }

        // 统计活跃项目数 (进行中状态)
        int activeCount = 0;
        for (Long projectId : projectIds) {
            Project project = projectService.getById(projectId);
            if (project != null && "in_progress".equals(project.getStatus())) {
                activeCount++;
            }
        }

        // 活跃项目占比越高，风险越高
        double activeRatio = (double) activeCount / projectIds.size();
        double score = (1 - activeRatio) * 100;

        return Math.max(score, 0);
    }

    /**
     * 维度4: 库存安全边际 (权重15%)
     * 计算逻辑: 当前库存 / 安全库存 * 100
     */
    private double calculateSafetyDimension(Material material, double currentStock) {
        if (material == null) {
            return 50;
        }

        // 获取近30天日均消耗
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        QueryWrapper<InventoryRecord> query = new QueryWrapper<>();
        query.eq("material_id", material.getId());
        query.eq("type", "consume");
        query.ge("create_time", thirtyDaysAgo);
        query.eq("is_deleted", 0);

        List<InventoryRecord> records = inventoryRecordService.list(query);
        double totalConsumption = records.stream()
            .mapToDouble(r -> r.getQuantity().doubleValue())
            .sum();
        double dailyConsumption = totalConsumption / 30.0;

        if (dailyConsumption <= 0) {
            return 100; // 无消耗，视为安全
        }

        // 根据材料类型确定安全系数
        int safetyDays;
        String type = material.getType();
        if ("PLA".equals(type) || "ABS".equals(type)) {
            safetyDays = 14; // 常用材料
        } else if ("PETG".equals(type) || "TPU".equals(type)) {
            safetyDays = 7;  // 一般材料
        } else {
            safetyDays = 3;  // 特殊材料
        }

        double safetyStock = dailyConsumption * safetyDays;
        double score = (currentStock / safetyStock) * 100;

        return Math.min(score, 100);
    }

    /**
     * 根据分数获取预警级别
     */
    private String getWarningLevel(double score) {
        if (score < 25) return "CRITICAL";  // 严重: 立即补货
        if (score < 45) return "HIGH";      // 警告: 3天内补货
        if (score < 65) return "MEDIUM";    // 关注: 1周内补货
        if (score < 80) return "LOW";       // 低级: 持续监控
        return "SAFE";                       // 安全: 库存充足
    }

    /**
     * 获取所有材料的四维度预警信息
     */
    public Map<String, Object> getAllFourDimensionWarnings() {
        Map<String, Object> result = new HashMap<>();

        try {
            QueryWrapper<Material> materialQuery = new QueryWrapper<>();
            materialQuery.eq("is_deleted", 0);
            List<Material> materials = materialService.list(materialQuery);

            List<Map<String, Object>> warnings = new ArrayList<>();

            for (Material material : materials) {
                WarningResult warning = calculateFourDimensionWarning(material.getId());

                // 只返回需要预警的 (分数<65)
                if (warning.getScore() < 65) {
                    Map<String, Object> warningInfo = new HashMap<>();
                    warningInfo.put("materialId", material.getId());
                    warningInfo.put("materialName", material.getName());
                    warningInfo.put("type", material.getType());
                    warningInfo.put("currentStock", inventoryRecordService.getCurrentStock(material.getId()));
                    warningInfo.put("score", Math.round(warning.getScore()));
                    warningInfo.put("level", warning.getLevel());
                    warningInfo.put("consumptionScore", Math.round(warning.getConsumptionScore()));
                    warningInfo.put("applicationScore", Math.round(warning.getApplicationScore()));
                    warningInfo.put("projectScore", Math.round(warning.getProjectScore()));
                    warningInfo.put("safetyScore", Math.round(warning.getSafetyScore()));
                    warnings.add(warningInfo);
                }
            }

            // 按分数排序 (低到高)
            warnings.sort((a, b) -> ((Integer) a.get("score")).compareTo((Integer) b.get("score")));

            result.put("code", 200);
            result.put("msg", "success");
            result.put("warnings", warnings);
            result.put("warningCount", warnings.size());

        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取预警信息失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 预警结果内部类
     */
    public static class WarningResult {
        private final double score;           // 综合分数
        private final String level;           // 预警级别
        private final double consumptionScore; // 消耗维度分数
        private final double applicationScore; // 申请维度分数
        private final double projectScore;     // 项目维度分数
        private final double safetyScore;      // 安全维度分数

        public WarningResult(double score, String level,
                           double consumptionScore, double applicationScore,
                           double projectScore, double safetyScore) {
            this.score = score;
            this.level = level;
            this.consumptionScore = consumptionScore;
            this.applicationScore = applicationScore;
            this.projectScore = projectScore;
            this.safetyScore = safetyScore;
        }

        public double getScore() { return score; }
        public String getLevel() { return level; }
        public double getConsumptionScore() { return consumptionScore; }
        public double getApplicationScore() { return applicationScore; }
        public double getProjectScore() { return projectScore; }
        public double getSafetyScore() { return safetyScore; }
    }
}
