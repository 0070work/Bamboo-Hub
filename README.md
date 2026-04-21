# 竹笋 (Bamboo Hub)

## 项目概述

这是一个基于 Spring Boot 2.7.15 和 Vue 3 的 3D 打印耗材管理系统，专门用于管理 3D 打印材料库存、跟踪材料使用情况、监控库存水平、维护供应商信息以及项目管理。系统采用前后端分离架构，后端提供 RESTful API 接口，前端通过 Vue.js 框架实现用户界面。

## 项目创新点

1. **LSTM 深度学习库存预测**：使用 DJL + PyTorch 实现 LSTM 神经网络，基于历史消耗数据预测未来 7 天库存趋势，提供置信度评估和风险等级预警，在库存不足前提前发出补货提醒，避免项目因缺料中断。
2. **四维度加权预警算法**：库存预警和过期预警均采用四维度评分系统，综合消耗速度、申请热度、项目活跃度、库存安全边际等因素，提供量化风险评估。
3. **智能化的过期预警**：基于时间紧迫度、库存价值、消耗可能性、材料重要性四个维度进行过期风险评估，分数低于 25 分为严重预警需立即处理。
4. **专业化的 3D 打印材料管理**：针对 3D 打印行业特点优化，支持材料特有参数如熔点、直径、重量等，涵盖 PETG、PLA、ABS 等多种材料类型及标准色、金属色、哑光色、透明色、闪耀色等多种颜色系列。
5. **项目导向的耗材管理**：支持按项目分配和跟踪耗材使用量，实时计算项目实际消耗和预算执行情况，避免浪费。

## 技术栈

### 后端技术栈
- **Spring Boot 2.7.15**: 主要框架，用于快速搭建 Web 应用
- **JDK 8**: Java 开发环境
- **Maven 3.8+**: 项目构建和依赖管理工具
- **MySQL 8.0+**: 关系型数据库，存储系统数据
- **MyBatis-Plus 3.5.3.1**: ORM 框架，简化数据库操作
- **Spring Security**: 安全框架，处理用户认证和授权
- **JWT**: Token 认证机制
- **Lombok**: 简化 Java 代码编写
- **DJL (Deep Java Library)**: 深度学习框架，用于加载和运行 LSTM 模型
- **PyTorch (CPU)**: 深度学习引擎，用于库存预测

### 前端技术栈
- **Vue 3.2.13**: 渐进式 JavaScript 框架
- **Element Plus 2.3.0**: Vue 3 组件库
- **Vue Router 4.0.3**: Vue 路由管理
- **Axios**: HTTP 客户端，用于发送 API 请求
- **ECharts**: 图表库，用于数据可视化
- **XLSX**: Excel 文件处理库

### 机器学习技术栈
- **Python 3.x**: 模型训练环境
- **PyTorch**: 深度学习框架
- **scikit-learn**: 数据预处理和标准化
- **DJL**: Java 端模型推理

## 项目结构

