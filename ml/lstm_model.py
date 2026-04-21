"""
LSTM库存预测模型
真正的深度学习神经网络
"""

import torch
import torch.nn as nn
import torch.optim as optim
from torch.utils.data import Dataset, DataLoader
import numpy as np
import pandas as pd
from sklearn.preprocessing import StandardScaler
from sklearn.model_selection import train_test_split
import json
import os


class InventoryDataset(Dataset):
    """库存数据集"""
    
    def __init__(self, X, y):
        self.X = torch.FloatTensor(X)
        self.y = torch.FloatTensor(y)
    
    def __len__(self):
        return len(self.X)
    
    def __getitem__(self, idx):
        return self.X[idx], self.y[idx]


class InventoryLSTM(nn.Module):
    """
    LSTM库存预测模型
    输入: 10维特征
    输出: 未来7天库存预测
    """
    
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
        
        # 批归一化
        self.batch_norm = nn.BatchNorm1d(hidden_dim)
        
        # 全连接层
        self.fc = nn.Sequential(
            nn.Linear(hidden_dim, 32),
            nn.ReLU(),
            nn.Dropout(dropout),
            nn.Linear(32, 16),
            nn.ReLU(),
            nn.Linear(16, output_dim)
        )
        
        # 初始化权重
        self._init_weights()
    
    def _init_weights(self):
        """初始化权重"""
        for name, param in self.lstm.named_parameters():
            if 'weight_ih' in name:
                nn.init.xavier_uniform_(param)
            elif 'weight_hh' in name:
                nn.init.orthogonal_(param)
            elif 'bias' in name:
                nn.init.zeros_(param)
        
        for module in self.fc:
            if isinstance(module, nn.Linear):
                nn.init.xavier_uniform_(module.weight)
                nn.init.zeros_(module.bias)
    
    def forward(self, x):
        """
        前向传播
        x: [batch_size, seq_len, input_dim]
        output: [batch_size, output_dim]
        """
        # LSTM输出
        lstm_out, (hidden, cell) = self.lstm(x)
        
        # 取最后一个时间步的隐藏状态
        last_hidden = lstm_out[:, -1, :]  # [batch_size, hidden_dim]
        
        # 批归一化
        last_hidden = self.batch_norm(last_hidden)
        
        # 全连接层
        output = self.fc(last_hidden)  # [batch_size, output_dim]
        
        # 确保输出非负（库存不能为负）
        output = torch.relu(output)
        
        return output


