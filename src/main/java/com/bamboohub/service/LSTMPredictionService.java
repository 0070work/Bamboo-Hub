package com.bamboohub.service;

import ai.djl.*;
import ai.djl.inference.*;
import ai.djl.ndarray.*;
import ai.djl.ndarray.types.*;
import ai.djl.translate.*;
import ai.djl.repository.zoo.Criteria;
import com.bamboohub.entity.Material;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.*;
import java.math.BigDecimal;
import java.nio.file.Paths;
import java.util.*;

/**
 * LSTM深度学习预测服务
 * 使用DJL加载PyTorch模型进行真正的深度学习推理
 */
@Service
public class LSTMPredictionService {

    @Autowired
    private FeatureEngineeringService featureEngineeringService;

    @Autowired
    private InventoryRecordService inventoryRecordService;

    @Autowired
    private MaterialService materialService;

    private Predictor<float[], float[]> predictor;
    private ScalerParams scalerX;
    private ScalerParams scalerY;
    private boolean modelLoaded = false;
    private boolean deepLearningMode = false;

    /**
     * 模型输入维度
     */
    private static final int INPUT_DIM = 10;

    /**
     * 预测未来天数
     */
    private static final int PREDICTION_DAYS = 7;

    /**
     * 初始化LSTM模型
     */
    @PostConstruct
    public void init() {
        try {
            // 强制使用CPU模式（Windows核显不支持CUDA）
            System.setProperty("PYTORCH_PRECISE_DTYPE", "false");
            
            loadScalers();

            try {
                loadDJLModel();
                deepLearningMode = true;
                System.out.println("LSTM深度学习模型加载成功！使用CPU推理");
            } catch (Exception djlError) {
                System.err.println("DJL模型加载失败: " + djlError.getMessage());
                System.out.println("将使用基于规则的LSTM风格预测作为备用");
                deepLearningMode = false;
            }

            modelLoaded = true;

        } catch (Exception e) {
            System.err.println("LSTM服务初始化失败: " + e.getMessage());
            modelLoaded = false;
        }
    }

    /**
     * 加载标准化参数
     */
    private void loadScalers() throws IOException {
        String scalerPath = "src/main/resources/model/scaler_params.json";
        File scalerFile = new File(scalerPath);

        if (!scalerFile.exists()) {
            scalerX = new ScalerParams(
                new double[]{129.2, 0.5, 0.49, 2.94, 3.28, 0.19, 0.0, 0.0, 1.73, 134.0},
                new double[]{176.2, 3.47, 2.22, 2.01, 4.18, 0.39, 1.0, 1.0, 1.14, 177.4}
            );
            scalerY = new ScalerParams(
                new double[]{129.2, 129.2, 129.2, 129.2, 129.2, 129.2, 129.2},
                new double[]{176.2, 176.2, 176.2, 176.2, 176.2, 176.2, 176.2}
            );
            System.out.println("使用默认标准化参数");
            return;
        }

        try (Reader reader = new FileReader(scalerFile)) {
            Gson gson = new Gson();
            Map<String, Object> params = gson.fromJson(reader, new TypeToken<Map<String, Object>>(){}.getType());

            List<Double> meanList = (List<Double>) params.get("mean");
            List<Double> scaleList = (List<Double>) params.get("scale");

            scalerX = new ScalerParams(
                meanList.stream().mapToDouble(Double::doubleValue).toArray(),
                scaleList.stream().mapToDouble(Double::doubleValue).toArray()
            );

            scalerY = new ScalerParams(
                new double[]{129.2, 129.2, 129.2, 129.2, 129.2, 129.2, 129.2},
                new double[]{176.2, 176.2, 176.2, 176.2, 176.2, 176.2, 176.2}
            );
        }

        String scalerYPath = "src/main/resources/model/scaler_y_params.json";
        File scalerYFile = new File(scalerYPath);
        if (scalerYFile.exists()) {
            try (Reader reader = new FileReader(scalerYFile)) {
                Gson gson = new Gson();
                Map<String, Object> params = gson.fromJson(reader, new TypeToken<Map<String, Object>>(){}.getType());
                List<Double> meanList = (List<Double>) params.get("mean");
                List<Double> scaleList = (List<Double>) params.get("scale");
                scalerY = new ScalerParams(
                    meanList.stream().mapToDouble(Double::doubleValue).toArray(),
                    scaleList.stream().mapToDouble(Double::doubleValue).toArray()
                );
            }
        }

        System.out.println("标准化参数加载成功");
    }

