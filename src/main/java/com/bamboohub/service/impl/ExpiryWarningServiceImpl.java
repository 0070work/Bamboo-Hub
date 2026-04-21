package com.bamboohub.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bamboohub.entity.InventoryRecord;
import com.bamboohub.entity.Material;
import com.bamboohub.entity.MaterialApplication;
import com.bamboohub.service.InventoryRecordService;
import com.bamboohub.service.MaterialService;
import com.bamboohub.service.MaterialApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

@Service
public class ExpiryWarningServiceImpl {

    @Autowired
    private MaterialService materialService;

    @Autowired
    private InventoryRecordService inventoryRecordService;

    @Autowired
    private MaterialApplicationService materialApplicationService;

    /**
     * 每天凌晨 1 点执行过期预警检查
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void checkExpiryWarnings() {
        System.out.println("开始检查材料过期预警：" + LocalDate.now());

        // 获取所有即将过期和已过期的记录，并计算四维度评分
        List<Map<String, Object>> expiryWarnings = getExpiryWarningsWithScore(30);

        long criticalCount = expiryWarnings.stream()
            .filter(w -> "CRITICAL".equals(w.get("level")))
            .count();
        long highCount = expiryWarnings.stream()
            .filter(w -> "HIGH".equals(w.get("level")))
            .count();

        System.out.println("过期预警检查完成：严重(" + criticalCount + ") 警告(" + highCount + ") 共" + expiryWarnings.size() + "条");
    }

    /**
     * 获取即将过期的入库记录
     * @param days 预警天数
     * @return 即将过期的入库记录列表
     */
    private List<InventoryRecord> getExpiringRecords(int days) {
        QueryWrapper<InventoryRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.gt("expiry_date", LocalDate.now());
        queryWrapper.le("expiry_date", LocalDate.now().plusDays(days));
        queryWrapper.eq("is_deleted", 0);
        queryWrapper.in("type", "purchase", "return_in");
        queryWrapper.gt("quantity", 0);
        queryWrapper.orderByAsc("expiry_date");

        return inventoryRecordService.list(queryWrapper);
    }

    /**
     * 获取已过期的入库记录
     */
    private List<InventoryRecord> getExpiredRecords() {
        QueryWrapper<InventoryRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.lt("expiry_date", LocalDate.now());
        queryWrapper.eq("is_deleted", 0);
        queryWrapper.in("type", "purchase", "return_in");
        queryWrapper.gt("quantity", 0);
        queryWrapper.orderByDesc("expiry_date");

        return inventoryRecordService.list(queryWrapper);
    }

