# 竹笋 (Bamboo Hub)

## 项目概述

这是一个基于Spring Boot 2.7.15和Vue 3的3D打印耗材管理系统，专门用于管理3D打印材料库存、跟踪材料使用情况、监控库存水平、维护供应商信息以及项目管理。系统采用前后端分离架构，后端提供RESTful API接口，前端通过Vue.js框架实现用户界面。

## 项目创新点

1. **AI驱动的库存预测**：使用线性回归算法基于历史消耗数据预测未来库存需求，在库存不足前提前发出预警，避免项目因缺料中断。
2. **专业化的3D打印材料管理**：针对3D打印行业特点优化，支持材料特有参数如熔点、打印温度范围、耗材直径等。
3. **智能预警系统**：提供低库存预警、过期预警和质量问题回溯功能。
4. **项目导向的耗材管理**：支持按项目分配和跟踪耗材使用量，避免浪费。

## 技术栈

### 后端技术栈
- **Spring Boot 2.7.15**: 主要框架，用于快速搭建Web应用
- **JDK 8**: Java开发环境
- **Maven 3**: 项目构建和依赖管理工具
- **MySQL 8.0+**: 关系型数据库，存储系统数据
- **MyBatis-Plus 3.5.3.1**: ORM框架，简化数据库操作
- **Spring Security**: 安全框架，处理用户认证和授权
- **JWT**: Token认证机制
- **Lombok**: 简化Java代码编写
- **Spring Data JPA**: 用于数据访问

### 前端技术栈
- **Vue 3.2.13**: 渐进式JavaScript框架
- **Element Plus 2.3.0**: Vue 3组件库
- **Vue Router 4.0.3**: Vue路由管理
- **Axios**: HTTP客户端，用于发送API请求
- **ECharts**: 图表库，用于数据可视化
- **XLSX**: Excel文件处理库

## 项目结构

### 后端项目结构 (src/main/java/com/bamboohub)
```
com.bamboohub
├── BambooHubApplication.java      # SpringBoot 启动类
├── config/                                 # 配置类
│   ├── CorsConfig.java                     # 跨域配置
│   ├── JwtAuthenticationFilter.java        # JWT认证过滤器
│   ├── MybatisPlusConfig.java              # MyBatis-Plus配置
│   └── SecurityConfig.java                 # Spring Security安全配置
├── controller/                             # 控制器层
│   ├── MaterialApplicationController.java  # 耗材申请控制器
│   ├── CaptchaController.java              # 验证码控制器
│   ├── DailyReportController.java          # 每日报告控制器
│   ├── DashboardController.java            # 仪表盘控制器
│   ├── ExpiryWarningController.java        # 过期预警控制器
│   ├── InventoryRecordController.java      # 库存记录控制器
│   ├── MaterialController.java             # 材料控制器
│   ├── ProjectController.java              # 项目控制器
│   ├── SupplierController.java             # 供应商控制器
│   └── UserController.java                 # 用户控制器
├── dto/                                    # 数据传输对象
│   ├── ApplicationDTO.java                 # 耗材申请DTO
│   ├── DailyReportDTO.java                 # 每日报告DTO
│   └── InventoryRecordDTO.java             # 库存记录DTO
├── entity/                                 # 实体类
│   ├── MaterialApplication.java            # 耗材申请实体
│   ├── InventoryRecord.java                # 库存记录实体
│   ├── Material.java                       # 材料实体
│   ├── PasswordResetRequest.java           # 密码重置申请实体
│   ├── Project.java                        # 项目实体
│   ├── Supplier.java                       # 供应商实体
│   └── User.java                           # 用户实体
├── mapper/                                 # Mapper接口(MyBatis)
│   ├── MaterialApplicationMapper.java      # 耗材申请Mapper
│   ├── InventoryRecordMapper.java          # 库存记录Mapper
│   ├── MaterialMapper.java                 # 材料Mapper
│   ├── PasswordResetRequestMapper.java     # 密码重置申请Mapper
│   ├── ProjectMapper.java                  # 项目Mapper
│   ├── SupplierMapper.java                 # 供应商Mapper
│   └── UserMapper.java                     # 用户Mapper
├── service/                                # 服务层
│   ├── impl/                               # 服务实现类
│   │   ├── MaterialApplicationServiceImpl.java
│   │   ├── DailyReportServiceImpl.java
│   │   ├── ExpiryWarningServiceImpl.java
│   │   ├── InventoryRecordServiceImpl.java
│   │   ├── MaterialServiceImpl.java
│   │   ├── PasswordResetRequestServiceImpl.java
│   │   ├── ProjectBudgetServiceImpl.java
│   │   ├── ProjectServiceImpl.java
│   │   ├── SupplierServiceImpl.java
│   │   └── UserServiceImpl.java
│   ├── MaterialApplicationService.java     # 耗材申请服务接口
│   ├── CaptchaService.java                 # 验证码服务
│   ├── DailyReportService.java             # 每日报告服务接口
│   ├── InventoryPredictionService.java     # 库存预测服务
│   ├── InventoryRecordService.java         # 库存记录服务接口
│   ├── MaterialService.java                # 材料服务接口
│   ├── PasswordResetRequestService.java    # 密码重置申请服务接口
│   ├── ProjectService.java                 # 项目服务接口
│   ├── SupplierService.java                # 供应商服务接口
│   └── UserService.java                    # 用户服务接口
```