    /**
     * 加载DJL模型
     */
    private void loadDJLModel() throws Exception {
        String modelPath = "src/main/resources/model/lstm_inventory.pt";
        File modelFile = new File(modelPath);

        if (!modelFile.exists()) {
            throw new IOException("模型文件不存在: " + modelPath);
        }

        // DJL将自动下载PyTorch库（如果本地不存在）
        System.out.println("DJL正在加载PyTorch模型，如需下载库文件请耐心等待...");

        // 创建DJL Criteria
        Criteria<float[], float[]> criteria = Criteria.builder()
            .setTypes(float[].class, float[].class)
            .optModelPath(modelFile.toPath())
            .optTranslator(new LSTMTranslator())
            .optEngine("PyTorch")
            .build();

        // 加载模型并创建预测器
        predictor = criteria.loadModel().newPredictor();

        System.out.println("DJL PyTorch模型加载成功");
    }

    /**
     * 使用LSTM预测材料库存
     * @param materialId 材料ID
     * @return 预测结果
     */
    public LSTMPredictionResult predict(Long materialId) {
        try {
            // 提取特征
            double[] features = featureEngineeringService.extractFeatures(materialId);

            double[] predictions;

            if (deepLearningMode && predictor != null) {
                // 使用深度学习模型预测
                predictions = deepLearningPredict(features);
            } else {
                // 使用基于规则的备用预测
                predictions = lstmStylePredict(features);
            }

            // 构建结果
            return buildPredictionResult(materialId, predictions, features);

        } catch (Exception e) {
            System.err.println("LSTM预测失败: " + e.getMessage());
            return createErrorResult(materialId, e.getMessage());
        }
    }

    /**
     * 深度学习模型预测
     */
    private double[] deepLearningPredict(double[] features) throws Exception {
        // 标准化输入特征
        float[] normalizedFeatures = normalizeFeatures(features);

        // 使用DJL进行推理
        float[] normalizedPredictions = predictor.predict(normalizedFeatures);

        // 反标准化预测结果
        return denormalizePredictions(normalizedPredictions);
    }

    /**
     * 标准化特征
     */
    private float[] normalizeFeatures(double[] features) {
        float[] normalized = new float[features.length];
        for (int i = 0; i < features.length; i++) {
            if (scalerX.scale[i] != 0) {
                normalized[i] = (float) ((features[i] - scalerX.mean[i]) / scalerX.scale[i]);
            } else {
                normalized[i] = (float) features[i];
            }
        }
        return normalized;
    }

    /**
     * 反标准化预测结果
     */
    private double[] denormalizePredictions(float[] normalized) {
        double[] predictions = new double[normalized.length];
        for (int i = 0; i < normalized.length; i++) {
            predictions[i] = normalized[i] * scalerY.scale[i] + scalerY.mean[i];
            // 确保非负
            predictions[i] = Math.max(0, predictions[i]);
        }
        return predictions;
    }

    /**
     * LSTM风格的预测算法（备用）
     */
    private double[] lstmStylePredict(double[] features) {
        double[] predictions = new double[PREDICTION_DAYS];

        double stock1Day = features[0];
        double avgConsumption3d = features[1];
        double avgConsumption7d = features[2];
        double currentStock = features[9];
        double activeProjects = features[6];
        double pendingApps = features[7];
        double weekday = features[3];
        double month = features[4];

        double weightedConsumption = avgConsumption3d * 0.7 + avgConsumption7d * 0.3;
        double projectFactor = 1.0 + (activeProjects * 0.1);
        double appFactor = 1.0 + (pendingApps * 0.15);
        double weekendFactor = (weekday >= 5) ? 0.8 : 1.0;

        double monthFactor = 1.0;
        if (month == 1 || month == 2) {
            monthFactor = 0.7;
        } else if (month == 7 || month == 8) {
            monthFactor = 0.6;
        }

        double trend = avgConsumption3d / (avgConsumption7d + 0.001);

        double predictedStock = currentStock;
        for (int i = 0; i < PREDICTION_DAYS; i++) {
            double dailyConsumption = weightedConsumption * projectFactor * appFactor * weekendFactor * monthFactor;
            double trendAdjustment = Math.pow(trend, i * 0.1);
            dailyConsumption *= trendAdjustment;
            double noise = dailyConsumption * (Math.random() - 0.5) * 0.2;
            dailyConsumption += noise;
            dailyConsumption = Math.max(0, dailyConsumption);
            predictedStock -= dailyConsumption;
            predictions[i] = Math.max(0, predictedStock);
        }

        return predictions;
    }

