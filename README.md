# 3D打印材料管理系统 - 项目解释文档

## 项目概述

这是一个基于SpringBoot和Vue3的3D打印材料管理系统，用于管理3D打印材料库存、跟踪材料使用情况、监控库存水平和维护供应商信息。系统采用前后端分离架构，后端提供RESTful API接口，前端通过Vue.js框架实现用户界面。

## 技术栈

### 后端技术栈
- **SpringBoot 3.1.0**: 主要框架，用于快速搭建Web应用
- **JDK 17**: Java开发环境
- **Maven 3**: 项目构建和依赖管理工具
- **MySQL 8.0+**: 关系型数据库，存储系统数据
- **MyBatis-Plus 3.5.3.1**: ORM框架，简化数据库操作
- **Spring Security**: 安全框架，处理用户认证和授权
- **Spring Data JPA**: 用于数据访问
- **JWT**: Token认证机制
- **Lombok**: 简化Java代码编写

### 前端技术栈
- **Vue 3.2.13**: 渐进式JavaScript框架
- **Element Plus 2.3.0**: Vue 3组件库
- **Vue Router 4.0.3**: Vue路由管理
- **Axios**: HTTP客户端，用于发送API请求
- **ECharts**: 图表库，用于数据可视化

## 项目结构

### 后端项目结构(src/main/java/com/example/material)
```
com.example.material
├── MaterialManagementApplication.java  # SpringBoot启动类
├── config/                             # 配置类
│   ├── CorsConfig.java                 # 跨域配置
│   ├── JwtAuthenticationFilter.java    # JWT认证过滤器
│   ├── MybatisPlusConfig.java          # MyBatis-Plus配置
│   └── SecurityConfig.java             # Spring Security安全配置
├── controller/                         # 控制器层
│   ├── ApplicationController.java      # 耗材申请控制器
│   ├── CaptchaController.java          # 验证码控制器
│   ├── InventoryRecordController.java  # 库存记录控制器
│   ├── MaterialController.java         # 材料控制器
│   ├── ProjectController.java          # 项目控制器
│   ├── SupplierController.java         # 供应商控制器
│   ├── TestController.java             # 测试控制器
│   └── UserController.java             # 用户控制器
├── dto/                                # 数据传输对象
│   ├── ApplicationDTO.java             # 耗材申请DTO
│   └── InventoryRecordDTO.java         # 库存记录DTO
├── entity/                             # 实体类
│   ├── Application.java                # 耗材申请实体
│   ├── InventoryRecord.java            # 库存记录实体
│   ├── Material.java                   # 材料实体
│   ├── PasswordResetRequest.java       # 密码重置申请实体
│   ├── Project.java                    # 项目实体
│   ├── Supplier.java                   # 供应商实体
│   └── User.java                       # 用户实体
├── mapper/                             # Mapper接口(MyBatis)
│   ├── ApplicationMapper.java          # 耗材申请Mapper
│   ├── InventoryRecordMapper.java      # 库存记录Mapper
│   ├── MaterialMapper.java             # 材料Mapper
│   ├── PasswordResetRequestMapper.java # 密码重置申请Mapper
│   ├── ProjectMapper.java              # 项目Mapper
│   ├── SupplierMapper.java             # 供应商Mapper
│   └── UserMapper.java                 # 用户Mapper
├── service/                            # 服务层
│   ├── impl/                           # 服务实现类
│   │   ├── ApplicationServiceImpl.java
│   │   ├── InventoryRecordServiceImpl.java
│   │   ├── MaterialServiceImpl.java
│   │   ├── PasswordResetRequestServiceImpl.java
│   │   ├── ProjectServiceImpl.java
│   │   ├── SupplierServiceImpl.java
│   │   └── UserServiceImpl.java
│   ├── ApplicationService.java         # 耗材申请服务接口
│   ├── CaptchaService.java             # 验证码服务
│   ├── InventoryRecordService.java     # 库存记录服务接口
│   ├── MaterialService.java            # 材料服务接口
│   ├── PasswordResetRequestService.java # 密码重置申请服务接口
│   ├── ProjectService.java             # 项目服务接口
│   ├── SupplierService.java            # 供应商服务接口
│   └── UserService.java                # 用户服务接口
```

### 前端项目结构(frontend/src)
```
src
├── App.vue                  # 根组件
├── main.js                  # 入口文件
├── api/                     # API接口封装
│   ├── application.js       # 耗材申请相关API
│   ├── inventory.js         # 库存相关API
│   ├── material.js          # 材料相关API
│   ├── project.js           # 项目相关API
│   ├── request.js           # Axios实例配置
│   ├── supplier.js          # 供应商相关API
│   └── user.js             # 用户相关API
├── assets/                  # 静态资源
│   └── images/              # 图片资源
├── router/                  # 路由配置
│   └── index.js
├── views/                   # 页面视图
│   ├── Dashboard.vue        # 仪表板页面
│   ├── Home.vue             # 首页
│   ├── Login.vue            # 登录页面
│   ├── Register.vue         # 注册页面
│   ├── application/         # 耗材申请模块
│   │   ├── ApplicationAdd.vue
│   │   ├── ApplicationList.vue
│   │   └── MyApplicationList.vue
│   ├── inventory/           # 库存管理模块
│   │   ├── InventoryAdd.vue
│   │   ├── InventoryEdit.vue
│   │   └── InventoryList.vue
│   ├── material/            # 材料管理模块
│   │   ├── MaterialAdd.vue
│   │   ├── MaterialEdit.vue
│   │   └── MaterialList.vue
│   ├── project/             # 项目管理模块
│   │   ├── ProjectAdd.vue
│   │   ├── ProjectEdit.vue
│   │   └── ProjectList.vue
│   ├── supplier/            # 供应商管理模块
│   │   ├── SupplierAdd.vue
│   │   ├── SupplierEdit.vue
│   │   └── SupplierList.vue
│   ├── user/                # 用户管理模块
│   │   ├── UserAdd.vue
│   │   ├── UserEdit.vue
│   │   ├── UserList.vue
│   │   └── PasswordResetApproval.vue  # 密码重置审批页面
```

