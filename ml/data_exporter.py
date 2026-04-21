"""
数据导出模块
从MySQL数据库导出库存数据用于LSTM训练
"""

import pymysql
import pandas as pd
import numpy as np
from datetime import datetime, timedelta
import json


def connect_db():
    """连接数据库"""
    import os
    return pymysql.connect(
        host=os.environ.get('DB_HOST', 'localhost'),
        port=int(os.environ.get('DB_PORT', '3306')),
        user=os.environ.get('DB_USER', 'root'),
        password=os.environ.get('DB_PASSWORD', '123456'),
        database=os.environ.get('DB_NAME', 'bamboohub'),
        charset='utf8mb4'
    )


def fetch_inventory_records(conn, days=90):
    """获取最近N天的库存记录"""
    query = f"""
    SELECT 
        ir.id,
        ir.material_id,
        ir.quantity,
        ir.type,
        ir.create_time,
        m.name as material_name,
        m.type as material_type
    FROM inventory_record ir
    LEFT JOIN material m ON ir.material_id = m.id
    ORDER BY ir.material_id, ir.create_time
    """
    return pd.read_sql(query, conn)


def fetch_applications(conn, days=90):
    """获取最近N天的申请记录"""
    query = f"""
    SELECT 
        material_id,
        project_id,
        quantity,
        status,
        create_time
    FROM material_application
    ORDER BY material_id, create_time
    """
    return pd.read_sql(query, conn)


def fetch_projects(conn):
    """获取项目信息"""
    query = """
    SELECT 
        id,
        status,
        start_date,
        end_date
    FROM project
    """
    return pd.read_sql(query, conn)


def calculate_daily_stock(records_df, material_id, target_date):
    """计算某材料在某日期的库存量"""
    material_records = records_df[records_df['material_id'] == material_id]
    material_records = material_records[material_records['create_time'] <= target_date]
    
    stock = 0
    for _, record in material_records.iterrows():
        quantity = float(record['quantity'])
        if record['type'] in ['purchase', 'return_in']:
            stock += quantity
        elif record['type'] in ['consume', 'scrap']:
            stock -= quantity
    return max(0, stock)


def calculate_consumption(records_df, material_id, start_date, end_date):
    """计算某时间段内的消耗量"""
    material_records = records_df[
        (records_df['material_id'] == material_id) &
        (records_df['create_time'] >= start_date) &
        (records_df['create_time'] <= end_date) &
        (records_df['type'].isin(['consume', 'scrap']))
    ]
    return material_records['quantity'].sum()


def get_active_projects(applications_df, projects_df, material_id, target_date):
    """获取某材料关联的活跃项目数"""
    # 获取该材料的所有申请
    material_apps = applications_df[
        (applications_df['material_id'] == material_id) &
        (applications_df['create_time'] <= target_date)
    ]
    
    # 统计活跃项目
    active_count = 0
    for project_id in material_apps['project_id'].unique():
        if pd.isna(project_id):
            continue
        project = projects_df[projects_df['id'] == project_id]
        if not project.empty and project.iloc[0]['status'] == 'in_progress':
            active_count += 1
    
    return active_count


def get_pending_applications(applications_df, material_id, target_date):
    """获取某材料的待审批申请数"""
    pending = applications_df[
        (applications_df['material_id'] == material_id) &
        (applications_df['status'] == 'pending') &
        (applications_df['create_time'] <= target_date)
    ]
    return len(pending)


def get_material_type_code(material_type):
    """获取材料类型编码"""
    type_mapping = {
        'PLA': 1,
        'ABS': 2,
        'PETG': 3,
        'TPU': 4,
        'NYLON': 5,
        'PC': 6
    }
    return type_mapping.get(str(material_type).upper(), 0)