### 后端项目结构 (src/main/java/com/bamboohub)
```
com.bamboohub
├── BambooHubApplication.java               # SpringBoot 启动类
├── config/                                 # 配置类
│   ├── CorsConfig.java                     # 跨域配置
│   ├── JwtAuthenticationFilter.java        # JWT 认证过滤器
│   ├── MyMetaObjectHandler.java            # MyBatis Plus 自动填充
│   ├── MybatisPlusConfig.java              # MyBatis-Plus 配置
│   └── SecurityConfig.java                 # Spring Security 安全配置
├── controller/                             # 控制器层 (REST API)
│   ├── CaptchaController.java              # 验证码控制器
│   ├── DailyReportController.java          # 每日报告控制器
│   ├── DashboardController.java            # 仪表盘控制器
│   ├── ExpiryWarningController.java        # 过期预警控制器
│   ├── InventoryRecordController.java      # 库存记录控制器
│   ├── LSTMPredictionController.java       # LSTM 预测控制器
│   ├── MaterialApplicationController.java  # 耗材申请控制器
│   ├── MaterialController.java             # 材料控制器
│   ├── ProjectController.java              # 项目控制器
│   ├── SupplierController.java             # 供应商控制器
│   └── UserController.java                 # 用户控制器
├── dto/                                    # 数据传输对象
│   ├── ApplicationDTO.java                 # 耗材申请 DTO
│   ├── DailyReportDTO.java                 # 每日报告 DTO
│   ├── InventoryRecordDTO.java             # 库存记录 DTO
│   ├── LifecycleStatusDTO.java             # 生命周期状态 DTO
│   └── PasswordResetRequestDTO.java        # 密码重置申请 DTO
├── entity/                                 # 实体类 (数据库表映射)
│   ├── InventoryRecord.java                # 库存记录实体
│   ├── Material.java                       # 材料实体
│   ├── MaterialApplication.java            # 耗材申请实体
│   ├── PasswordResetRequest.java           # 密码重置申请实体
│   ├── Project.java                        # 项目实体
│   ├── Supplier.java                       # 供应商实体
│   └── User.java                           # 用户实体
├── mapper/                                 # Mapper 接口 (MyBatis)
│   ├── InventoryRecordMapper.java          # 库存记录 Mapper
│   ├── MaterialApplicationMapper.java      # 耗材申请 Mapper
│   ├── MaterialMapper.java                 # 材料 Mapper
│   ├── PasswordResetRequestMapper.java     # 密码重置申请 Mapper
│   ├── ProjectMapper.java                  # 项目 Mapper
│   ├── SupplierMapper.java                 # 供应商 Mapper
│   └── UserMapper.java                     # 用户 Mapper
├── service/                                # 服务层
│   ├── impl/                               # 服务实现类
│   │   ├── DailyReportServiceImpl.java
│   │   ├── ExpiryWarningServiceImpl.java
│   │   ├── InventoryRecordServiceImpl.java
│   │   ├── MaterialApplicationServiceImpl.java
│   │   ├── MaterialServiceImpl.java
│   │   ├── PasswordResetRequestServiceImpl.java
│   │   ├── ProjectBudgetServiceImpl.java
│   │   ├── ProjectServiceImpl.java
│   │   ├── SupplierServiceImpl.java
│   │   └── UserServiceImpl.java
│   ├── CaptchaService.java                 # 验证码服务
│   ├── DailyReportService.java             # 每日报告服务接口
│   ├── InventoryPredictionService.java     # 库存预测服务 (线性回归，备用)
│   ├── InventoryRecordService.java         # 库存记录服务接口
│   ├── LSTMPredictionService.java          # LSTM 预测服务 (主用)
│   ├── LSTMScheduledTrainingService.java   # LSTM 定时训练服务
│   ├── MaterialApplicationService.java     # 耗材申请服务接口
│   ├── MaterialService.java                # 材料服务接口
│   ├── PasswordResetRequestService.java    # 密码重置申请服务接口
│   ├── PasswordService.java                # 密码服务
│   ├── ProjectService.java                 # 项目服务接口
│   ├── SupplierService.java                # 供应商服务接口
│   ├── TrainingTaskService.java            # 训练任务管理服务
│   └── UserService.java                    # 用户服务接口
├── util/                                   # 工具类
│   ├── PasswordGenerator.java              # 密码生成器
│   └── PasswordUpdater.java                # 密码更新器
└── vo/                                     # 值对象
    └── Result.java                         # 统一响应结果
```

### 机器学习目录 (ml/)
```
ml/
├── data_exporter.py                        # 数据导出脚本
├── train_lstm.py                           # LSTM 模型训练脚本
├── lstm_model.py                           # LSTM 模型定义
├── requirements.txt                        # Python 依赖
├── training_data.csv                       # 训练数据
└── data_stats.json                         # 数据统计信息
```

