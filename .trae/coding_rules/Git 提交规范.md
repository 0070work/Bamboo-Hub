# 贡献指南

## Git 提交规范

本项目遵循**原子提交原则**（Atomic Commit Principle），确保每次提交都是独立、完整且可回滚的。

---

## 原子提交原则

### 核心要求
- **单一职责**：每次提交只完成一个目的或修复一个问题
- **独立性**：每次提交都应该是独立的，可以单独回滚而不影响其他提交
- **完整性**：每次提交都应该包含完成该功能或修复所需的所有更改

---

## 文件分类与提交流程

### 1. 配置文件
**包含文件**：
- `pom.xml`
- `application.yml`, `application.properties`
- `.gitignore`, `.editorconfig`
- `.trae/` 目录
- 其他 `.yml`, `.properties`, `.xml` 配置文件

**提交命令**：
```bash
git add pom.xml .trae/
git commit -m "chore: 更新项目配置"
```

**Commit Message 前缀**：
- `chore: ` - 常规配置更新
- `config: ` - 配置文件专项修改

---

### 2. 后端代码
**包含文件**：
- `src/main/java/` 下的 `.java` 文件
- `src/main/resources/` 下的资源文件

**提交命令**：
```bash
git add src/main/java/com/bamboohub/service/
git commit -m "refactor: 优化核心业务逻辑"
```

**Commit Message 前缀**：
- `feat: ` - 新功能
- `fix: ` - 修复 bug
- `refactor: ` - 代码重构（不改变功能）
- `style: ` - 代码格式调整（不影响功能）
- `perf: ` - 性能优化
- `test: ` - 添加或更新测试

---

### 3. 前端代码
**包含文件**：
- `frontend/src/` 下的 `.vue`, `.js`, `.css`, `.scss` 文件
- `frontend/public/` 下的资源文件

**提交命令**：
```bash
git add frontend/src/views/
git commit -m "ui: 优化用户界面"
```

**Commit Message 前缀**：
- `feat: ` - 新功能
- `fix: ` - 修复 bug
- `refactor: ` - 代码重构
- `ui: ` - UI 样式调整
- `vue: ` - Vue 组件专项修改

---

### 4. 文档
**包含文件**：
- `README.md`
- `CONTRIBUTING.md`
- 其他 `.md` 文档文件

**提交命令**：
```bash
git add README.md
git commit -m "docs: 更新项目文档"
```

**Commit Message 前缀**：
- `docs: ` - 文档更新

---

### 5. 构建脚本
**包含文件**：
- `start.bat`
- `start.ps1`
- 其他构建和部署脚本

**提交命令**：
```bash
git add start.bat
git commit -m "build: 更新构建脚本"
```

**Commit Message 前缀**：
- `build: ` - 构建系统或辅助工具的变动

---

## 完整提交流程示例

```bash
# 1. 先提交配置文件
git add pom.xml .trae/
git commit -m "chore: 更新项目配置"

# 2. 提交后端代码
git add src/main/java/com/bamboohub/service/
git commit -m "refactor: 优化核心业务逻辑"

# 3. 提交前端代码
git add frontend/src/views/
git commit -m "ui: 优化用户界面"

# 4. 提交文档
git add README.md
git commit -m "docs: 更新项目文档"

# 5. 推送到远程仓库
git push origin master
```

---

## Commit Message 格式规范

### 基本格式
```
<type>: <subject>

<body>

(footer)
```

### Type 类型说明
- `feat`: 新功能
- `fix`: 修复 bug
- `docs`: 文档更新
- `style`: 代码格式调整（不影响代码运行）
- `refactor`: 代码重构（既不是新功能也不是 bug 修复）
- `perf`: 性能优化
- `test`: 添加或更新测试
- `chore`: 构建过程或辅助工具变动
- `config`: 配置文件更新
- `ui`: 前端 UI 调整
- `build`: 构建脚本更新

### Subject 书写规范
- 使用祈使句、现在时态（如 "add" 而不是 "added" 或 "adds"）
- 首字母不大写
- 末尾不加句号
- 简洁明了，建议不超过 50 个字符

### 示例
```
feat: 添加用户登录功能

- 实现用户名密码验证
- 添加 JWT token 生成
- 更新登录接口文档

Closes #123
```

---

## 注意事项

1. **不要一次性提交所有文件**：避免 `git add .` 后直接提交
2. **先分析再提交**：先分析修改了哪些类型的文件，然后分类提交
3. **保持提交历史清晰**：每条提交记录都应该清晰表达一个独立的目的
4. **及时推送**：完成一类修改后及时推送到远程仓库
5. **代码审查友好**：原子提交便于代码审查和问题定位

---

## 参考资源

- [Conventional Commits](https://www.conventionalcommits.org/)
- [Atomic Commit Principle](https://www.freshconsulting.com/atomic-commits/)
- [Git Commit Message Guidelines](https://chris.beams.io/posts/git-commit/)
