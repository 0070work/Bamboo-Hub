"""
LSTM库存预测模型训练脚本
使用PyTorch训练，导出TorchScript格式供Java DJL使用
使用真实数据库数据
"""

import torch
import torch.nn as nn
import torch.optim as optim
import numpy as np
import pandas as pd
from sklearn.preprocessing import StandardScaler
from sklearn.model_selection import train_test_split
import json
import os
from datetime import datetime, timedelta

# 导入数据导出模块
from data_exporter import generate_training_data

# 设置随机种子
np.random.seed(42)
torch.manual_seed(42)


class InventoryLSTM(nn.Module):
    """LSTM库存预测模型"""

    def __init__(self, input_dim=10, hidden_dim=64, num_layers=2, output_dim=7, dropout=0.2):
        super(InventoryLSTM, self).__init__()

        self.hidden_dim = hidden_dim
        self.num_layers = num_layers

        # LSTM层
        self.lstm = nn.LSTM(
            input_size=input_dim,
            hidden_size=hidden_dim,
            num_layers=num_layers,
            batch_first=True,
            dropout=dropout if num_layers > 1 else 0
        )

        # 全连接层
        self.fc = nn.Sequential(
            nn.Linear(hidden_dim, 32),
            nn.ReLU(),
            nn.Dropout(dropout),
            nn.Linear(32, 16),
            nn.ReLU(),
            nn.Linear(16, output_dim)
        )

    def forward(self, x):
        # LSTM输出: (batch_size, seq_len, hidden_dim)
        lstm_out, (hidden, cell) = self.lstm(x)

        # 取最后一个时间步的输出
        last_output = lstm_out[:, -1, :]

        # 全连接层预测未来7天
        output = self.fc(last_output)

        return output


def load_real_data_from_db():
    """从数据库加载真实训练数据"""
    print("=" * 60)
    print("从数据库加载真实数据...")
    print("=" * 60)

    df = generate_training_data()

    if df is None or df.empty:
        raise ValueError("无法从数据库获取数据，请检查数据库连接和表数据")

    print(f"\n成功加载 {len(df)} 条真实数据")
    print(f"材料数量: {df['material_id'].nunique()}")
    print(f"日期范围: {df['date'].min()} 到 {df['date'].max()}")

    return df


def prepare_data_from_dataframe(df, test_size=0.2):
    """从DataFrame准备训练和测试数据"""

    # 特征列
    feature_cols = [
        'stock_1d', 'consumption_3d', 'consumption_7d',
        'weekday', 'month', 'is_month_start',
        'active_projects', 'pending_apps', 'material_type', 'current_stock'
    ]

    # 标签列（未来7天库存）
    label_cols = [f'future_stock_d{i}' for i in range(1, 8)]

    # 提取特征和标签
    X = df[feature_cols].values
    y = df[label_cols].values

    print(f"\n特征形状: {X.shape}")
    print(f"标签形状: {y.shape}")

    # 标准化特征和标签
    scaler_X = StandardScaler()
    X_scaled = scaler_X.fit_transform(X)
    
    scaler_y = StandardScaler()
    y_scaled = scaler_y.fit_transform(y)

    # 划分训练集和测试集
    X_train, X_test, y_train, y_test = train_test_split(
        X_scaled, y_scaled, test_size=test_size, random_state=42
    )

    # 转换为PyTorch张量
    # 调整形状: (n_samples, seq_len=1, input_dim=10)
    X_train = torch.FloatTensor(X_train).unsqueeze(1)
    X_test = torch.FloatTensor(X_test).unsqueeze(1)
    y_train = torch.FloatTensor(y_train)
    y_test = torch.FloatTensor(y_test)

    print(f"训练集: {X_train.shape[0]} 样本")
    print(f"测试集: {X_test.shape[0]} 样本")

    return X_train, X_test, y_train, y_test, scaler_X, scaler_y


def train_model(model, X_train, y_train, X_test, y_test, epochs=100, batch_size=32, lr=0.001):
    """训练模型"""

    criterion = nn.MSELoss()
    optimizer = optim.Adam(model.parameters(), lr=lr)
    scheduler = optim.lr_scheduler.ReduceLROnPlateau(optimizer, patience=10, factor=0.5)

    n_samples = X_train.shape[0]
    n_batches = (n_samples + batch_size - 1) // batch_size

    print(f"\n开始训练...")
    print(f"训练样本数: {n_samples}")
    print(f"批次大小: {batch_size}")
    print(f"训练轮数: {epochs}")

    best_loss = float('inf')
    best_model_state = None

    for epoch in range(epochs):
        model.train()
        epoch_loss = 0

        # 随机打乱数据
        indices = torch.randperm(n_samples)
        X_train_shuffled = X_train[indices]
        y_train_shuffled = y_train[indices]

        for i in range(n_batches):
            start_idx = i * batch_size
            end_idx = min((i + 1) * batch_size, n_samples)

            batch_X = X_train_shuffled[start_idx:end_idx]
            batch_y = y_train_shuffled[start_idx:end_idx]

            # 前向传播
            outputs = model(batch_X)
            loss = criterion(outputs, batch_y)

            # 反向传播
            optimizer.zero_grad()
            loss.backward()
            optimizer.step()

            epoch_loss += loss.item()

        # 计算验证损失
        model.eval()
        with torch.no_grad():
            val_outputs = model(X_test)
            val_loss = criterion(val_outputs, y_test).item()

        scheduler.step(val_loss)

        # 保存最佳模型
        if val_loss < best_loss:
            best_loss = val_loss
            best_model_state = model.state_dict().copy()

        # 每10轮打印一次
        if (epoch + 1) % 10 == 0:
            avg_loss = epoch_loss / n_batches
            print(f"Epoch [{epoch+1}/{epochs}], Train Loss: {avg_loss:.4f}, Val Loss: {val_loss:.4f}")

    # 加载最佳模型
    if best_model_state is not None:
        model.load_state_dict(best_model_state)
        print(f"\n加载最佳模型，验证损失: {best_loss:.4f}")

    return model