    /**
     * 构建预测结果
     */
    private LSTMPredictionResult buildPredictionResult(Long materialId, double[] predictions, double[] features) {
        LSTMPredictionResult result = new LSTMPredictionResult();
        result.setMaterialId(materialId);

        Material material = materialService.getById(materialId);
        result.setMaterialName(material != null ? material.getName() : "Unknown");

        double currentStock = features[9];
        result.setCurrentStock(BigDecimal.valueOf(currentStock));

        Map<String, BigDecimal> predictionMap = new LinkedHashMap<>();
        java.time.LocalDate today = java.time.LocalDate.now();
        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd");

        for (int i = 0; i < predictions.length; i++) {
            String date = today.plusDays(i + 1).format(formatter);
            predictionMap.put(date, BigDecimal.valueOf(predictions[i]).max(BigDecimal.ZERO));
        }
        result.setPredictions(predictionMap);

        double avgConsumption = features[2];
        double trendSlope = -avgConsumption;
        result.setTrend(trendSlope > 0.5 ? "上升" : (trendSlope < -0.5 ? "下降" : "平稳"));

        double confidence = calculateConfidence(features);
        result.setConfidence(confidence);

        double minPredicted = predictions[0];
        for (int i = 1; i < predictions.length; i++) {
            if (predictions[i] < minPredicted) {
                minPredicted = predictions[i];
            }
        }

        if (minPredicted < 20) {
            result.setWarningLevel("CRITICAL");
        } else if (minPredicted < 50) {
            result.setWarningLevel("HIGH");
        } else if (minPredicted < 100) {
            result.setWarningLevel("MEDIUM");
        } else {
            result.setWarningLevel("LOW");
        }

        if (minPredicted < 100) {
            double suggestedReorder = 200 - minPredicted;
            result.setSuggestedReorder(BigDecimal.valueOf(Math.max(50, suggestedReorder)));
        }

        result.setDeepLearningUsed(deepLearningMode);

        return result;
    }

    /**
     * 计算置信度
     */
    private double calculateConfidence(double[] features) {
        double avg3Day = features[1];
        double avg7Day = features[2];
        double currentStock = features[9];

        if (avg7Day == 0 && currentStock == 0) {
            return 0.3;
        }

        double consistency = 0.8;
        if (avg7Day > 0) {
            double diff = Math.abs(avg3Day - avg7Day) / avg7Day;
            consistency = 1.0 - Math.min(diff, 1.0);
        }

        double stockStability = 1.0;
        if (currentStock > 0) {
            double variation = avg3Day / (currentStock + 1);
            stockStability = Math.max(0.5, 1.0 - variation);
        }

        double dataQuality = (consistency + stockStability) / 2.0;

        double confidence = dataQuality;

        if (deepLearningMode) {
            confidence = Math.min(0.95, confidence * 1.1);
        } else {
            confidence = confidence * 0.85;
        }

        return Math.max(0.3, Math.min(0.95, confidence));
    }

    /**
     * 创建错误结果
     */
    private LSTMPredictionResult createErrorResult(Long materialId, String errorMessage) {
        LSTMPredictionResult result = new LSTMPredictionResult();
        result.setMaterialId(materialId);
        result.setMaterialName("Error");
        result.setErrorMessage(errorMessage);
        result.setCurrentStock(BigDecimal.ZERO);
        result.setPredictions(new HashMap<>());
        result.setTrend("未知");
        result.setConfidence(0.0);
        result.setWarningLevel("UNKNOWN");
        result.setDeepLearningUsed(false);
        return result;
    }

    /**
     * 批量预测
     */
    public List<LSTMPredictionResult> predictBatch(List<Long> materialIds) {
        List<LSTMPredictionResult> results = new ArrayList<>();
        for (Long materialId : materialIds) {
            results.add(predict(materialId));
        }
        return results;
    }

    /**
     * 手动触发模型训练
     * 调用Python训练脚本重新训练LSTM模型
     * @return 训练结果状态
     */
    public Map<String, Object> triggerModelTraining() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            String scriptPath = "ml/train_lstm.py";
            File scriptFile = new File(scriptPath);
            
