# 项目清理和 README 更新计划

## 一、识别到的老文件/残留文件

### 1. 重复的过期预警页面
- **文件**: `frontend/src/views/admin/material/ExpiryWarning.vue`
- **问题**: 与 `frontend/src/views/admin/warning/ExpiryWarning.vue` 功能重复
- **状态**: 路由未引用，是旧版残留文件
- **操作**: 删除

### 2. 根目录残留数据文件
- **文件**: `data_stats.json`（根目录）
- **问题**: 与 `ml/data_stats.json` 重复
- **操作**: 删除

- **文件**: `training_data.csv`（根目录）
- **问题**: 与 `ml/training_data.csv` 重复
- **操作**: 删除

### 3. Python 缓存目录
- **目录**: `ml/__pycache__/`
- **问题**: Python 编译缓存，不应提交到仓库
- **操作**: 删除（并确保 .gitignore 忽略）

### 4. 线性回归预测服务（保留但标记为备用）
- **文件**: `InventoryPredictionService.java`
- **文件**: `FeatureEngineeringService.java`
- **文件**: `LSTMScheduledTrainingService.java`
- **端点**: `DashboardController` 中的 `/inventory-warnings` 和 `/predict-inventory`
- **状态**: Dashboard.vue 已改用 LSTM API，这些端点前端未调用但代码保留
- **操作**: 保留（作为备用算法），但不在 README 中提及

## 二、README 更新内容

### 需要更新的部分
1. **项目创新点**: 将"Apache Commons Math 线性回归"改为"LSTM 深度学习预测"
2. **后端技术栈**: 删除 Apache Commons Math，添加 DJL、PyTorch、Python
3. **项目结构**: 更新 service 层，添加 LSTM 相关服务类
4. **功能模块 - 数据分析**: 将"线性回归预测"改为"LSTM 深度学习预测"
5. **系统特色**: 将第6点"AI 预测"更新为 LSTM 描述
6. **注意事项**: 删除第8点线性回归相关内容
7. **系统局限性**: 更新为 LSTM 可优化方向

### 需要添加的内容
1. 过期预警和库存预警的四维度加权评分算法说明
2. LSTM 模型的技术细节（10维特征、7天预测）
3. Python 训练脚本说明
4. 异步训练任务功能