class LSTMTrainer:
    """LSTM训练器"""
    
    def __init__(self, model, device='cpu'):
        self.model = model.to(device)
        self.device = device
        self.train_losses = []
        self.val_losses = []
    
    def train(self, train_loader, val_loader, epochs=100, lr=0.001, patience=15):
        """训练模型"""
        
        criterion = nn.MSELoss()
        optimizer = optim.Adam(self.model.parameters(), lr=lr, weight_decay=1e-5)
        scheduler = optim.lr_scheduler.ReduceLROnPlateau(
            optimizer, mode='min', factor=0.5, patience=5
        )
        
        best_val_loss = float('inf')
        best_model_state = None
        patience_counter = 0
        
        print(f"\n开始训练...")
        print(f"设备: {self.device}")
        print(f"训练轮数: {epochs}")
        print(f"学习率: {lr}")
        
        for epoch in range(epochs):
            # 训练阶段
            self.model.train()
            train_loss = 0.0
            
            for batch_X, batch_y in train_loader:
                batch_X = batch_X.to(self.device)
                batch_y = batch_y.to(self.device)
                
                # 前向传播
                outputs = self.model(batch_X)
                loss = criterion(outputs, batch_y)
                
                # 反向传播
                optimizer.zero_grad()
                loss.backward()
                
                # 梯度裁剪
                torch.nn.utils.clip_grad_norm_(self.model.parameters(), max_norm=1.0)
                
                optimizer.step()
                
                train_loss += loss.item()
            
            avg_train_loss = train_loss / len(train_loader)
            self.train_losses.append(avg_train_loss)
            
            # 验证阶段
            self.model.eval()
            val_loss = 0.0
            
            with torch.no_grad():
                for batch_X, batch_y in val_loader:
                    batch_X = batch_X.to(self.device)
                    batch_y = batch_y.to(self.device)
                    
                    outputs = self.model(batch_X)
                    loss = criterion(outputs, batch_y)
                    val_loss += loss.item()
            
            avg_val_loss = val_loss / len(val_loader)
            self.val_losses.append(avg_val_loss)
            
            # 学习率调整
            scheduler.step(avg_val_loss)
            
            # 保存最佳模型
            if avg_val_loss < best_val_loss:
                best_val_loss = avg_val_loss
                best_model_state = self.model.state_dict().copy()
                patience_counter = 0
            else:
                patience_counter += 1
            
            # 打印进度
            if (epoch + 1) % 10 == 0 or epoch == 0:
                print(f"Epoch [{epoch+1}/{epochs}] - "
                      f"Train Loss: {avg_train_loss:.4f}, "
                      f"Val Loss: {avg_val_loss:.4f}, "
                      f"Best: {best_val_loss:.4f}")
            
            # 早停
            if patience_counter >= patience:
                print(f"\n早停触发！验证损失连续{patience}轮未改善")
                break
        
        # 加载最佳模型
        if best_model_state is not None:
            self.model.load_state_dict(best_model_state)
            print(f"\n加载最佳模型，验证损失: {best_val_loss:.4f}")
        
        return best_val_loss
    
    def evaluate(self, test_loader):
        """评估模型"""
        self.model.eval()
        
        all_predictions = []
        all_targets = []
        
        with torch.no_grad():
            for batch_X, batch_y in test_loader:
                batch_X = batch_X.to(self.device)
                outputs = self.model(batch_X)
                
                all_predictions.append(outputs.cpu().numpy())
                all_targets.append(batch_y.numpy())
        
        predictions = np.concatenate(all_predictions, axis=0)
        targets = np.concatenate(all_targets, axis=0)
        
        # 计算指标
        mse = np.mean((predictions - targets) ** 2)
        rmse = np.sqrt(mse)
        mae = np.mean(np.abs(predictions - targets))
        mape = np.mean(np.abs((predictions - targets) / (targets + 1e-8))) * 100
        
        # 计算R²
        ss_res = np.sum((targets - predictions) ** 2)
        ss_tot = np.sum((targets - np.mean(targets)) ** 2)
        r2 = 1 - (ss_res / ss_tot) if ss_tot != 0 else 0
        
        metrics = {
            'mse': float(mse),
            'rmse': float(rmse),
            'mae': float(mae),
            'mape': float(mape),
            'r2': float(r2)
        }
        
        return metrics, predictions, targets
    
    def export_model(self, output_path, example_input):
        """导出模型为TorchScript"""
        self.model.eval()
        
        # 使用tracing导出
        traced_model = torch.jit.trace(self.model, example_input.to(self.device))
        
        # 保存模型
        os.makedirs(os.path.dirname(output_path), exist_ok=True)
        traced_model.save(output_path)
        
        print(f"\n模型已导出到: {output_path}")
        
        # 验证导出的模型
        loaded_model = torch.jit.load(output_path)
        loaded_model.eval()
        
        with torch.no_grad():
            original_output = self.model(example_input.to(self.device))
            loaded_output = loaded_model(example_input)
            diff = torch.abs(original_output.cpu() - loaded_output.cpu()).max().item()
        
        print(f"模型验证通过，最大差异: {diff:.6f}")
        
        return traced_model