### 前端项目结构 (frontend/src)
```
src
├── App.vue                                  # 根组件
├── main.js                                  # 入口文件
├── api/                                     # API 接口封装
│   ├── application.js                       # 耗材申请相关 API
│   ├── dailyReport.js                       # 每日报告相关 API
│   ├── dashboard.js                         # 仪表盘相关 API
│   ├── expiryWarning.js                     # 过期预警相关 API
│   ├── inventory.js                         # 库存相关 API
│   ├── material.js                          # 材料相关 API
│   ├── project.js                           # 项目相关 API
│   ├── request.js                           # Axios 实例配置
│   ├── supplier.js                          # 供应商相关 API
│   └── user.js                              # 用户相关 API
├── assets/                                  # 静态资源
│   └── images/                              # 图片资源
│       ├── Logo.png
│       ├── bg.png
│       ├── login-illustration.png
│       └── logo_a.png
├── components/                              # 组件
│   ├── common/                              # 公共组件
│   │   ├── BaseCard.vue                     # 基础卡片组件
│   │   └── BaseTable.vue                    # 基础表格组件
│   └── menu/                                # 菜单组件
│       ├── AdminMenu.vue                    # 管理员菜单
│       └── UserMenu.vue                     # 普通用户菜单
├── router/                                  # 路由配置
│   └── index.js                             # 路由定义和权限控制
├── utils/                                   # 工具函数
│   ├── exportExcel.js                       # Excel 导出功能
│   └── exportUtils.js                       # 导出工具
├── views/                                   # 页面视图
│   ├── admin/                               # 管理员专属视图
│   │   ├── application/                     # 申请管理
│   │   │   └── ApplicationList.vue          # 申请列表页面
│   │   ├── approval/                        # 审批管理
│   │   │   └── PasswordApproval.vue         # 密码重置审批页面
│   │   ├── dashboard/                       # 仪表盘相关
│   │   │   └── DailyReport.vue              # 每日报告页面
│   │   ├── inventory/                       # 库存管理
│   │   │   ├── InventoryAdd.vue             # 库存添加页面
│   │   │   ├── InventoryEdit.vue            # 库存编辑页面
│   │   │   └── InventoryManagement.vue      # 库存管理页面
│   │   ├── material/                        # 材料管理
│   │   │   ├── MaterialAdd.vue              # 材料添加页面
│   │   │   ├── MaterialEdit.vue             # 材料编辑页面
│   │   │   └── MaterialList.vue             # 材料列表页面
│   │   ├── project/                         # 项目管理
│   │   │   ├── ProjectAdd.vue               # 项目添加页面
│   │   │   ├── ProjectDetail.vue            # 项目详情页面
│   │   │   ├── ProjectEdit.vue              # 项目编辑页面
│   │   │   ├── ProjectList.vue              # 项目列表页面
│   │   │   └── ProjectMaterialManage.vue    # 项目材料管理页面
│   │   ├── supplier/                        # 供应商管理
│   │   │   ├── SupplierAdd.vue              # 供应商添加页面
│   │   │   ├── SupplierEdit.vue             # 供应商编辑页面
│   │   │   └── SupplierList.vue             # 供应商列表页面
│   │   ├── user/                            # 用户管理
│   │   │   ├── UserAdd.vue                  # 用户添加页面
│   │   │   ├── UserEdit.vue                 # 用户编辑页面
│   │   │   └── UserList.vue                 # 用户列表页面
│   │   └── warning/                         # 预警管理
│   │       ├── ExpiryWarning.vue            # 过期预警页面
│   │       └── InventoryWarning.vue         # 库存预警页面
│   ├── user/                                # 普通用户专属视图
│   │   ├── application/                     # 申请相关
│   │   │   ├── ApplicationAdd.vue           # 申请添加页面
│   │   │   └── MyApplicationList.vue        # 我的申请列表页面
│   │   ├── inventory/                       # 库存查询
│   │   │   └── InventoryQuery.vue           # 库存查询页面
│   │   ├── material/                        # 材料查询
│   │   │   └── MaterialQuery.vue            # 材料查询页面
│   │   ├── project/                         # 项目管理
│   │   │   ├── MyProjectDetail.vue          # 我的项目详情页面
│   │   │   └── MyProjectList.vue            # 我的项目列表页面
│   │   └── profile/                         # 个人资料相关
│   │       └── ProfileEdit.vue              # 个人资料编辑页面
│   ├── Dashboard.vue                        # 仪表盘页面（角色自适应）
│   ├── ForgotPassword.vue                   # 忘记密码页面
│   ├── Home.vue                             # 首页布局组件
│   ├── Login.vue                            # 登录页面
│   ├── Register.vue                         # 注册页面
│   └── Startup.vue                          # 启动页面
```

## 数据库设计

系统使用 MySQL 数据库，需要在配置文件中设置数据库连接信息。

### 核心表结构
1. **user**: 用户表，存储系统用户信息
2. **supplier**: 供应商表，存储供应商信息
3. **material**: 材料表，存储 3D 打印材料详细信息（包括熔点、直径、重量等）
4. **project**: 项目表，存储项目信息
5. **inventory_record**: 库存记录表，记录材料出入库信息
6. **material_application**: 耗材申请表，记录用户申请耗材的信息
7. **password_reset_request**: 密码重置申请表，记录用户密码重置申请信息

### 数据库初始化
项目使用 JPA 自动建表，无需手动导入 SQL 文件。

### 默认账户

- 管理员账户:
  - 用户名：admin
  - 密码：admin123

## 功能模块

