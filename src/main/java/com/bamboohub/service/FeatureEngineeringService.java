package com.bamboohub.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bamboohub.entity.InventoryRecord;
import com.bamboohub.entity.Material;
import com.bamboohub.entity.MaterialApplication;
import com.bamboohub.entity.Project;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * 特征工程服务 - 为LSTM深度学习模型准备输入特征
 */
@Service
public class FeatureEngineeringService {

    @Autowired
    private InventoryRecordService inventoryRecordService;

    @Autowired
    private MaterialApplicationService materialApplicationService;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private MaterialService materialService;

    /**
     * 特征维度数
     */
    public static final int FEATURE_DIM = 10;

    /**
     * 获取材料的LSTM输入特征
     * @param materialId 材料ID
     * @return 特征向量 [前1天库存, 前3天平均消耗, 前7天平均消耗, 星期几, 月份, 是否月初, 活跃项目数, 待审批申请数, 材料类型编码, 当前库存]
     */
    public double[] extractFeatures(Long materialId) {
        double[] features = new double[FEATURE_DIM];

        // 获取当前日期
        LocalDate today = LocalDate.now();
        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime yesterdayStart = today.minusDays(1).atStartOfDay();
        LocalDateTime threeDaysAgo = today.minusDays(3).atStartOfDay();
        LocalDateTime sevenDaysAgo = today.minusDays(7).atStartOfDay();

        // 特征1: 前1天库存量
        features[0] = getStockAtDate(materialId, yesterdayStart);

        // 特征2: 前3天平均消耗
        features[1] = getAverageConsumption(materialId, threeDaysAgo, yesterdayStart, 3);

        // 特征3: 前7天平均消耗
        features[2] = getAverageConsumption(materialId, sevenDaysAgo, yesterdayStart, 7);

        // 特征4: 星期几 (0-6)
        features[3] = today.getDayOfWeek().getValue() % 7;

        // 特征5: 月份 (1-12)
        features[4] = today.getMonthValue();

        // 特征6: 是否月初 (1-5号为月初)
        features[5] = today.getDayOfMonth() <= 5 ? 1.0 : 0.0;

        // 特征7: 活跃项目数
        features[6] = getActiveProjectCount(materialId);

        // 特征8: 待审批申请数
        features[7] = getPendingApplicationCount(materialId);

        // 特征9: 材料类型编码
        features[8] = getMaterialTypeCode(materialId);

        // 特征10: 当前库存水平
        features[9] = getCurrentStock(materialId);

        return features;
    }

    /**
     * 批量获取多个材料的特征
     */
    public Map<Long, double[]> extractFeaturesBatch(List<Long> materialIds) {
        Map<Long, double[]> featuresMap = new HashMap<>();
        for (Long materialId : materialIds) {
            featuresMap.put(materialId, extractFeatures(materialId));
        }
        return featuresMap;
    }

    /**
     * 获取指定日期的库存量
     */
    private double getStockAtDate(Long materialId, LocalDateTime date) {
        // 查询该日期之前的累计库存
        QueryWrapper<InventoryRecord> query = new QueryWrapper<>();
        query.eq("material_id", materialId)
                .le("create_time", date)
                .eq("is_deleted", 0);

        List<InventoryRecord> records = inventoryRecordService.list(query);
        double stock = 0;
        for (InventoryRecord record : records) {
            int quantity = record.getQuantity().intValue();
            if ("purchase".equals(record.getType()) || "return_in".equals(record.getType())) {
                stock += quantity;
            } else if ("consume".equals(record.getType()) || "scrap".equals(record.getType())) {
                stock -= quantity;
            }
        }
        return Math.max(0, stock);
    }

    /**
     * 计算指定时间段的平均消耗
     */
    private double getAverageConsumption(Long materialId, LocalDateTime start, LocalDateTime end, int days) {
        QueryWrapper<InventoryRecord> query = new QueryWrapper<>();
        query.eq("material_id", materialId)
                .ge("create_time", start)
                .le("create_time", end)
                .eq("is_deleted", 0)
                .and(qw -> qw.eq("type", "consume").or().eq("type", "scrap"));

        List<InventoryRecord> records = inventoryRecordService.list(query);
        double totalConsumption = records.stream()
                .mapToDouble(r -> r.getQuantity().doubleValue())
                .sum();

        return days > 0 ? totalConsumption / days : 0;
    }

    /**
     * 获取活跃项目数（使用该材料的进行中项目）
     */
    private double getActiveProjectCount(Long materialId) {
        // 获取使用该材料的所有项目ID
        QueryWrapper<MaterialApplication> query = new QueryWrapper<>();
        query.eq("material_id", materialId)
                .eq("is_deleted", 0)
                .isNotNull("project_id");

        List<MaterialApplication> applications = materialApplicationService.list(query);
        Set<Long> projectIds = new HashSet<>();
        for (MaterialApplication app : applications) {
            if (app.getProjectId() != null) {
                projectIds.add(app.getProjectId());
            }
        }

        // 统计活跃项目数
        int activeCount = 0;
        for (Long projectId : projectIds) {
            Project project = projectService.getById(projectId);
            if (project != null && "in_progress".equals(project.getStatus())) {
                activeCount++;
            }
        }

        return activeCount;
    }

    /**
     * 获取待审批申请数
     */
    private double getPendingApplicationCount(Long materialId) {
        QueryWrapper<MaterialApplication> query = new QueryWrapper<>();
        query.eq("material_id", materialId)
                .eq("status", "pending")
                .eq("is_deleted", 0);

        return materialApplicationService.count(query);
    }

    /**
     * 获取材料类型编码
     */
    private double getMaterialTypeCode(Long materialId) {
        Material material = materialService.getById(materialId);
        if (material == null) {
            return 0;
        }

        String type = material.getType();
        if (type == null) {
            return 0;
        }

        // 材料类型编码映射
        switch (type.toUpperCase()) {
            case "PLA":
                return 1.0;
            case "ABS":
                return 2.0;
            case "PETG":
                return 3.0;
            case "TPU":
                return 4.0;
            case "NYLON":
                return 5.0;
            case "PC":
                return 6.0;
            default:
                return 0.0;
        }
    }

    /**
     * 获取当前库存
     */
    private double getCurrentStock(Long materialId) {
        BigDecimal stock = inventoryRecordService.getCurrentStock(materialId);
        return stock != null ? stock.doubleValue() : 0;
    }

    /**
     * 特征标准化（Z-score标准化）
     */
    public double[] normalizeFeatures(double[] features) {
        // 预计算的均值和标准差（基于训练数据）
        double[] mean = {200.0, 15.0, 15.0, 3.0, 6.5, 0.16, 3.0, 2.0, 2.5, 200.0};
        double[] std = {100.0, 10.0, 8.0, 2.0, 3.5, 0.37, 2.0, 3.0, 2.0, 100.0};

        double[] normalized = new double[features.length];
        for (int i = 0; i < features.length; i++) {
            if (std[i] != 0) {
                normalized[i] = (features[i] - mean[i]) / std[i];
            } else {
                normalized[i] = features[i];
            }
        }
        return normalized;
    }
}
