# 3D打印材料管理系统实体关系图 (ER图)

## 实体定义

### 1. 用户实体 (User)
```
┌─────────────────────────┐
│        用户 (User)        │
├─────────────────────────┤
│ id (PK)                 │
│ username                │
│ password                │
│ email                   │
│ phone                   │
│ role                    │
│ status                  │
│ create_time             │
│ update_time             │
└─────────────────────────┘
```

### 2. 材料实体 (Material)
```
┌─────────────────────────┐
│       材料 (Material)     │
├─────────────────────────┤
│ id (PK)                 │
│ name                    │
│ type                    │
│ brand                   │
│ color                   │
│ weight                  │
│ melting_point           │
│ diameter                │
│ unit_price              │
│ batch_number            │
│ production_date         │
│ expiry_date             │
│ supplier_id (FK)        │
│ create_time             │
│ update_time             │
└─────────────────────────┘
```

### 3. 供应商实体 (Supplier)
```
┌─────────────────────────┐
│      供应商 (Supplier)    │
├─────────────────────────┤
│ id (PK)                 │
│ name                    │
│ contact_person          │
│ phone                   │
│ email                   │
│ address                 │
│ description             │
│ create_time             │
│ update_time             │
└─────────────────────────┘
```

### 4. 库存实体 (Inventory)
```
┌─────────────────────────┐
│       库存 (Inventory)    │
├─────────────────────────┤
│ id (PK)                 │
│ material_id (FK)        │
│ project_name            │
│ quantity                │
│ unit                    │
│ operator                │
│ remarks                 │
│ create_time             │
│ update_time             │
└─────────────────────────┘
```

### 5. 项目实体 (Project)
```
┌─────────────────────────┐
│       项目 (Project)     │
├─────────────────────────┤
│ id (PK)                 │
│ name                    │
│ description             │
│ start_date              │
│ end_date                │
│ status                  │
│ create_time             │
│ update_time             │
└─────────────────────────┘
```

### 6. 操作日志实体 (OperationLog)
```
┌─────────────────────────┐
│    操作日志 (OperationLog) │
├─────────────────────────┤
│ id (PK)                 │
│ user_id (FK)            │
│ operation               │
│ content                 │
│ ip_address              │
│ create_time             │
└─────────────────────────┘
```

### 7. 预警设置实体 (WarningSetting)
```
┌─────────────────────────┐
│    预警设置 (WarningSetting)│
├─────────────────────────┤
│ id (PK)                 │
│ warning_type            │
│ threshold_value         │
│ description             │
│ enabled                 │
│ create_time             │
│ update_time             │
└─────────────────────────┘
```

### 8. 系统配置实体 (SysConfig)
```
┌─────────────────────────┐
│    系统配置 (SysConfig)   │
├─────────────────────────┤
│ id (PK)                 │
│ config_key              │
│ config_value            │
│ description             │
│ create_time             │
│ update_time             │
└─────────────────────────┘
```

## 实体关系定义

### 关系1: 用户 (User) → 操作日志 (OperationLog)
- **关系名称**: Creates
- **基数**: 一对多 (1:N)
- **描述**: 一个用户可以创建多条操作日志
- **外键**: OperationLog.user_id → User.id

```
User ||──o{ OperationLog : creates
```

### 关系2: 供应商 (Supplier) → 材料 (Material)
- **关系名称**: Supplies
- **基数**: 一对多 (1:N)
- **描述**: 一个供应商可以供应多种材料
- **外键**: Material.supplier_id → Supplier.id

```
Supplier ||──o{ Material : supplies
```

### 关系3: 材料 (Material) → 库存 (Inventory)
- **关系名称**: Has
- **基数**: 一对多 (1:N)
- **描述**: 一种材料可以有多条库存记录
- **外键**: Inventory.material_id → Material.id

```
Material ||──o{ Inventory : has
```

## 完整ER图结构

```
                           ┌─────────────┐
                    ┌─────│  供应商     │
                    │     └─────────────┘
                    │           │
                    │           │ supplies
                    │           ▼
┌─────────────┐     │    ┌─────────────┐     ┌─────────────┐
│    用户     │     │    │    材料     │─────│    库存     │
└─────────────┘     │    └─────────────┘     └─────────────┘
        │           │           │                   │
        │ creates   │           │ has               │ belongs to
        ▼           │           ▼                   ▼
┌─────────────┐     │    ┌─────────────┐     ┌─────────────┐
│  操作日志   │     │    │  操作日志   │     │    项目     │
└─────────────┘     │    └─────────────┘     └─────────────┘
                    │
                    │    ┌─────────────┐
                    └────│  预警设置   │
                         └─────────────┘
                         
                         ┌─────────────┐
                         │  系统配置   │
                         └─────────────┘
```

## 关系说明

1. **用户** 和 **操作日志**: 一个用户可以产生多条操作日志 (1:N)
2. **供应商** 和 **材料**: 一个供应商可以供应多种材料 (1:N)
3. **材料** 和 **库存**: 一种材料可以有多条库存记录 (1:N)
4. **库存** 和 **项目**: 库存记录可以关联到特定项目 (N:1)
5. **预警设置** 和 **系统配置**: 独立配置表，用于系统参数管理

## 主要业务流程涉及的实体关系

### 材料管理流程
```
Supplier (供应) → Material (管理) → Inventory (存储)
```

### 用户操作流程
```
User (操作) → Inventory/Supplier/Material (业务实体) → OperationLog (记录)
```

### 预警流程
```
Material/Inventory (触发条件) → WarningSetting (预警规则) → 预警通知
```