def generate_training_data():
    """生成训练数据集"""
    print("开始导出数据...")
    
    conn = connect_db()
    
    try:
        # 获取数据
        print("获取库存记录...")
        records_df = fetch_inventory_records(conn, days=90)
        print(f"  查询到 {len(records_df)} 条库存记录")
        
        if not records_df.empty:
            print(f"  时间范围: {records_df['create_time'].min()} 到 {records_df['create_time'].max()}")
            print(f"  材料ID列表: {records_df['material_id'].unique()}")
        
        print("获取申请记录...")
        applications_df = fetch_applications(conn, days=90)
        print(f"  查询到 {len(applications_df)} 条申请记录")
        
        print("获取项目信息...")
        projects_df = fetch_projects(conn)
        print(f"  查询到 {len(projects_df)} 个项目")
        
        if records_df.empty:
            print("警告：没有库存记录，使用模拟数据")
            return generate_mock_data()
        
        # 处理日期
        records_df['create_time'] = pd.to_datetime(records_df['create_time'])
        if not applications_df.empty:
            applications_df['create_time'] = pd.to_datetime(applications_df['create_time'])
        
        # 获取所有材料和日期
        materials = records_df['material_id'].unique()
        min_date = records_df['create_time'].min()
        end_date = records_df['create_time'].max()
        # 使用所有可用数据，而不是只取最近60天
        start_date = min_date
        
        print(f"材料数量: {len(materials)}")
        print(f"数据时间范围: {start_date.date()} 到 {end_date.date()}")
        
        # 生成训练样本
        training_data = []
        
        for material_id in materials:
            material_records = records_df[records_df['material_id'] == material_id]
            
            # 遍历每一天
            current_date = start_date
            while current_date <= end_date - timedelta(days=7):  # 确保有未来7天数据
                try:
                    # 特征1: 前1天库存
                    stock_1d = calculate_daily_stock(records_df, material_id, current_date - timedelta(days=1))
                    
                    # 特征2: 前3天平均消耗
                    consumption_3d = calculate_consumption(
                        records_df, material_id,
                        current_date - timedelta(days=3),
                        current_date
                    ) / 3.0
                    
                    # 特征3: 前7天平均消耗
                    consumption_7d = calculate_consumption(
                        records_df, material_id,
                        current_date - timedelta(days=7),
                        current_date
                    ) / 7.0
                    
                    # 特征4-6: 时间特征
                    weekday = current_date.weekday()
                    month = current_date.month
                    is_month_start = 1 if current_date.day <= 5 else 0
                    
                    # 特征7: 活跃项目数
                    active_projects = get_active_projects(applications_df, projects_df, material_id, current_date)
                    
                    # 特征8: 待审批申请数
                    pending_apps = get_pending_applications(applications_df, material_id, current_date)
                    
                    # 特征9: 材料类型
                    material_info = records_df[records_df['material_id'] == material_id].iloc[0]
                    material_type = get_material_type_code(material_info['material_type'])
                    
                    # 特征10: 当前库存
                    current_stock = calculate_daily_stock(records_df, material_id, current_date)
                    
                    # 标签: 未来7天库存
                    future_stocks = []
                    for i in range(1, 8):
                        future_date = current_date + timedelta(days=i)
                        future_stock = calculate_daily_stock(records_df, material_id, future_date)
                        future_stocks.append(future_stock)
                    
                    # 构建样本
                    sample = {
                        'date': current_date.strftime('%Y-%m-%d'),
                        'material_id': material_id,
                        'stock_1d': stock_1d,
                        'consumption_3d': consumption_3d,
                        'consumption_7d': consumption_7d,
                        'weekday': weekday,
                        'month': month,
                        'is_month_start': is_month_start,
                        'active_projects': active_projects,
                        'pending_apps': pending_apps,
                        'material_type': material_type,
                        'current_stock': current_stock,
                    }
                    
                    # 添加未来7天库存作为标签
                    for i, fs in enumerate(future_stocks, 1):
                        sample[f'future_stock_d{i}'] = fs
                    
                    training_data.append(sample)
                    
                except Exception as e:
                    print(f"处理日期 {current_date} 时出错: {e}")
                
                current_date += timedelta(days=1)
        
        # 创建DataFrame
        df = pd.DataFrame(training_data)
        
        print(f"生成训练样本数: {len(df)}")
        
        # 不再补充模拟数据，只使用真实数据
        # if len(df) < 100:
        #     print("警告：样本数不足，补充模拟数据")
        #     mock_df = generate_mock_data()
        #     df = pd.concat([df, mock_df], ignore_index=True)
        
        # 保存数据
        output_path = 'training_data.csv'
        df.to_csv(output_path, index=False)
        print(f"训练数据已保存到: {output_path}")
        
        # 保存数据统计信息
        stats = {
            'total_samples': len(df),
            'materials': len(df['material_id'].unique()),
            'date_range': {
                'start': df['date'].min(),
                'end': df['date'].max()
            },
            'feature_columns': [
                'stock_1d', 'consumption_3d', 'consumption_7d',
                'weekday', 'month', 'is_month_start',
                'active_projects', 'pending_apps', 'material_type', 'current_stock'
            ],
            'label_columns': [f'future_stock_d{i}' for i in range(1, 8)]
        }
        
        with open('data_stats.json', 'w') as f:
            json.dump(stats, f, indent=2)
        print("数据统计已保存到: data_stats.json")
        
        return df
        
    finally:
        conn.close()


def generate_mock_data(n_samples=1000):
    """生成模拟训练数据"""
    print(f"生成 {n_samples} 条模拟数据...")
    
    np.random.seed(42)
    data = []
    
    for _ in range(n_samples):
        # 基础特征
        stock_1d = np.random.uniform(100, 400)
        consumption_3d = np.random.uniform(5, 25)
        consumption_7d = np.random.uniform(5, 25)
        weekday = np.random.randint(0, 7)
        month = np.random.randint(1, 13)
        is_month_start = np.random.choice([0, 1], p=[0.8, 0.2])
        active_projects = np.random.randint(0, 9)
        pending_apps = np.random.randint(0, 6)
        material_type = np.random.randint(0, 7)
        current_stock = stock_1d + np.random.normal(0, 10)
        
        # 生成未来7天库存（基于消耗趋势）
        avg_consumption = (consumption_3d + consumption_7d) / 2
        future_stocks = []
        for day in range(1, 8):
            daily_consumption = avg_consumption * (1 + np.random.normal(0, 0.1))
            future_stock = max(0, current_stock - daily_consumption * day)
            future_stocks.append(future_stock)
        
        sample = {
            'date': '2026-01-01',
            'material_id': np.random.randint(1, 10),
            'stock_1d': stock_1d,
            'consumption_3d': consumption_3d,
            'consumption_7d': consumption_7d,
            'weekday': weekday,
            'month': month,
            'is_month_start': is_month_start,
            'active_projects': active_projects,
            'pending_apps': pending_apps,
            'material_type': material_type,
            'current_stock': current_stock,
        }
        
        for i, fs in enumerate(future_stocks, 1):
            sample[f'future_stock_d{i}'] = fs
        
        data.append(sample)
    
    return pd.DataFrame(data)


if __name__ == '__main__':
    try:
        df = generate_training_data()
        print("\n数据导出完成!")
        print(f"样本数: {len(df)}")
        print(f"特征数: 10")
        print(f"预测天数: 7")
    except Exception as e:
        print(f"导出失败: {e}")
        import traceback
        traceback.print_exc()
        print("使用模拟数据...")
        df = generate_mock_data(2000)
        df.to_csv('training_data.csv', index=False)
        print("模拟数据已保存到: training_data.csv")
