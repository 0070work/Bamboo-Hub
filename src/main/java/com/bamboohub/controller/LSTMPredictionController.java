package com.bamboohub.controller;

import com.bamboohub.service.LSTMPredictionService;
import com.bamboohub.service.LSTMPredictionService.LSTMPredictionResult;
import com.bamboohub.service.TrainingTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Paths;
import java.util.*;

/**
 * LSTM深度学习预测控制器
 */
@RestController
@RequestMapping("/api/lstm")
public class LSTMPredictionController {

    @Autowired
    private LSTMPredictionService lstmPredictionService;

    @Autowired
    private TrainingTaskService trainingTaskService;

    /**
     * 使用LSTM预测特定材料的库存
     */
    @GetMapping("/predict/{materialId}")
    public Map<String, Object> predictInventory(@PathVariable Long materialId) {
        Map<String, Object> response = new HashMap<>();

        try {
            LSTMPredictionResult result = lstmPredictionService.predict(materialId);

            if (result.getErrorMessage() != null) {
                response.put("code", 500);
                response.put("msg", "预测失败: " + result.getErrorMessage());
                return response;
            }

            response.put("code", 200);
            response.put("msg", "success");
            response.put("data", convertToMap(result));

        } catch (Exception e) {
            response.put("code", 500);
            response.put("msg", "预测失败: " + e.getMessage());
        }

        return response;
    }

    /**
     * 批量预测多个材料
     */
    @PostMapping("/predict/batch")
    public Map<String, Object> predictBatch(@RequestBody List<Long> materialIds) {
        Map<String, Object> response = new HashMap<>();

        try {
            List<LSTMPredictionResult> results = lstmPredictionService.predictBatch(materialIds);

            List<Map<String, Object>> dataList = new ArrayList<>();
            for (LSTMPredictionResult result : results) {
                dataList.add(convertToMap(result));
            }

            response.put("code", 200);
            response.put("msg", "success");
            response.put("data", dataList);

        } catch (Exception e) {
            response.put("code", 500);
            response.put("msg", "批量预测失败: " + e.getMessage());
        }

        return response;
    }

    /**
     * 获取所有材料的LSTM预测
     */
    @GetMapping("/predict-all")
    public Map<String, Object> predictAllMaterials() {
        Map<String, Object> response = new HashMap<>();

        try {
            response.put("code", 200);
            response.put("msg", "success");
            response.put("note", "请传入材料ID列表使用 /predict/batch 接口");

        } catch (Exception e) {
            response.put("code", 500);
            response.put("msg", "预测失败: " + e.getMessage());
        }

        return response;
    }

    /**
     * 获取模型性能指标（MAE/RMSE/MAPE等）
     */
    @GetMapping("/metrics")
    public Map<String, Object> getModelMetrics() {
        Map<String, Object> response = new HashMap<>();

        try {
            String metricsPath = "src/main/resources/model/metrics.json";
            File metricsFile = new File(metricsPath);

            if (!metricsFile.exists()) {
                response.put("code", 404);
                response.put("msg", "模型指标文件不存在");
                return response;
            }

            try (Reader reader = new FileReader(metricsFile)) {
                com.google.gson.Gson gson = new com.google.gson.Gson();
                Map<String, Object> metrics = gson.fromJson(reader,
                    com.google.gson.reflect.TypeToken.getParameterized(Map.class, String.class, Object.class).getType());

                response.put("code", 200);
                response.put("msg", "success");
                response.put("data", metrics);
            }

        } catch (IOException e) {
            response.put("code", 500);
            response.put("msg", "获取模型指标失败: " + e.getMessage());
        }

        return response;
    }

    /**
     * 获取模型状态信息
     */
    @GetMapping("/status")
    public Map<String, Object> getModelStatus() {
        Map<String, Object> response = new HashMap<>();

        try {
            String modelPath = "src/main/resources/model/lstm_inventory.pt";
            String scalerPath = "src/main/resources/model/scaler_params.json";
            String metricsPath = "src/main/resources/model/metrics.json";

            File modelFile = new File(modelPath);
            File scalerFile = new File(scalerPath);
            File metricsFile = new File(metricsPath);

            Map<String, Object> status = new HashMap<>();
            status.put("modelExists", modelFile.exists());
            status.put("scalerExists", scalerFile.exists());
            status.put("metricsExists", metricsFile.exists());

            if (modelFile.exists()) {
                status.put("modelSize", modelFile.length());
                status.put("modelLastModified", modelFile.lastModified());
            }

            if (metricsFile.exists()) {
                try (Reader reader = new FileReader(metricsFile)) {
                    com.google.gson.Gson gson = new com.google.gson.Gson();
                    Map<String, Object> metrics = gson.fromJson(reader,
                        com.google.gson.reflect.TypeToken.getParameterized(Map.class, String.class, Object.class).getType());
                    status.put("metrics", metrics);
                }
            }

            response.put("code", 200);
            response.put("msg", "success");
            response.put("data", status);

        } catch (Exception e) {
            response.put("code", 500);
            response.put("msg", "获取模型状态失败: " + e.getMessage());
        }

        return response;
    }

    /**
     * 启动异步模型训练（立即返回taskId）
     */
    @PostMapping("/train")
    public Map<String, Object> trainModel() {
        Map<String, Object> response = new HashMap<>();
        try {
            String taskId = trainingTaskService.startTraining();
            response.put("code", 200);
            response.put("msg", "训练任务已启动");
            response.put("data", taskId);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("msg", "启动训练失败: " + e.getMessage());
        }
        return response;
    }

    /**
     * 查询训练任务状态
     */
    @GetMapping("/train/status/{taskId}")
    public Map<String, Object> getTrainingStatus(@PathVariable String taskId) {
        Map<String, Object> response = new HashMap<>();
        try {
            TrainingTaskService.TrainingTask task = trainingTaskService.getTask(taskId);
            if (task == null) {
                response.put("code", 404);
                response.put("msg", "任务不存在");
                return response;
            }
            response.put("code", 200);
            response.put("data", task);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("msg", "查询失败: " + e.getMessage());
        }
        return response;
    }

    /**
     * 将预测结果转换为Map
     */
    private Map<String, Object> convertToMap(LSTMPredictionResult result) {
        Map<String, Object> map = new HashMap<>();
        map.put("materialId", result.getMaterialId());
        map.put("materialName", result.getMaterialName());
        map.put("currentStock", result.getCurrentStock());
        map.put("predictions", result.getPredictions());
        map.put("trend", result.getTrend());
        map.put("confidence", result.getConfidence());
        map.put("confidencePercent", String.format("%.1f%%", result.getConfidence() * 100));
        map.put("warningLevel", result.getWarningLevel());
        map.put("suggestedReorder", result.getSuggestedReorder());
        map.put("deepLearningUsed", result.isDeepLearningUsed());

        String warningLevelText;
        switch (result.getWarningLevel()) {
            case "CRITICAL":
                warningLevelText = "严重预警";
                break;
            case "HIGH":
                warningLevelText = "高级预警";
                break;
            case "MEDIUM":
                warningLevelText = "中级预警";
                break;
            case "LOW":
                warningLevelText = "低级预警";
                break;
            default:
                warningLevelText = "正常";
        }
        map.put("warningLevelText", warningLevelText);

        return map;
    }
}