### 前端项目结构 (frontend/src)
```
src
├── App.vue                                  # 根组件
├── main.js                                  # 入口文件
├── api/                                     # API接口封装
│   ├── application.js                       # 耗材申请相关API
│   ├── dailyReport.js                       # 每日报告相关API
│   ├── dashboard.js                         # 仪表盘相关API
│   ├── expiryWarning.js                     # 过期预警相关API
│   ├── inventory.js                         # 库存相关API
│   ├── material.js                          # 材料相关API
│   ├── project.js                           # 项目相关API
│   ├── request.js                           # Axios实例配置
│   ├── supplier.js                          # 供应商相关API
│   └── user.js                              # 用户相关API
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
│   ├── exportExcel.js                       # Excel导出功能
│   └── exportUtils.js                       # 导出工具
├── views/                                   # 页面视图
│   ├── admin/                               # 管理员专属视图
│   │   ├── application/                     # 申请管理
│   │   │   └── ApplicationList.vue          # 申请列表页面
│   │   ├── dashboard/                       # 仪表盘相关
│   │   │   └── DailyReport.vue              # 每日报告页面
│   │   ├── inventory/                       # 库存管理
│   │   │   ├── InventoryAdd.vue             # 库存添加页面
│   │   │   ├── InventoryEdit.vue            # 库存编辑页面
│   │   │   └── InventoryManagement.vue      # 库存管理页面
│   │   ├── warning/                         # 预警管理
│   │   │   ├── ExpiryWarning.vue            # 过期预警页面
│   │   │   └── InventoryWarning.vue         # 库存预警页面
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
│   │   ├── approval/                        # 审批管理
│   │   │   └── PasswordApproval.vue         # 密码重置审批页面
│   │   ├── application/                     # 申请管理
│   │   │   └── ApplicationList.vue          # 耗材申请审批页面
│   │   ├── supplier/                        # 供应商管理
│   │   │   ├── SupplierAdd.vue              # 供应商添加页面
│   │   │   ├── SupplierEdit.vue             # 供应商编辑页面
│   │   │   └── SupplierList.vue             # 供应商列表页面
│   │   └── user/                            # 用户管理
│   │       ├── PasswordResetApproval.vue    # 密码重置审批页面
│   │       ├── UserAdd.vue                  # 用户添加页面
│   │       ├── UserEdit.vue                 # 用户编辑页面
│   │       └── UserList.vue                 # 用户列表页面
│   ├── user/                                # 普通用户专属视图
│   │   ├── application/                     # 申请相关
│   │   │   ├── ApplicationAdd.vue           # 申请添加页面
│   │   │   └── MyApplicationList.vue        # 我的申请列表页面
│   │   ├── profile/                         # 个人资料相关
│   │   │   └── ProfileEdit.vue              # 个人资料编辑页面
│   │   ├── material/                        # 材料查询
│   │   │   └── MaterialQuery.vue            # 材料查询页面
│   │   └── inventory/                       # 库存查询
│   │       └── InventoryQuery.vue           # 库存查询页面
│   ├── Dashboard.vue                        # 仪表盘页面（角色自适应）
│   ├── Home.vue                             # 首页
│   ├── Login.vue                            # 登录页面
│   ├── Register.vue                         # 注册页面
│   └── Startup.vue                          # 启动页面
```

## 数据库设计

### 核心表结构
1. **user**: 用户表，存储系统用户信息
2. **supplier**: 供应商表，存储供应商信息
3. **material**: 材料表，存储3D打印材料详细信息（包括熔点、直径、重量等）
4. **project**: 项目表，存储项目信息
5. **inventory_record**: 库存记录表，记录材料出入库信息
6. **material_application**: 耗材申请表，记录用户申请耗材的信息
7. **password_reset_request**: 密码重置申请表，记录用户密码重置申请信息