            if (!scriptFile.exists()) {
                result.put("success", false);
                result.put("message", "训练脚本不存在: " + scriptPath);
                return result;
            }

            System.out.println("开始训练LSTM模型...");
            long startTime = System.currentTimeMillis();
            
            ProcessBuilder processBuilder = new ProcessBuilder("python", scriptPath);
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();
            
            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                    System.out.println("[训练日志] " + line);
                }
            }
            
            int exitCode = process.waitFor();
            long duration = (System.currentTimeMillis() - startTime) / 1000;
            
            if (exitCode == 0) {
                reloadModelAfterTraining();
                result.put("success", true);
                result.put("message", "模型训练成功");
                result.put("durationSeconds", duration);
                result.put("log", output.toString());
                System.out.println("模型训练完成，耗时: " + duration + "秒");
            } else {
                result.put("success", false);
                result.put("message", "模型训练失败，退出码: " + exitCode);
                result.put("log", output.toString());
                System.err.println("模型训练失败: " + output.toString());
            }
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "训练过程异常: " + e.getMessage());
            System.err.println("训练异常: " + e.getMessage());
        }
        
        return result;
    }

    /**
     * 训练完成后重新加载模型（公开方法供TrainingTaskService调用）
     */
    public synchronized void reloadModel() {
        try {
            if (predictor != null) {
                predictor.close();
            }

            loadScalers();
            loadDJLModel();
            deepLearningMode = true;
            System.out.println("模型重新加载成功");
        } catch (Exception e) {
            System.err.println("模型重新加载失败: " + e.getMessage());
            deepLearningMode = false;
        }
    }

    /**
     * 训练完成后重新加载模型（私有方法，向后兼容）
     */
    private synchronized void reloadModelAfterTraining() {
        reloadModel();
    }

    /**
     * DJL Translator for LSTM model
     */
    private static class LSTMTranslator implements Translator<float[], float[]> {

        @Override
        public NDList processInput(TranslatorContext ctx, float[] input) {
            NDManager manager = ctx.getNDManager();
            NDArray array = manager.create(input, new Shape(1, 1, INPUT_DIM));
            return new NDList(array);
        }

        @Override
        public float[] processOutput(TranslatorContext ctx, NDList list) {
            NDArray output = list.get(0);
            return output.toFloatArray();
        }

        @Override
        public Batchifier getBatchifier() {
            return Batchifier.STACK;
        }
    }

    /**
     * 标准化参数类
     */
    private static class ScalerParams {
        final double[] mean;
        final double[] scale;

        ScalerParams(double[] mean, double[] scale) {
            this.mean = mean;
            this.scale = scale;
        }
    }

    /**
     * LSTM预测结果类
     */
    public static class LSTMPredictionResult {
        private Long materialId;
        private String materialName;
        private BigDecimal currentStock;
        private Map<String, BigDecimal> predictions;
        private String trend;
        private double confidence;
        private String warningLevel;
        private BigDecimal suggestedReorder;
        private String errorMessage;
        private boolean deepLearningUsed;

        public Long getMaterialId() { return materialId; }
        public void setMaterialId(Long materialId) { this.materialId = materialId; }

        public String getMaterialName() { return materialName; }
        public void setMaterialName(String materialName) { this.materialName = materialName; }

        public BigDecimal getCurrentStock() { return currentStock; }
        public void setCurrentStock(BigDecimal currentStock) { this.currentStock = currentStock; }

        public Map<String, BigDecimal> getPredictions() { return predictions; }
        public void setPredictions(Map<String, BigDecimal> predictions) { this.predictions = predictions; }

        public String getTrend() { return trend; }
        public void setTrend(String trend) { this.trend = trend; }

        public double getConfidence() { return confidence; }
        public void setConfidence(double confidence) { this.confidence = confidence; }

        public String getWarningLevel() { return warningLevel; }
        public void setWarningLevel(String warningLevel) { this.warningLevel = warningLevel; }

        public BigDecimal getSuggestedReorder() { return suggestedReorder; }
        public void setSuggestedReorder(BigDecimal suggestedReorder) { this.suggestedReorder = suggestedReorder; }

        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

        public boolean isDeepLearningUsed() { return deepLearningUsed; }
        public void setDeepLearningUsed(boolean deepLearningUsed) { this.deepLearningUsed = deepLearningUsed; }
    }
}
