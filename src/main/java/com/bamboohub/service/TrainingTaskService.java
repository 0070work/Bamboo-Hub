package com.bamboohub.service;

import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 训练任务管理服务
 * 负责异步执行模型训练并跟踪任务状态
 */
@Service
public class TrainingTaskService {

    private final LSTMPredictionService lstmPredictionService;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final Map<String, TrainingTask> tasks = new ConcurrentHashMap<>();

    public TrainingTaskService(LSTMPredictionService lstmPredictionService) {
        this.lstmPredictionService = lstmPredictionService;
    }

    @PostConstruct
    public void init() {
        System.out.println("TrainingTaskService 初始化完成");
    }

    /**
     * 启动异步训练任务
     * @return 任务ID
     */
    public String startTraining() {
        String taskId = UUID.randomUUID().toString().substring(0, 8);
        TrainingTask task = new TrainingTask(taskId, "PENDING", 0, "准备中...");
        tasks.put(taskId, task);

        executor.submit(() -> {
            try {
                doTraining(task);
            } catch (Exception e) {
                task.setStatus("FAILED");
                task.setMessage("训练异常: " + e.getMessage());
                task.setProgress(100);
            }
        });

        return taskId;
    }

    /**
     * 查询任务状态
     */
    public TrainingTask getTask(String taskId) {
        return tasks.get(taskId);
    }

    /**
     * 执行实际训练
     */
    private void doTraining(TrainingTask task) {
        try {
            String scriptPath = "ml/train_lstm.py";
            File scriptFile = new File(scriptPath);

            if (!scriptFile.exists()) {
                task.setStatus("FAILED");
                task.setMessage("训练脚本不存在: " + scriptPath);
                task.setProgress(100);
                return;
            }

            task.setStatus("RUNNING");
            task.setMessage("导出数据并启动训练...");
            task.setProgress(5);

            ProcessBuilder processBuilder = new ProcessBuilder("python", scriptPath);
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();

            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                    System.out.println("[训练日志] " + line);

                    // 根据输出解析训练进度
                    updateProgress(line, task);
                }
            }

            int exitCode = process.waitFor();

            if (exitCode == 0) {
                task.setMessage("训练完成，正在重新加载模型...");
                task.setProgress(95);

                lstmPredictionService.reloadModel();

                task.setStatus("COMPLETED");
                task.setMessage("模型训练完成并已成功加载");
                task.setProgress(100);
                System.out.println("[训练任务] 完成 - " + task.getTaskId());
            } else {
                task.setStatus("FAILED");
                task.setMessage("模型训练失败，退出码: " + exitCode);
                task.setProgress(100);
                System.err.println("[训练任务] 失败 - " + output.toString());
            }
        } catch (Exception e) {
            task.setStatus("FAILED");
            task.setMessage("训练异常: " + e.getMessage());
            task.setProgress(100);
        }
    }

    /**
     * 根据训练日志更新进度
     */
    private void updateProgress(String line, TrainingTask task) {
        if (line.contains("从数据库加载真实数据")) {
            task.setMessage("导出数据...");
            task.setProgress(5);
        } else if (line.contains("模型结构")) {
            task.setMessage("构建模型...");
            task.setProgress(15);
        } else if (line.contains("开始训练")) {
            task.setMessage("模型训练中...");
            task.setProgress(20);
        } else if (line.contains("Epoch [") && line.contains("/100]")) {
            try {
                int start = line.indexOf("Epoch [") + 7;
                int end = line.indexOf("/100]");
                int epoch = Integer.parseInt(line.substring(start, end).trim());
                int progress = 20 + (epoch * 70 / 100);
                task.setProgress(progress);
                task.setMessage(String.format("训练中... Epoch %d/100", epoch));
            } catch (Exception ignored) {
            }
        } else if (line.contains("模型评估结果")) {
            task.setMessage("评估模型...");
            task.setProgress(92);
        } else if (line.contains("模型已导出")) {
            task.setMessage("保存模型...");
            task.setProgress(95);
        }
    }

    /**
     * 训练任务信息类
     */
    public static class TrainingTask {
        private final String taskId;
        private String status;
        private int progress;
        private String message;

        public TrainingTask(String taskId, String status, int progress, String message) {
            this.taskId = taskId;
            this.status = status;
            this.progress = progress;
            this.message = message;
        }

        public String getTaskId() {
            return taskId;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public int getProgress() {
            return progress;
        }

        public void setProgress(int progress) {
            this.progress = progress;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }
}