### 用户管理
- 用户注册、登录、登出
- 基于角色的访问控制 (RBAC)，使用 Spring Security + JWT 实现
- 用户信息管理
- 个人资料编辑
- 密码重置申请与审批功能

### 材料管理
- 材料信息维护（名称、类型、品牌、颜色、重量、熔点、直径等）
- 材料分类管理（PETG、PLA、ABS 等）
- 材料搜索与筛选
- 材料过期预警

### 供应商管理
- 供应商信息维护
- 联系方式管理
- 供应商评价与跟踪

### 库存管理（管理员专属）
- 入库功能（材料入库登记）
- 出库功能（材料出库登记）
- 库存记录追踪
- 库存预警（库存不足<5、偏低<10）
- 库存统计分析

### 项目管理
- 项目信息维护
- 项目状态管理
- 项目预算管理
- 项目耗材用量跟踪
- 实时计算项目实际消耗
- 用户可查看自己参与的项目

### 耗材申请（普通用户）
- 提交耗材申请
- 申请状态跟踪（pending → approved/rejected）
- 我的申请列表

### 耗材申请审批（管理员专属）
- 审批耗材申请
- 管理申请状态
- 申请历史记录
- **审批通过时自动扣减库存**

### 密码重置审批（管理员专属）
- 审批用户密码重置申请
- 管理密码重置申请状态
- 审批通过后密码重置为默认密码 123456

### 预警系统
- **过期预警**: 监控材料过期日期，采用四维度加权评分算法，综合时间紧迫度（40%）、库存价值（25%）、消耗可能性（20%）、材料重要性（15%），定时任务每天凌晨 1 点执行检查
- **库存预警**: 监控库存水平，采用四维度加权评分算法，综合消耗速度（40%）、申请热度（25%）、项目活跃度（20%）、库存安全边际（15%），分数低于 25 分为严重预警需立即补货

### 数据分析与报表
- 仪表盘数据展示
- 每日报告生成
- 数据可视化图表（使用 ECharts）
- Excel 报表导出
- LSTM 深度学习库存预测（基于 DJL + PyTorch）

### LSTM 库存预测
- **模型类型**: LSTM 长短期记忆神经网络
- **输入特征**: 10 维（历史库存、消耗速度、星期、月份、活跃项目数、待审批数、材料类型等）
- **预测范围**: 未来 7 天
- **训练方式**: Python 脚本训练，导出 TorchScript 模型，Java 端 DJL 加载推理
- **异步训练**: 支持前端触发训练任务，实时显示训练进度
- **置信度评估**: 模型输出预测置信度，辅助决策

## 角色权限

### 普通用户（user）
- 可以查看材料信息和供应商信息
- 可以查看过期预警和库存预警
- 可以提交耗材申请
- 可以查看自己的申请状态
- 可以申请重置密码
- 可以编辑个人资料
- 可以查看自己参与的项目
- 无法访问用户管理、供应商管理、材料管理、库存管理、项目管理模块

### 管理员（admin）
- 拥有所有功能权限
- 可以管理用户、供应商、材料
- 可以进行库存管理（入库、出库）
- 可以管理项目信息和预算
- 可以审批耗材申请（审批通过时自动扣减库存）
- 可以审批密码重置申请
- 可以查看所有报表和统计数据
- 可以查看 LSTM 库存预测并手动触发模型训练

## 环境配置

### 后端环境要求
- JDK 8
- MySQL 8.0+
- Maven 3.8+

### 前端环境要求
- Node.js 16+
- npm 或 yarn

### 机器学习环境要求（可选）
- Python 3.8+
- PyTorch (CPU 版本即可)
- scikit-learn

### 配置文件
后端配置文件位于：`src/main/resources/application.yml`
主要配置项包括:
- 服务器端口：8081
- 数据库连接信息
- 日志级别设置

## 部署流程

### 后端部署
1. 确保安装了 JDK 8 和 MySQL 8.0+
2. 修改 `application.yml` 中的数据库连接配置
3. 使用 Maven 构建项目：`mvn clean package`
4. 运行生成的 jar 包：`java -jar target/bamboo-hub-0.0.1-SNAPSHOT.jar`

### 前端部署
1. 确保安装了 Node.js 16+
2. 进入 frontend 目录：`cd frontend`
3. 安装依赖：`npm install`
4. 开发模式运行：`npm run serve`
5. 生产环境构建：`npm run build`

### 模型训练（可选）
1. 进入 ml 目录：`cd ml`
2. 安装 Python 依赖：`pip install -r requirements.txt`
3. 导出数据：`python data_exporter.py`
4. 训练模型：`python train_lstm.py`
5. 训练完成后重启后端服务

