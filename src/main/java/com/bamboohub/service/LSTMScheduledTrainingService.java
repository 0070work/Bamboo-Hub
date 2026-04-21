package com.bamboohub.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * LSTM模型定时训练服务
 * 默认每天凌晨2点自动重新训练模型
 */
@Service
public class LSTMScheduledTrainingService {

    private static final Logger logger = LoggerFactory.getLogger(LSTMScheduledTrainingService.class);

    @Autowired
    private LSTMPredictionService lstmPredictionService;

    /**
     * 每天凌晨2点执行模型训练
     * cron表达式: 秒 分 时 日 月 周
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void scheduledTraining() {
        logger.info("开始执行LSTM模型定时训练任务");
        
        try {
            java.util.Map<String, Object> result = lstmPredictionService.triggerModelTraining();
            
            if (Boolean.TRUE.equals(result.get("success"))) {
                logger.info("LSTM模型定时训练成功完成");
            } else {
                logger.error("LSTM模型定时训练失败: {}", result.get("message"));
            }
        } catch (Exception e) {
            logger.error("LSTM模型定时训练异常", e);
        }
    }
}