## 数据库设计

### 核心表结构
1. **user**: 用户表，存储系统用户信息
2. **supplier**: 供应商表，存储供应商信息
3. **material**: 材料表，存储3D打印材料信息
4. **project**: 项目表，存储项目信息
5. **inventory_record**: 库存记录表，记录材料出入库信息
6. **material_application**: 耗材申请表，记录用户申请耗材的信息
7. **password_reset_request**: 密码重置申请表，记录用户密码重置申请信息

### 数据库初始化
项目提供了整合后的数据库文件: `db/material-management.sql`，包含了完整的表结构和初始数据。

## 功能模块

### 用户管理
- 用户注册、登录
- 基于角色的访问控制(RBAC)
- 用户信息管理
- 密码重置功能

### 材料管理
- 材料信息维护
- 库存数量管理
- 材料分类管理

### 供应商管理
- 供应商信息维护
- 联系方式管理

### 库存管理（管理员专属）
- 入库功能
- 出库功能
- 库存记录追踪

### 项目管理（管理员专属）
- 项目信息维护
- 项目状态管理

### 耗材申请（普通用户）
- 提交耗材申请
- 申请状态跟踪

### 耗材申请审批（管理员专属）
- 审批耗材申请
- 管理申请状态

### 密码重置审批（管理员专属）
- 审批用户密码重置申请
- 管理密码重置申请状态

## 角色权限

### 普通用户（user）
- 可以查看材料信息和供应商信息
- 可以提交耗材申请
- 可以查看自己的申请状态
- 可以申请重置密码
- 无法访问用户管理、供应商管理、材料管理模块

### 管理员（admin）
- 拥有所有功能权限
- 可以管理用户、供应商、材料
- 可以进行库存管理（入库、出库）
- 可以管理项目信息
- 可以审批耗材申请
- 可以审批密码重置申请

## 环境配置

### 后端环境要求
- JDK 17
- MySQL 8.0+
- Maven 3.8+

### 前端环境要求
- Node.js 16+
- npm 或 yarn

### 配置文件
后端配置文件位于: `src/main/resources/application.yml`
主要配置项包括:
- 服务器端口: 8080
- 数据库连接信息
- 日志级别设置

## 部署流程

### 后端部署
1. 确保安装了JDK 17和MySQL 8.0+
2. 创建数据库并导入`db/material-management.sql`
3. 修改`application.yml`中的数据库连接配置
4. 使用Maven构建项目: `mvn clean package`
5. 运行生成的jar包: `java -jar target/3d-printing-material-management-system-0.0.1-SNAPSHOT.jar`
6. 数据库用户root密码123456

### 前端部署
1. 确保安装了Node.js 16+
2. 进入frontend目录: `cd frontend`
3. 安装依赖: `npm install`
4. 开发模式运行: `npm run serve`
5. 生产环境构建: `npm run build`

## 后端服务说明

### 服务启动方式
- **开发环境**: 直接运行jar包: `java -jar target/3d-printing-material-management-system-0.0.1-SNAPSHOT.jar`
- **端口**: 默认8080
- **访问地址**: http://localhost:8080

### 主要特性
- RESTful API设计
- JWT Token认证
- Spring Security权限控制
- MyBatis-Plus数据库访问
- 跨域支持

## 前端服务说明

### 服务启动方式
- **开发环境**: 进入frontend目录后运行: `npm run serve`
- **端口**: 默认3000
- **访问地址**: http://localhost:3000

### 主要特性
- Vue 3组件化开发
- Element Plus UI组件库
- Axios HTTP客户端
- Vue Router路由管理
- 代理配置解决跨域问题

## API接口说明

后端提供RESTful API接口，主要接口包括:
- 用户认证接口: `/api/auth/**`
- 用户管理接口: `/api/users/**`
- 材料管理接口: `/api/materials/**`
- 供应商管理接口: `/api/suppliers/**`
- 项目管理接口: `/api/projects/**`
- 库存管理接口: `/api/inventory/**`
- 耗材申请接口: `/api/applications/**`
- 密码重置接口: `/api/user/reset-password/**`

## 默认账户

- 管理员账户:
  - 用户名: admin
  - 密码: admin123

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
**解决方案**: 安装正确的Java版本（JDK 17）并更新环境变量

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
3. 密码在数据库中以明文形式存储（开发环境）
4. 生产环境中应加强安全措施，如使用加密存储密码等
5. 密码重置功能需要管理员审批，审批通过后密码将重置为默认密码123456