## 启动指南

### 快速启动（推荐）
项目根目录提供了启动脚本，可一键启动后端和前端服务：
- **Windows 批处理脚本**: `start.bat`

只需双击运行脚本，系统会自动启动：
- 后端服务 (端口 8081)
- 前端服务 (端口 3302)

### 手动启动
1. 后端启动：在项目根目录运行 `mvn spring-boot:run`
2. 前端启动：在 frontend 目录运行 `npm run serve`
3. 访问前端地址：http://localhost:3302

### 服务地址
- **后端开放接口地址**: http://localhost:8081
- **前端访问地址**: http://localhost:3302

## API 接口说明

后端提供 RESTful API 接口，主要接口包括:
- 用户管理接口：`/api/user/**`
- 材料管理接口：`/api/material/**`
- 供应商管理接口：`/api/supplier/**`
- 项目管理接口：`/api/project/**`
- 库存记录接口：`/api/inventory-record/**`
- 耗材申请接口：`/api/material-application/**`
- 过期预警接口：`/api/expiry-warning/**`
- 仪表盘接口：`/api/dashboard/**`
- 每日报告接口：`/api/daily-report/**`
- LSTM 预测接口：`/api/lstm/**`

### 认证说明
系统使用 JWT Token 进行认证，除登录接口外，所有请求需要在 Header 中携带 Token：
```
Authorization: Bearer <your_jwt_token>
```

## 系统特色

1. **智能化预警**：系统能够自动监测材料过期、库存不足等情况并及时提醒
2. **四维度评分算法**：库存预警和过期预警均采用量化评分，提供直观的风险评估
3. **深度学习预测**：使用 LSTM 神经网络预测库存趋势，比传统线性回归更准确
4. **项目导向管理**：将材料使用与具体项目关联，便于成本核算和用量跟踪
5. **数据可视化**：通过图表直观展示库存状况、使用趋势等信息
6. **权限精细化**：基于角色的细粒度权限控制，确保数据安全
7. **易用性设计**：简洁直观的用户界面，提升操作体验
8. **异步训练任务**：支持前端触发模型训练，实时显示训练进度

## 常见问题及解决方案

### 1. 环境配置问题
**问题**: Node.js 的 npm 命令因 PowerShell 执行策略被阻止
**解决方案**: 运行`Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser`

### 2. 数据库相关问题
**问题**: 数据库连接权限问题（Public Key Retrieval is not allowed）
**解决方案**: 运行`ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY '123456';`

### 3. 安全配置问题
**问题**: Spring Security 配置错误导致登录端点被保护
**解决方案**: 重新排列 SecurityConfig.java 中的路径匹配规则，确保登录 API 可以匿名访问

### 4. 端口冲突问题
**问题**: 默认端口 8080 被占用
**解决方案**: 更改后端服务端口（如 8085），并相应更新前端代理配置

### 5. Maven 构建问题
**问题**: Maven 编译器插件与 Java 版本不兼容
**解决方案**: 修改 pom.xml 指定使用兼容的编译器插件版本

### 6. Java 版本兼容性问题
**问题**: 系统中存在不兼容的 Java 版本
**解决方案**: 安装正确的 Java 版本（JDK 8）并更新环境变量

### 7. 功能实现问题
**问题**: 密码重置审批页面显示模拟数据而非真实数据
**解决方案**: 创建真实的密码重置申请表及相关后端服务，更新前端页面以获取真实数据

**问题**: 验证码刷新功能异常
**解决方案**: 添加刷新图标，改进刷新机制，确保图片正确重新加载

### 8. UI 显示问题
**问题**: 页面元素布局不符合要求
**解决方案**: 根据需求调整 CSS 样式，确保页面元素按预期显示

## 注意事项

1. 数据库使用 UTF8MB4 字符集以支持中文
2. 前后端分离部署时需要注意跨域问题（已配置 CorsConfig）
3. 密码在数据库中以 BCrypt 加密形式存储
4. 生产环境中应加强安全措施，如定期更换密码、使用 HTTPS 等
5. 密码重置功能需要管理员审批，审批通过后密码将重置为默认密码 123456
6. 本系统专为 3D 打印耗材管理设计，特别适合实验室、创客工作室、小型制造企业使用
7. **耗材申请审批通过时会自动扣减库存，审批前请确保库存充足**
8. LSTM 预测基于历史数据，建议定期重新训练模型以提高预测准确性