def prepare_data(csv_path='training_data.csv', test_size=0.2, val_size=0.1):
    """准备训练数据"""
    
    print(f"加载数据: {csv_path}")
    df = pd.read_csv(csv_path)
    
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
    
    print(f"特征形状: {X.shape}")
    print(f"标签形状: {y.shape}")
    
    # 标准化特征
    scaler_X = StandardScaler()
    X_scaled = scaler_X.fit_transform(X)
    
    # 标准化标签
    scaler_y = StandardScaler()
    y_scaled = scaler_y.fit_transform(y)
    
    # 调整形状为LSTM输入: [samples, seq_len, features]
    X_scaled = X_scaled.reshape(X_scaled.shape[0], 1, X_scaled.shape[1])
    
    # 划分数据集
    X_train, X_temp, y_train, y_temp = train_test_split(
        X_scaled, y_scaled, test_size=test_size + val_size, random_state=42
    )
    X_val, X_test, y_val, y_test = train_test_split(
        X_temp, y_temp, test_size=test_size / (test_size + val_size), random_state=42
    )
    
    print(f"训练集: {X_train.shape[0]} 样本")
    print(f"验证集: {X_val.shape[0]} 样本")
    print(f"测试集: {X_test.shape[0]} 样本")
    
    # 创建数据加载器
    train_dataset = InventoryDataset(X_train, y_train)
    val_dataset = InventoryDataset(X_val, y_val)
    test_dataset = InventoryDataset(X_test, y_test)
    
    train_loader = DataLoader(train_dataset, batch_size=32, shuffle=True)
    val_loader = DataLoader(val_dataset, batch_size=32, shuffle=False)
    test_loader = DataLoader(test_dataset, batch_size=32, shuffle=False)
    
    return (train_loader, val_loader, test_loader, 
            scaler_X, scaler_y, X_train.shape[2])


def save_scalers(scaler_X, scaler_y, output_dir='../src/main/resources/model'):
    """保存标准化器参数"""
    os.makedirs(output_dir, exist_ok=True)
    
    # 保存X标准化器
    scaler_X_params = {
        'mean': scaler_X.mean_.tolist(),
        'scale': scaler_X.scale_.tolist()
    }
    
    # 保存y标准化器
    scaler_y_params = {
        'mean': scaler_y.mean_.tolist(),
        'scale': scaler_y.scale_.tolist()
    }
    
    scalers = {
        'X': scaler_X_params,
        'y': scaler_y_params
    }
    
    with open(f'{output_dir}/scaler_params.json', 'w') as f:
        json.dump(scalers, f, indent=2)
    
    print(f"标准化参数已保存到: {output_dir}/scaler_params.json")


if __name__ == '__main__':
    # 设置随机种子
    torch.manual_seed(42)
    np.random.seed(42)
    
    # 检查GPU
    device = 'cuda' if torch.cuda.is_available() else 'cpu'
    print(f"使用设备: {device}")
    
    # 准备数据
    train_loader, val_loader, test_loader, scaler_X, scaler_y, input_dim = prepare_data()
    
    # 创建模型
    model = InventoryLSTM(
        input_dim=input_dim,
        hidden_dim=64,
        num_layers=2,
        output_dim=7,
        dropout=0.2
    )
    
    print(f"\n模型结构:")
    print(model)
    print(f"\n模型参数量: {sum(p.numel() for p in model.parameters()):,}")
    
    # 创建训练器
    trainer = LSTMTrainer(model, device=device)
    
    # 训练模型
    best_val_loss = trainer.train(
        train_loader, val_loader,
        epochs=100,
        lr=0.001,
        patience=15
    )
    
    # 评估模型
    print("\n" + "="*60)
    print("模型评估")
    print("="*60)
    
    metrics, predictions, targets = trainer.evaluate(test_loader)
    
    print(f"MSE: {metrics['mse']:.2f}")
    print(f"RMSE: {metrics['rmse']:.2f}")
    print(f"MAE: {metrics['mae']:.2f}")
    print(f"MAPE: {metrics['mape']:.2f}%")
    print(f"R²: {metrics['r2']:.4f}")
    
    # 导出模型
    print("\n" + "="*60)
    print("导出模型")
    print("="*60)
    
    example_input = torch.randn(1, 1, input_dim)
    model_path = '../src/main/resources/model/lstm_inventory.pt'
    trainer.export_model(model_path, example_input)
    
    # 保存标准化器
    save_scalers(scaler_X, scaler_y)
    
    # 保存评估指标
    with open('../src/main/resources/model/metrics.json', 'w') as f:
        json.dump(metrics, f, indent=2)
    print("评估指标已保存")
    
    print("\n" + "="*60)
    print("训练完成!")
    print("="*60)
