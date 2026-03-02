# BambooHub 后端API文档

## 项目概述

BambooHub是一个材料管理系统，提供用户管理、材料管理、项目管理、供应商管理、库存记录和申请管理等功能。本文档详细描述了系统后端提供的所有API接口。

## API基础信息

- **基础URL**: `/api`
- **请求方式**: GET, POST, PUT, DELETE
- **响应格式**: JSON
- **认证方式**: 暂时未启用JWT认证，所有接口均可直接访问

## 响应格式说明

所有API接口返回的响应格式统一为：

```json
{
  "code": 200, // 状态码，200表示成功，其他表示失败
  "msg": "success", // 响应消息
  "data": {...}, // 响应数据
  "count": 10 // 分页时的总记录数
}
```

## 错误码说明

| 错误码 | 说明 |
|-------|------|
| 200 | 操作成功 |
| 404 | 资源不存在 |
| 500 | 操作失败 |

## 模块API详细说明

### 1. 用户管理模块

#### 1.1 分页查询用户列表
- **接口地址**: `/api/user/list`
- **请求方式**: GET
- **参数说明**:
  - `page`: 页码，默认1
  - `limit`: 每页条数，默认10
  - `username`: 用户名模糊查询（可选）
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "success",
    "data": [
      {
        "id": 1,
        "username": "admin",
        "realName": "管理员",
        "email": "admin@example.com",
        "phone": "13800138000",
        "role": "admin",
        "created_at": "2024-01-01T00:00:00",
        "updated_at": "2024-01-01T00:00:00",
        "deleted": 0
      }
    ],
    "count": 1
  }
  ```

#### 1.2 获取用户详情
- **接口地址**: `/api/user/{id}`
- **请求方式**: GET
- **参数说明**:
  - `id`: 用户ID
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "success",
    "data": {
      "id": 1,
      "username": "admin",
      "realName": "管理员",
      "email": "admin@example.com",
      "phone": "13800138000",
      "role": "admin",
      "created_at": "2024-01-01T00:00:00",
      "updated_at": "2024-01-01T00:00:00",
      "deleted": 0
    }
  }
  ```

#### 1.3 添加用户
- **接口地址**: `/api/user/add`
- **请求方式**: POST
- **请求体**:
  ```json
  {
    "username": "user1",
    "password": "123456",
    "realName": "用户1",
    "email": "user1@example.com",
    "phone": "13800138001"
  }
  ```
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "添加成功"
  }
  ```

#### 1.4 用户注册
- **接口地址**: `/api/user/register`
- **请求方式**: POST
- **请求体**:
  ```json
  {
    "username": "user2",
    "password": "123456",
    "realName": "用户2",
    "email": "user2@example.com",
    "phone": "13800138002"
  }
  ```
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "注册成功"
  }
  ```

#### 1.5 更新用户
- **接口地址**: `/api/user/update`
- **请求方式**: PUT
- **请求体**:
  ```json
  {
    "id": 1,
    "realName": "管理员",
    "email": "admin@example.com",
    "phone": "13800138000",
    "currentPassword": "123456",
    "newPassword": "654321"
  }
  ```
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "更新成功"
  }
  ```

#### 1.6 删除用户
- **接口地址**: `/api/user/delete/{id}`
- **请求方式**: DELETE
- **参数说明**:
  - `id`: 用户ID
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "删除成功"
  }
  ```

#### 1.7 用户登录
- **接口地址**: `/api/user/login`
- **请求方式**: POST
- **请求体**:
  ```json
  {
    "username": "admin",
    "password": "123456",
    "captcha": "1234"
  }
  ```
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "登录成功",
    "data": {
      "id": 1,
      "username": "admin",
      "realName": "管理员",
      "email": "admin@example.com",
      "phone": "13800138000",
      "role": "admin",
      "created_at": "2024-01-01T00:00:00",
      "updated_at": "2024-01-01T00:00:00",
      "deleted": 0
    }
  }
  ```

#### 1.8 提交密码重置申请
- **接口地址**: `/api/user/reset-password/request`
- **请求方式**: POST
- **请求体**:
  ```json
  {
    "username": "user1",
    "email": "user1@example.com",
    "phone": "13800138001"
  }
  ```
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "密码重置申请已提交，请等待管理员审批"
  }
  ```