## 系统局限性和优化空间

### 已实现但可优化
- **LSTM 预测模型**：当前使用 10 维特征进行预测，未来可增加更多特征（如季节性、天气、节假日等）提高预测准确性
- **预警系统**：当前仅支持系统内通知，未来可集成邮件、短信等通知方式
- **模型训练**：当前为手动触发或定时训练，未来可实现自动化训练流程

### 已知优化空间
- **缓存机制**：过期预警和库存查询未实现缓存，每次访问都执行数据库查询，建议使用 Redis 等缓存工具
- **并发控制**：耗材申请审批未实现乐观锁/悲观锁机制，存在并发审批风险
- **库存检查**：耗材申请审批通过时未检查库存是否充足，可能导致库存为负
- **申请撤回**：未实现耗材申请撤回功能
- **事务控制**：审批流程未添加事务控制，可能导致数据不一致

## 前端开发规范

### CSS 单位规范
项目推荐使用 **rem** 作为间距和尺寸单位，以实现更好的响应式适配：
- `1rem` = 16px（基准字体大小）
- 间距示例：`margin: 1rem`, `padding: 0.5rem`
- 优势：用户调整浏览器字体大小时，布局自动适应；便于统一设计系统

### 代码规范
项目已配置 **F2ELint**（阿里巴巴前端规约），包含：
- **ESLint**: 代码质量检查
- **Prettier**: 代码格式化
- **Stylelint**: CSS/SCSS 规范检查
- **Husky + lint-staged**: 提交前自动检查

**使用方式**：
```bash
# 检查代码
npm run lint

# 自动修复
npm run lint:fix
```

### UI 主题色规范

| 颜色类型 | 色值 | 用途 |
|---------|------|------|
| **主色调** | `#409eff` | 主要按钮、链接、高亮 |
| **成功色** | `#67c23a` | 成功状态、充足库存 |
| **警告色** | `#e6a23c` | 警告状态、不足库存 |
| **危险色** | `#f56c6c` | 删除按钮、缺货状态 |
| **信息色** | `#909399` | 次要信息、提示文字 |
| **主文字** | `#303133` | 标题、主要文字 |
| **常规文字** | `#606266` | 正文文字 |
| **次要文字** | `#909399` | 辅助文字 |
| **边框色** | `#e2e8f0` | 边框、分割线 |
| **背景色** | `#fffbeb` | 页面背景（米黄色/暖黄色） |
| **卡片背景** | `#ffffff` | 卡片、弹窗背景 |

### 按钮使用规范
- **主要操作**: `type="primary"` - 新增、保存、确认
- **次要操作**: `type="primary" plain` - 导出、编辑
- **危险操作**: `type="danger"` - 删除、批量删除
- **文字链接**: `type="primary" link` - 表格内操作

## 后端开发规范

### 命名规范
- **类名**: 大驼峰命名（PascalCase），如 `UserService`、`MaterialController`
- **方法/变量**: 小驼峰命名（camelCase），如 `getUser()`、`materialName`
- **常量**: 全大写下划线命名，如 `MAX_COUNT`、`DEFAULT_PAGE_SIZE`
- **禁止**: 下划线或美元符号开头、拼音混合缩写

### 代码风格
- 使用 Lombok 简化代码（@Data、@Service 等注解）
- 遵循阿里巴巴 Java 开发手册规范
- 使用 MyBatis-Plus 简化数据库操作
- 统一返回结果使用 `Result` 类封装

### 日志规范
- 使用 SLF4J + Logback 日志框架
- 生产环境日志级别建议设置为 INFO
- 关键操作（入库、出库、审批）必须记录日志
- 异常信息必须记录完整堆栈

## 数据库设计规范

### 表命名规范
- 使用小写字母和下划线命名，如 `material`、`inventory_record`
- 表名使用单数形式
- 避免使用 MySQL 保留字

### 字段命名规范
- 使用小写字母和下划线命名，如 `material_id`、`create_time`
- 主键统一使用 `id`，类型为 BIGINT
- 外键使用 `关联表名_id` 格式，如 `material_id`、`user_id`
- 逻辑删除字段使用 `is_deleted`（0:未删除，1:已删除）
- 创建时间和更新时间使用 `create_time`、`update_time`

### 索引设计建议
- 主键使用自增 BIGINT
- 外键字段建议添加索引
- 查询频繁的字段（如 `status`、`type`）建议添加索引
- 注意避免索引失效场景（如模糊查询前置通配符）