### 数据库初始化
项目提供了整合后的数据库文件: `src/main/resources/db/BambooHub.sql`，包含了完整的表结构和初始数据。

## 功能模块

### 用户管理
- 用户注册、登录、登出
- 基于角色的访问控制(RBAC)
- 用户信息管理
- 个人资料编辑
- 密码重置申请与审批功能

### 材料管理
- 材料信息维护（名称、类型、品牌、颜色、重量、熔点、直径等）
- 材料分类管理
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
- 库存预警
- 库存统计分析

### 项目管理（管理员专属）
- 项目信息维护
- 项目状态管理
- 项目预算管理
- 项目耗材用量跟踪

### 耗材申请（普通用户）
- 提交耗材申请
- 申请状态跟踪
- 我的申请列表

### 耗材申请审批（管理员专属）
- 审批耗材申请
- 管理申请状态
- 申请历史记录

### 密码重置审批（管理员专属）
- 审批用户密码重置申请
- 管理密码重置申请状态

### 预警系统
- **过期预警**: 监控材料过期日期，提醒即将过期和已过期的材料
- **库存预警**: 监控库存水平，提醒库存不足和库存偏低的材料

### 数据分析与报表
- 仪表盘数据展示
- 每日报告生成
- 数据可视化图表
- Excel报表导出

## 角色权限

### 普通用户（user）
- 可以查看材料信息和供应商信息
- 可以查看过期预警和库存预警
- 可以提交耗材申请
- 可以查看自己的申请状态
- 可以申请重置密码
- 可以编辑个人资料
- 无法访问用户管理、供应商管理、材料管理、库存管理、项目管理模块

### 管理员（admin）
- 拥有所有功能权限
- 可以管理用户、供应商、材料
- 可以进行库存管理（入库、出库）
- 可以管理项目信息和预算
- 可以审批耗材申请
- 可以审批密码重置申请
- 可以查看所有报表和统计数据

## 环境配置

### 后端环境要求
- JDK 8
- MySQL 8.0+
- Maven 3.8+

### 前端环境要求
- Node.js 16+
- npm 或 yarn

### 配置文件
后端配置文件位于: `src/main/resources/application.yml`
主要配置项包括:
- 服务器端口: 8081
- 数据库连接信息
- 日志级别设置

## 部署流程

### 后端部署
1. 确保安装了JDK 8和MySQL 8.0+
2. 创建数据库并导入`src/main/resources/db/BambooHub.sql`
3. 修改`application.yml`中的数据库连接配置
4. 使用Maven构建项目: `mvn clean package`
5. 运行生成的jar包: `java -jar target/bamboo-hub-0.0.1-SNAPSHOT.jar`
6. 数据库用户root密码123456

### 前端部署
1. 确保安装了Node.js 16+
2. 进入frontend目录: `cd frontend`
3. 安装依赖: `npm install`
4. 开发模式运行: `npm run serve`
5. 生产环境构建: `npm run build`

## 启动指南

### 快速启动（推荐）
项目根目录提供了启动脚本，可一键启动后端和前端服务：
- **Windows批处理脚本**: `start.bat`
- **PowerShell脚本**: `start.ps1`

只需双击运行其中一个脚本，系统会自动启动：
- 后端服务 (端口8081)
- 前端服务 (端口3302)

### 手动启动
1. 后端启动：在项目根目录运行 `mvn spring-boot:run`
2. 前端启动：在frontend目录运行 `npm run serve`
3. 访问前端地址：http://localhost:3302

### 服务地址
- **后端开放接口地址**: http://localhost:8081
- **前端访问地址**: http://localhost:3302

### 默认账户

- 管理员账户:
  - 用户名: admin
  - 密码: admin123

## API接口说明

后端提供RESTful API接口，主要接口包括:
- 用户管理接口: `/api/user/**`
- 材料管理接口: `/api/material/**`
- 供应商管理接口: `/api/supplier/**`
- 项目管理接口: `/api/project/**`
- 库存记录接口: `/api/inventory-record/**`
- 耗材申请接口: `/api/material-application/**`
- 过期预警接口: `/api/expiry-warning/**`
- 仪表盘接口: `/api/dashboard/**`
- 每日报告接口: `/api/daily-report/**`

## 系统特色

1. **智能化预警**：系统能够自动监测材料过期、库存不足等情况并及时提醒
2. **项目导向管理**：将材料使用与具体项目关联，便于成本核算和用量跟踪
3. **数据可视化**：通过图表直观展示库存状况、使用趋势等信息
4. **权限精细化**：基于角色的细粒度权限控制，确保数据安全
5. **易用性设计**：简洁直观的用户界面，提升操作体验