#### 1.9 获取待审批的密码重置申请列表
- **接口地址**: `/api/user/reset-password/pending`
- **请求方式**: GET
- **参数说明**:
  - `page`: 页码，默认1
  - `limit`: 每页条数，默认10
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "success",
    "data": [
      {
        "id": 1,
        "userId": 2,
        "username": "user1",
        "email": "user1@example.com",
        "phone": "13800138001",
        "status": "pending",
        "createTime": "2024-01-01T00:00:00",
        "processedTime": null,
        "processedBy": null
      }
    ],
    "count": 1
  }
  ```

#### 1.10 管理员审批密码重置申请 - 批准
- **接口地址**: `/api/user/reset-password/approve/{requestId}`
- **请求方式**: POST
- **参数说明**:
  - `requestId`: 申请ID
- **请求体**:
  ```json
  {
    "approverId": 1
  }
  ```
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "密码重置成功，新密码为 123456"
  }
  ```

#### 1.11 管理员审批密码重置申请 - 拒绝
- **接口地址**: `/api/user/reset-password/reject/{requestId}`
- **请求方式**: POST
- **参数说明**:
  - `requestId`: 申请ID
- **请求体**:
  ```json
  {
    "approverId": 1
  }
  ```
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "申请已拒绝"
  }
  ```

### 2. 申请管理模块

#### 2.1 分页查询申请列表（管理员）
- **接口地址**: `/api/application/list`
- **请求方式**: GET
- **参数说明**:
  - `page`: 页码，默认1
  - `limit`: 每页条数，默认10
  - `applicant`: 申请人模糊查询（可选）
  - `status`: 状态查询（可选）
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "success",
    "data": [
      {
        "id": 1,
        "materialName": "材料-1",
        "applicant": "1",
        "projectName": "项目-1",
        "quantity": 10,
        "unit": "个",
        "status": "待审批",
        "reason": "项目需要",
        "comment": null,
        "createTime": "2024-01-01T00:00:00"
      }
    ],
    "count": 1
  }
  ```

#### 2.2 分页查询我的申请列表（普通用户）
- **接口地址**: `/api/application/my-list`
- **请求方式**: GET
- **参数说明**:
  - `page`: 页码，默认1
  - `limit`: 每页条数，默认10
  - `materialName`: 材料名称模糊查询（可选）
  - `status`: 状态查询（可选）
- **请求头**:
  - `Authorization`: Bearer {userId}
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "success",
    "data": [
      {
        "id": 1,
        "materialName": "材料-1",
        "applicant": "1",
        "projectName": "项目-1",
        "quantity": 10,
        "unit": "个",
        "status": "待审批",
        "reason": "项目需要",
        "comment": null,
        "createTime": "2024-01-01T00:00:00"
      }
    ],
    "count": 1
  }
  ```

#### 2.3 提交申请
- **接口地址**: `/api/application/add`
- **请求方式**: POST
- **请求头**:
  - `Authorization`: Bearer {userId}
- **请求体**:
  ```json
  {
    "materialId": 1,
    "projectId": 1,
    "quantity": 10,
    "unit": "个",
    "reason": "项目需要"
  }
  ```
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "申请提交成功"
  }
  ```

#### 2.4 审批申请
- **接口地址**: `/api/application/approve`
- **请求方式**: PUT
- **请求体**:
  ```json
  {
    "id": 1,
    "status": "已批准",
    "remark": "批准申请"
  }
  ```
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "审批成功"
  }
  ```

### 3. 材料管理模块

#### 3.1 分页查询材料列表
- **接口地址**: `/api/material/list`
- **请求方式**: GET
- **参数说明**:
  - `page`: 页码，默认1
  - `limit`: 每页条数，默认10
  - `name`: 材料名称模糊查询（可选）
  - `type`: 材料类型查询（可选）
  - `brand`: 品牌查询（可选）
  - `batchNumber`: 批次号查询（可选）
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "success",
    "data": [
      {
        "id": 1,
        "name": "材料1",
        "type": "类型1",
        "brand": "品牌1",
        "specification": "规格1",
        "unit": "个",
        "batchNumber": "20240101",
        "supplier": "供应商1",
        "warehouseLocation": "A1-01",
        "safetyStock": 10,
        "currentStock": 100,
        "status": "正常",
        "createTime": "2024-01-01T00:00:00",
        "updateTime": "2024-01-01T00:00:00",
        "deleted": 0
      }
    ],
    "count": 1
  }
  ```