def evaluate_model(model, X_test, y_test, scaler_y):
    """评估模型性能"""

    model.eval()
    with torch.no_grad():
        predictions_scaled = model(X_test)

        predictions_np = predictions_scaled.numpy()
        y_test_np = y_test.numpy()

        predictions_original = scaler_y.inverse_transform(predictions_np)
        y_test_original = scaler_y.inverse_transform(y_test_np)

        mse = nn.MSELoss()(torch.FloatTensor(predictions_original), torch.FloatTensor(y_test_original)).item()
        rmse = np.sqrt(mse)
        mae = np.mean(np.abs(predictions_original - y_test_original))

        mape_values = np.abs((predictions_original - y_test_original) / (np.abs(y_test_original) + 1e-8)) * 100
        mape = np.mean(mape_values)

    print(f"\n模型评估结果:")
    print(f"MSE: {mse:.2f}")
    print(f"RMSE: {rmse:.2f}")
    print(f"MAE: {mae:.2f}")
    print(f"MAPE: {mape:.2f}%")

    return {
        'mse': float(mse),
        'rmse': float(rmse),
        'mae': float(mae),
        'mape': float(mape)
    }


def export_model(model, output_path):
    """导出模型为TorchScript格式"""

    model.eval()

    # 创建示例输入
    example_input = torch.randn(1, 1, 10)

    # 使用tracing导出
    traced_model = torch.jit.trace(model, example_input)

    # 保存模型
    os.makedirs(os.path.dirname(output_path), exist_ok=True)
    traced_model.save(output_path)

    print(f"\n模型已导出到: {output_path}")

    # 验证导出的模型
    loaded_model = torch.jit.load(output_path)
    loaded_model.eval()

    with torch.no_grad():
        original_output = model(example_input)
        loaded_output = loaded_model(example_input)
        diff = torch.abs(original_output - loaded_output).max().item()

    print(f"模型验证通过，最大差异: {diff:.6f}")


def save_scaler(scaler, output_path):
    """保存标准化参数"""

    scaler_params = {
        'mean': scaler.mean_.tolist(),
        'scale': scaler.scale_.tolist()
    }

    os.makedirs(os.path.dirname(output_path), exist_ok=True)
    with open(output_path, 'w') as f:
        json.dump(scaler_params, f, indent=2)

    print(f"标准化参数已保存到: {output_path}")


def main():
    """主函数"""

    print("=" * 60)
    print("LSTM库存预测模型训练 - 使用真实数据库数据")
    print("=" * 60)

    df = load_real_data_from_db()

    X_train, X_test, y_train, y_test, scaler_X, scaler_y = prepare_data_from_dataframe(df, test_size=0.2)

    model = InventoryLSTM(
        input_dim=10,
        hidden_dim=64,
        num_layers=2,
        output_dim=7,
        dropout=0.2
    )

    print(f"\n模型结构:")
    print(model)
    print(f"\n模型参数量: {sum(p.numel() for p in model.parameters()):,}")

    model = train_model(
        model, X_train, y_train, X_test, y_test,
        epochs=100, batch_size=32, lr=0.001
    )

    metrics = evaluate_model(model, X_test, y_test, scaler_y)

    model_path = "../src/main/resources/model/lstm_inventory.pt"
    export_model(model, model_path)

    scaler_path = "../src/main/resources/model/scaler_params.json"
    save_scaler(scaler_X, scaler_path)

    scaler_y_path = "../src/main/resources/model/scaler_y_params.json"
    save_scaler(scaler_y, scaler_y_path)

    metrics_path = "../src/main/resources/model/metrics.json"
    with open(metrics_path, 'w') as f:
        json.dump(metrics, f, indent=2)
    print(f"评估指标已保存到: {metrics_path}")

    print("\n" + "=" * 60)
    print("训练完成! 模型已使用真实数据库数据训练")
    print("=" * 60)


if __name__ == "__main__":
    main()