## 常见问题及解决方案

### 1. 环境配置问题
**问题**: Node.js的npm命令因PowerShell执行策略被阻止
**解决方案**: 运行`Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser`

### 2. 数据库相关问题
**问题**: SQL文件语法错误（缺少KEY关键字）
**解决方案**: 修改SQL语句中的索引定义，确保语法正确

**问题**: 数据库连接权限问题（Public Key Retrieval is not allowed）
**解决方案**: 运行`ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY '123456';`

### 3. 安全配置问题
**问题**: Spring Security配置错误导致登录端点被保护
**解决方案**: 重新排列SecurityConfig.java中的路径匹配规则，确保登录API可以匿名访问

### 4. 端口冲突问题
**问题**: 默认端口8080被占用
**解决方案**: 更改后端服务端口（如8085），并相应更新前端代理配置

### 5. Maven构建问题
**问题**: Maven编译器插件与Java版本不兼容
**解决方案**: 修改pom.xml指定使用兼容的编译器插件版本

### 6. Java版本兼容性问题
**问题**: 系统中存在不兼容的Java版本
**解决方案**: 安装正确的Java版本（JDK 8）并更新环境变量

### 7. 功能实现问题
**问题**: 密码重置审批页面显示模拟数据而非真实数据
**解决方案**: 创建真实的密码重置申请表及相关后端服务，更新前端页面以获取真实数据

**问题**: 验证码刷新功能异常
**解决方案**: 添加刷新图标，改进刷新机制，确保图片正确重新加载

### 8. UI显示问题
**问题**: 页面元素布局不符合要求
**解决方案**: 根据需求调整CSS样式，确保页面元素按预期显示

## 注意事项

1. 数据库使用UTF8MB4字符集以支持中文
2. 前后端分离部署时需要注意跨域问题
3. 密码在数据库中以BCrypt加密形式存储
4. 生产环境中应加强安全措施，如定期更换密码等
5. 密码重置功能需要管理员审批，审批通过后密码将重置为默认密码123456
6. 本系统专为3D打印耗材管理设计，特别适合实验室、创客工作室、小型制造企业使用

## 前端开发规范

### CSS单位规范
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

### UI主题色规范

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

## 最近更新

### 2026-03-12
1. **预警菜单重构**: 将预警信息页面拆分为独立的过期预警和库存预警页面，并在导航栏中添加"预警"子菜单
2. **审批菜单添加**: 在导航栏中添加"审批"子菜单，包含耗材申请审批和密码重置审批
3. **项目材料管理**: 添加项目材料管理页面，支持材料的领用、消耗确认、归还和报废操作
4. **README文档更新**: 根据实际文件结构更新项目文档

### 2026-03-04
1. **数据库表名更新**: 将 `application` 表重命名为 `material_application`，使表名更加清晰明确
2. **密码存储方式更新**: 密码在数据库中以BCrypt加密形式存储，提高系统安全性
3. **User实体类注释更新**: 更新了User实体类中密码字段的注释，从"密码（明文存储）"改为"密码（加密存储）"
4. **前端代码规范**: 集成 F2ELint 阿里巴巴前端规约，统一代码风格
5. **UI主题规范**: 定义项目标准色值和按钮使用规范

### 2026-02-08
1. **包名优化**: 将包名从 `com.example.material` 改为 `com.bamboohub`，使包名更加符合项目名称
2. **数据库脚本位置调整**: 将数据库脚本从根目录 `db/` 移动到标准资源目录 `src/main/resources/db/`，符合Maven项目的标准结构
3. **登录页优化**: 实现了密码输入后按回车键登录的功能
4. **左侧导航栏优化**: 实现了导航栏滚动但不显示滚动条的效果，解决了子菜单展开后内容被遮挡的问题
5. **数据库配置更新**: 将数据库名称从 `bamboo_hub` 改为 `BambooHub`
6. **代码清理**: 删除了不需要的文件和目录，保持项目结构整洁
7. **前端目录结构优化**: 重构了前端目录结构，将视图按角色分为 `admin/` 和 `user/` 目录，实现了更清晰的权限隔离
8. **权限控制实现**: 在路由配置中添加了 `requiresRole` 元数据，实现了基于角色的访问控制，确保普通用户和管理员只能访问各自权限范围内的路由
9. **公共组件创建**: 为了避免代码重复，创建了可复用的公共组件 `BaseCard.vue` 和 `BaseTable.vue`
10. **菜单权限控制**: 通过 `AdminMenu.vue` 和 `UserMenu.vue` 组件，为不同角色显示不同的菜单