#### 3.2 根据ID获取材料详情
- **接口地址**: `/api/material/{id}`
- **请求方式**: GET
- **参数说明**:
  - `id`: 材料ID
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "success",
    "data": {
      "id": 1,
      "name": "材料1",
      "type": "类型1",
      "brand": "品牌1",
      "specification": "规格1",
      "unit": "个",
      "batchNumber": "20240101",
      "supplier": "供应商1",
      "warehouseLocation": "A1-01",
      "safetyStock": 10,
      "currentStock": 100,
      "status": "正常",
      "createTime": "2024-01-01T00:00:00",
      "updateTime": "2024-01-01T00:00:00",
      "deleted": 0
    }
  }
  ```

#### 3.3 获取材料类型列表
- **接口地址**: `/api/material/types`
- **请求方式**: GET
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "success",
    "data": ["类型1", "类型2", "类型3"]
  }
  ```

#### 3.4 添加材料
- **接口地址**: `/api/material/add`
- **请求方式**: POST
- **请求体**:
  ```json
  {
    "name": "材料1",
    "type": "类型1",
    "brand": "品牌1",
    "specification": "规格1",
    "unit": "个",
    "batchNumber": "20240101",
    "supplier": "供应商1",
    "warehouseLocation": "A1-01",
    "safetyStock": 10,
    "currentStock": 100,
    "status": "正常"
  }
  ```
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "添加成功"
  }
  ```

#### 3.5 更新材料
- **接口地址**: `/api/material/update`
- **请求方式**: PUT
- **请求体**:
  ```json
  {
    "id": 1,
    "name": "材料1",
    "type": "类型1",
    "brand": "品牌1",
    "specification": "规格1",
    "unit": "个",
    "batchNumber": "20240101",
    "supplier": "供应商1",
    "warehouseLocation": "A1-01",
    "safetyStock": 10,
    "currentStock": 100,
    "status": "正常"
  }
  ```
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "更新成功"
  }
  ```

#### 3.6 删除材料
- **接口地址**: `/api/material/delete/{id}`
- **请求方式**: DELETE
- **参数说明**:
  - `id`: 材料ID
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "删除成功"
  }
  ```

### 4. 项目管理模块

#### 4.1 分页查询项目列表
- **接口地址**: `/api/project/list`
- **请求方式**: GET
- **参数说明**:
  - `page`: 页码，默认1
  - `limit`: 每页条数，默认10
  - `name`: 项目名称模糊查询（可选）
  - `status`: 状态查询（可选）
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "success",
    "data": [
      {
        "id": 1,
        "name": "项目1",
        "code": "PROJ20240101",
        "description": "项目描述",
        "startDate": "2024-01-01",
        "endDate": "2024-12-31",
        "budget": 100000,
        "actualCost": 0,
        "status": "进行中",
        "createTime": "2024-01-01T00:00:00",
        "updateTime": "2024-01-01T00:00:00",
        "deleted": 0
      }
    ],
    "count": 1
  }
  ```