    /**
     * 四维度加权过期预警评分
     * @param record 入库记录
     * @param material 材料信息
     * @return 预警结果
     */
    public ExpiryWarningResult calculateExpiryScore(InventoryRecord record, Material material) {
        // 计算距离过期天数
        long daysToExpiry = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), record.getExpiryDate());
        boolean isExpired = daysToExpiry < 0;

        // 四维度计算
        double timeScore = calculateTimeDimension(daysToExpiry, isExpired);
        double valueScore = calculateValueDimension(record, material);
        double consumptionScore = calculateConsumptionDimension(record, material);
        double importanceScore = calculateImportanceDimension(material);

        // 加权汇总 (分数0-100，越低越危险)
        double finalScore = timeScore * 0.40
                      + valueScore * 0.25
                      + consumptionScore * 0.20
                      + importanceScore * 0.15;

        return new ExpiryWarningResult(finalScore, getWarningLevel(finalScore, isExpired),
            timeScore, valueScore, consumptionScore, importanceScore,
            daysToExpiry, isExpired);
    }

    /**
     * 维度1: 时间紧迫度 (权重40%)
     * 计算逻辑: 根据距离过期天数评分
     */
    private double calculateTimeDimension(long daysToExpiry, boolean isExpired) {
        if (isExpired) {
            return 0; // 已过期，0分
        }

        if (daysToExpiry >= 30) {
            return 100; // 30天以上，满分
        } else if (daysToExpiry >= 14) {
            return 80; // 14-30天
        } else if (daysToExpiry >= 7) {
            return 60; // 7-14天
        } else if (daysToExpiry >= 3) {
            return 40; // 3-7天
        } else {
            return 20; // 3天内
        }
    }

    /**
     * 维度2: 库存价值 (权重25%)
     * 计算逻辑: 根据库存数量和单价评估损失风险
     */
    private double calculateValueDimension(InventoryRecord record, Material material) {
        if (material == null) {
            return 50;
        }

        // 获取库存数量
        double quantity = record.getQuantity() != null ? record.getQuantity().doubleValue() : 0;

        // 获取单价（如果有）
        BigDecimal price = material.getUnitPrice();
        double unitPrice = price != null ? price.doubleValue() : 0;

        // 计算库存价值
        double totalValue = quantity * unitPrice;

        // 根据价值评分 (价值越高，风险越大，分数越低)
        if (totalValue >= 10000) {
            return 10; // 高价值，高风险
        } else if (totalValue >= 5000) {
            return 30;
        } else if (totalValue >= 1000) {
            return 50;
        } else if (totalValue >= 500) {
            return 70;
        } else {
            return 90; // 低价值，低风险
        }
    }

    /**
     * 维度3: 消耗可能性 (权重20%)
     * 计算逻辑: 根据近期消耗速度判断是否能在过期前用完
     */
    private double calculateConsumptionDimension(InventoryRecord record, Material material) {
        if (material == null) {
            return 50;
        }

        Long materialId = material.getId();
        double currentQuantity = record.getQuantity() != null ? record.getQuantity().doubleValue() : 0;

        // 获取近30天消耗总量
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        QueryWrapper<InventoryRecord> query = new QueryWrapper<>();
        query.eq("material_id", materialId);
        query.eq("type", "consume");
        query.ge("create_time", thirtyDaysAgo);
        query.eq("is_deleted", 0);

        List<InventoryRecord> records = inventoryRecordService.list(query);
        double totalConsumption = records.stream()
            .mapToDouble(r -> r.getQuantity().doubleValue())
            .sum();

        // 计算日均消耗
        double dailyConsumption = totalConsumption / 30.0;

        if (dailyConsumption <= 0) {
            return 10; // 无消耗，无法用完，高风险
        }

        // 计算距离过期天数
        long daysToExpiry = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), record.getExpiryDate());
        if (daysToExpiry <= 0) {
            return 0; // 已过期
        }

        // 预测过期前能否用完
        double predictedConsumption = dailyConsumption * daysToExpiry;
        double consumptionRatio = predictedConsumption / currentQuantity;

        if (consumptionRatio >= 1.5) {
            return 100; // 能在过期前用完，安全
        } else if (consumptionRatio >= 1.0) {
            return 80; // 刚好能用完
        } else if (consumptionRatio >= 0.5) {
            return 60; // 能用完一半
        } else if (consumptionRatio >= 0.3) {
            return 40; // 只能用完30%
        } else {
            return 20; // 基本用不完，高风险
        }
    }

    /**
     * 维度4: 材料重要性 (权重15%)
     * 计算逻辑: 根据材料类型和近期申请频率判断重要性
     */
    private double calculateImportanceDimension(Material material) {
        if (material == null) {
            return 50;
        }

        Long materialId = material.getId();

        // 基础分数（根据材料类型）
        double baseScore;
        String type = material.getType();
        if ("PLA".equals(type) || "ABS".equals(type)) {
            baseScore = 80; // 常用材料，重要性中等
        } else if ("PETG".equals(type) || "TPU".equals(type)) {
            baseScore = 60; // 一般材料
        } else {
            baseScore = 40; // 特殊材料，重要性高（难替代）
        }

        // 根据近期申请频率调整
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        QueryWrapper<MaterialApplication> query = new QueryWrapper<>();
        query.eq("material_id", materialId);
        query.ge("create_time", sevenDaysAgo);
        query.eq("is_deleted", 0);

        long recentApplications = materialApplicationService.count(query);

        // 申请越多，说明越重要，过期影响越大
        if (recentApplications >= 5) {
            baseScore -= 30; // 高频使用，过期影响大
        } else if (recentApplications >= 3) {
            baseScore -= 20;
        } else if (recentApplications >= 1) {
            baseScore -= 10;
        }

        return Math.max(baseScore, 0);
    }

    /**
     * 根据分数获取预警级别
     */
    private String getWarningLevel(double score, boolean isExpired) {
        if (isExpired) return "CRITICAL";  // 已过期：严重
        if (score < 25) return "CRITICAL";  // 严重: 立即处理
        if (score < 45) return "HIGH";      // 警告: 3天内处理
        if (score < 65) return "MEDIUM";    // 关注: 1周内处理
        if (score < 80) return "LOW";       // 低级: 持续监控
        return "SAFE";                       // 安全: 风险较低
    }

    /**
     * 获取带四维度评分的过期预警列表
     */
    public List<Map<String, Object>> getExpiryWarningsWithScore(int days) {
        List<Map<String, Object>> result = new java.util.ArrayList<>();

        // 获取即将过期和已过期的记录
        List<InventoryRecord> expiringRecords = getExpiringRecords(days);
        List<InventoryRecord> expiredRecords = getExpiredRecords();

        // 合并列表
        java.util.Set<Long> processedIds = new java.util.HashSet<>();

        // 先处理已过期（优先级更高）
        for (InventoryRecord record : expiredRecords) {
            if (processedIds.contains(record.getId())) continue;
            processedIds.add(record.getId());

            Material material = materialService.getById(record.getMaterialId());
            ExpiryWarningResult warning = calculateExpiryScore(record, material);

            Map<String, Object> warningData = buildWarningData(record, material, warning);
            result.add(warningData);
        }

        // 再处理即将过期
        for (InventoryRecord record : expiringRecords) {
            if (processedIds.contains(record.getId())) continue;
            processedIds.add(record.getId());

            Material material = materialService.getById(record.getMaterialId());
            ExpiryWarningResult warning = calculateExpiryScore(record, material);

            Map<String, Object> warningData = buildWarningData(record, material, warning);
            result.add(warningData);
        }

        // 按分数排序（低到高，危险优先）
        result.sort((a, b) -> ((Integer) a.get("score")).compareTo((Integer) b.get("score")));

        return result;
    }

    /**
     * 构建预警数据
     */
    private Map<String, Object> buildWarningData(InventoryRecord record, Material material, ExpiryWarningResult warning) {
        Map<String, Object> warningData = new HashMap<>();

        // 基础信息
        warningData.put("id", record.getId());
        warningData.put("materialId", record.getMaterialId());
        warningData.put("materialName", material != null ? material.getName() : "未知材料");
        warningData.put("materialType", material != null ? material.getType() : "");
        warningData.put("batchNumber", record.getBatchNumber());
        warningData.put("expiryDate", record.getExpiryDate());
        warningData.put("quantity", record.getQuantity());
        warningData.put("unit", record.getUnit());
        warningData.put("warehouseLocation", record.getWarehouseLocation());

        // 时间信息
        warningData.put("daysToExpiry", warning.getDaysToExpiry());
        warningData.put("isExpired", warning.isExpired());

        // 四维度评分
        warningData.put("score", (int) Math.round(warning.getScore()));
        warningData.put("level", warning.getLevel());
        warningData.put("timeScore", (int) Math.round(warning.getTimeScore()));
        warningData.put("valueScore", (int) Math.round(warning.getValueScore()));
        warningData.put("consumptionScore", (int) Math.round(warning.getConsumptionScore()));
        warningData.put("importanceScore", (int) Math.round(warning.getImportanceScore()));

        // 保留原始记录
        warningData.put("record", record);
        warningData.put("material", material);

        return warningData;
    }

    /**
     * 获取即将过期的材料列表（带四维度评分）
     */
    public Map<String, Object> getExpiringMaterials(int days) {
        Map<String, Object> result = new HashMap<>();

        try {
            List<Map<String, Object>> warnings = getExpiryWarningsWithScore(days);

            // 只返回需要预警的（分数<80或已过期）
            List<Map<String, Object>> filteredWarnings = warnings.stream()
                .filter(w -> (Integer) w.get("score") < 80 || (Boolean) w.get("isExpired"))
                .collect(Collectors.toList());

            result.put("code", 200);
            result.put("msg", "success");
            result.put("data", filteredWarnings);
            result.put("count", filteredWarnings.size());
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取过期预警失败：" + e.getMessage());
        }

        return result;
    }

    /**
     * 获取已过期的材料列表（带四维度评分）
     */
    public Map<String, Object> getExpiredMaterials() {
        Map<String, Object> result = new HashMap<>();

        try {
            List<InventoryRecord> expiredRecords = getExpiredRecords();

            List<Map<String, Object>> expiredData = expiredRecords.stream().map(record -> {
                Material material = materialService.getById(record.getMaterialId());
                ExpiryWarningResult warning = calculateExpiryScore(record, material);
                return buildWarningData(record, material, warning);
            }).collect(Collectors.toList());

            // 按分数排序（低到高）
            expiredData.sort((a, b) -> ((Integer) a.get("score")).compareTo((Integer) b.get("score")));

            result.put("code", 200);
            result.put("msg", "success");
            result.put("data", expiredData);
            result.put("count", expiredData.size());
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取已过期材料失败：" + e.getMessage());
        }

        return result;
    }

    /**
     * 过期预警结果内部类
     */
    public static class ExpiryWarningResult {
        private final double score;              // 综合分数
        private final String level;              // 预警级别
        private final double timeScore;          // 时间维度分数
        private final double valueScore;         // 价值维度分数
        private final double consumptionScore;   // 消耗维度分数
        private final double importanceScore;    // 重要性维度分数
        private final long daysToExpiry;         // 距离过期天数
        private final boolean isExpired;         // 是否已过期

        public ExpiryWarningResult(double score, String level,
                                   double timeScore, double valueScore,
                                   double consumptionScore, double importanceScore,
                                   long daysToExpiry, boolean isExpired) {
            this.score = score;
            this.level = level;
            this.timeScore = timeScore;
            this.valueScore = valueScore;
            this.consumptionScore = consumptionScore;
            this.importanceScore = importanceScore;
            this.daysToExpiry = daysToExpiry;
            this.isExpired = isExpired;
        }

        public double getScore() { return score; }
        public String getLevel() { return level; }
        public double getTimeScore() { return timeScore; }
        public double getValueScore() { return valueScore; }
        public double getConsumptionScore() { return consumptionScore; }
        public double getImportanceScore() { return importanceScore; }
        public long getDaysToExpiry() { return daysToExpiry; }
        public boolean isExpired() { return isExpired; }
    }
}