#### 4.2 根据ID获取项目详情
- **接口地址**: `/api/project/{id}`
- **请求方式**: GET
- **参数说明**:
  - `id`: 项目ID
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "success",
    "data": {
      "id": 1,
      "name": "项目1",
      "code": "PROJ20240101",
      "description": "项目描述",
      "startDate": "2024-01-01",
      "endDate": "2024-12-31",
      "budget": 100000,
      "actualCost": 1000,
      "status": "进行中",
      "createTime": "2024-01-01T00:00:00",
      "updateTime": "2024-01-01T00:00:00",
      "deleted": 0
    }
  }
  ```

#### 4.3 获取项目统计信息
- **接口地址**: `/api/project/{id}/statistics`
- **请求方式**: GET
- **参数说明**:
  - `id`: 项目ID
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "success",
    "data": {
      "totalApplications": 5,
      "pendingApplications": 2,
      "approvedApplications": 3,
      "totalConsumption": 100
    }
  }
  ```

#### 4.4 添加项目
- **接口地址**: `/api/project/add`
- **请求方式**: POST
- **请求体**:
  ```json
  {
    "name": "项目1",
    "code": "PROJ20240101",
    "description": "项目描述",
    "startDate": "2024-01-01",
    "endDate": "2024-12-31",
    "budget": 100000,
    "status": "进行中"
  }
  ```
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "添加成功"
  }
  ```

#### 4.5 更新项目
- **接口地址**: `/api/project/update`
- **请求方式**: PUT
- **请求体**:
  ```json
  {
    "id": 1,
    "name": "项目1",
    "code": "PROJ20240101",
    "description": "项目描述",
    "startDate": "2024-01-01",
    "endDate": "2024-12-31",
    "budget": 100000,
    "status": "进行中"
  }
  ```
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "更新成功"
  }
  ```

#### 4.6 删除项目
- **接口地址**: `/api/project/delete/{id}`
- **请求方式**: DELETE
- **参数说明**:
  - `id`: 项目ID
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "删除成功"
  }
  ```

### 5. 供应商管理模块

#### 5.1 分页查询供应商列表
- **接口地址**: `/api/supplier/list`
- **请求方式**: GET
- **参数说明**:
  - `page`: 页码，默认1
  - `limit`: 每页条数，默认10
  - `name`: 供应商名称模糊查询（可选）
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "success",
    "data": [
      {
        "id": 1,
        "name": "供应商1",
        "contactPerson": "张三",
        "phone": "13800138000",
        "email": "supplier1@example.com",
        "address": "北京市朝阳区",
        "createTime": "2024-01-01T00:00:00",
        "updateTime": "2024-01-01T00:00:00",
        "deleted": 0
      }
    ],
    "count": 1
  }
  ```

#### 5.2 根据ID获取供应商详情
- **接口地址**: `/api/supplier/{id}`
- **请求方式**: GET
- **参数说明**:
  - `id`: 供应商ID
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "success",
    "data": {
      "id": 1,
      "name": "供应商1",
      "contactPerson": "张三",
      "phone": "13800138000",
      "email": "supplier1@example.com",
      "address": "北京市朝阳区",
      "createTime": "2024-01-01T00:00:00",
      "updateTime": "2024-01-01T00:00:00",
      "deleted": 0
    }
  }
  ```

#### 5.3 添加供应商
- **接口地址**: `/api/supplier/add`
- **请求方式**: POST
- **请求体**:
  ```json
  {
    "name": "供应商1",
    "contactPerson": "张三",
    "phone": "13800138000",
    "email": "supplier1@example.com",
    "address": "北京市朝阳区"
  }
  ```
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "添加成功"
  }
  ```

#### 5.4 更新供应商
- **接口地址**: `/api/supplier/update`
- **请求方式**: PUT
- **请求体**:
  ```json
  {
    "id": 1,
    "name": "供应商1",
    "contactPerson": "张三",
    "phone": "13800138000",
    "email": "supplier1@example.com",
    "address": "北京市朝阳区"
  }
  ```
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "更新成功"
  }
  ```

#### 5.5 删除供应商
- **接口地址**: `/api/supplier/delete/{id}`
- **请求方式**: DELETE
- **参数说明**:
  - `id`: 供应商ID
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "删除成功"
  }
  ```

### 6. 库存记录模块

#### 6.1 分页查询库存记录列表
- **接口地址**: `/api/inventory/list`
- **请求方式**: GET
- **参数说明**:
  - `page`: 页码，默认1
  - `limit`: 每页条数，默认10
  - `type`: 记录类型查询（可选，in/out）
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "success",
    "data": [
      {
        "id": 1,
        "materialId": 1,
        "materialName": "材料1",
        "type": "in",
        "quantity": 100,
        "unit": "个",
        "unitPrice": 10,
        "totalPrice": 1000,
        "projectId": 1,
        "projectName": "项目1",
        "operator": "admin",
        "remark": "初始入库",
        "createTime": "2024-01-01T00:00:00",
        "updateTime": "2024-01-01T00:00:00",
        "deleted": 0
      }
    ],
    "count": 1
  }
  ```

#### 6.2 根据ID获取库存记录详情
- **接口地址**: `/api/inventory/{id}`
- **请求方式**: GET
- **参数说明**:
  - `id`: 库存记录ID
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "success",
    "data": {
      "id": 1,
      "materialId": 1,
      "materialName": "材料1",
      "type": "in",
      "quantity": 100,
      "unit": "个",
      "unitPrice": 10,
      "totalPrice": 1000,
      "projectId": 1,
      "projectName": "项目1",
      "operator": "admin",
      "remark": "初始入库",
      "createTime": "2024-01-01T00:00:00",
      "updateTime": "2024-01-01T00:00:00",
      "deleted": 0
    }
  }
  ```

#### 6.3 添加库存记录
- **接口地址**: `/api/inventory/add`
- **请求方式**: POST
- **请求体**:
  ```json
  {
    "materialId": 1,
    "type": "in",
    "quantity": 100,
    "unit": "个",
    "unitPrice": 10,
    "totalPrice": 1000,
    "projectId": 1,
    "remark": "初始入库"
  }
  ```
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "添加成功"
  }
  ```

#### 6.4 更新库存记录
- **接口地址**: `/api/inventory/update`
- **请求方式**: PUT
- **请求体**:
  ```json
  {
    "id": 1,
    "materialId": 1,
    "type": "in",
    "quantity": 100,
    "unit": "个",
    "unitPrice": 10,
    "totalPrice": 1000,
    "projectId": 1,
    "remark": "初始入库"
  }
  ```
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "更新成功"
  }
  ```

#### 6.5 删除库存记录
- **接口地址**: `/api/inventory/delete/{id}`
- **请求方式**: DELETE
- **参数说明**:
  - `id`: 库存记录ID
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "删除成功"
  }
  ```

## 其他接口

### 验证码生成
- **接口地址**: `/api/captcha`
- **请求方式**: GET
- **响应**: 图片验证码

### 每日报表
- **接口地址**: `/api/daily-report`
- **请求方式**: GET
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "success",
    "data": {
      "totalMaterials": 100,
      "totalProjects": 10,
      "totalApplications": 5,
      "totalInventory": 1000
    }
  }
  ```

### 过期预警
- **接口地址**: `/api/expiry-warning`
- **请求方式**: GET
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "success",
    "data": [
      {
        "id": 1,
        "materialName": "材料1",
        "batchNumber": "20230101",
        "expiryDate": "2024-01-01",
        "remainingDays": 0
      }
    ]
  }
  ```

### 仪表盘数据
- **接口地址**: `/api/dashboard`
- **请求方式**: GET
- **响应示例**:
  ```json
  {
    "code": 200,
    "msg": "success",
    "data": {
      "totalMaterials": 100,
      "totalProjects": 10,
      "totalApplications": 5,
      "totalInventory": 1000
    }
  }
  ```

## 技术说明

- **后端框架**: Spring Boot 2.7.15
- **数据库**: MySQL 8.0
- **ORM框架**: MyBatis-Plus
- **密码加密**: BCrypt
- **认证方式**: JWT（暂时未启用）
- **CORS配置**: 已配置跨域支持

## 注意事项

1. 本API文档基于当前代码实现，如有代码变更，文档可能需要更新。
2. 部分接口需要认证信息，暂时未启用JWT认证，后续会添加。
3. 所有接口返回的响应格式统一，包含code、msg、data和count字段。
4. 错误处理采用统一的错误码机制，200表示成功，其他表示失败。
