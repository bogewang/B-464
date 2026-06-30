# 🗂️ 项目文件管理系统 (PMS)

> 一站式项目文件管理解决方案，助力企业高效管理项目资产与文档溯源

## 🛠 技术栈

| 层级 | 技术 |
|------|------|
| **Frontend** | Vue 3 + Vite + Element Plus + Pinia |
| **Backend** | Spring Boot 3.2 + MyBatis Plus + JDK 17 |
| **Database** | MySQL 8.0 (utf8mb4) |
| **Infra** | Docker + Docker Compose + Nginx |

## 🏗️ 系统架构

```mermaid
flowchart LR
    User[用户浏览器] --> Nginx[Nginx:80]
    Nginx --> |静态资源| Vue[Vue 3 SPA]
    Nginx --> |/api/*| Backend[Spring Boot:8080]
    Backend --> MySQL[(MySQL:3306)]
    Backend --> Storage[文件存储]
```

## 🚀 快速启动 (Docker)

### 前置要求
- Docker Desktop 已安装并运行

### 一键启动

在项目根目录执行：

```bash
docker compose up --build
```

等待所有容器启动完成（首次构建约3-5分钟）。

### 🔗 服务地址

| 服务 | 地址 |
|------|------|
| **前端应用** | http://localhost:3000 |
| **后端健康检查** | http://localhost:8000/actuator/health |
| **数据库** | localhost:3306 (user: root / pass: root) |

## 🧪 测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | 123456 |
| 项目经理 | zhangsan | 123456 |
| 项目成员 | lisi | 123456 |

> 💡 登录页面支持快捷选择测试账号

## 📱 功能介绍

### 用户认证
- 登录页面（支持测试账号快捷选择）
- 用户注册（表单验证）
- 个人中心（修改信息、修改密码）

### 仪表盘
- 项目/文件/用户统计概览
- 项目状态分布可视化
- 项目类型分布展示
- 最新项目动态展示

### 项目管理
- 项目创建、编辑、删除
- 多条件筛选查询
- 项目状态流转管理
- 完整字段支持（预算、日期、优先级等）

### 文件管理
- 文件上传（支持100MB大文件）
- 文件下载与溯源追踪
- 按项目/文件名搜索
- MD5校验确保文件完整性

### 系统管理
- **用户管理**：用户CRUD、单选角色分配
- **角色管理**：角色CRUD、权限分配
- **权限管理**：权限树结构展示（只读）

### 管理员保护机制
- 管理员账户不可删除
- 管理员状态不可禁用
- 管理员角色不可修改

## 📁 项目结构

```
project-root/
├── docker-compose.yml      # Docker编排配置
├── README.md               # 项目说明
├── backend/                # Spring Boot后端
│   ├── Dockerfile          # 后端镜像构建
│   ├── pom.xml             # Maven配置
│   ├── settings.xml        # Maven镜像加速
│   └── src/
│       └── main/
│           ├── java/com/pms/
│           │   ├── controller/   # 控制器层
│           │   ├── service/      # 业务逻辑层
│           │   ├── entity/       # 实体类
│           │   ├── mapper/       # 数据访问层
│           │   ├── dto/          # 数据传输对象
│           │   └── common/       # 公共组件
│           └── resources/
│               └── application.yml  # 应用配置
├── frontend/               # Vue 3前端
│   ├── Dockerfile          # 前端镜像构建
│   ├── nginx.conf          # Nginx配置
│   ├── package.json        # 依赖配置
│   └── src/
│       ├── api/            # API请求模块
│       ├── router/         # 路由配置
│       ├── stores/         # Pinia状态管理
│       ├── views/          # 页面组件
│       └── styles/         # 全局样式
└── database/
    └── init.sql            # 数据库初始化脚本
```

## 🔧 专业工程实践

### 1. 日志系统
- 使用SLF4J + Logback标准日志框架
- 结构化日志输出，支持`docker compose logs`查看
- 按模块区分日志级别

### 2. 错误处理
- 全局异常处理器统一处理业务异常
- RESTful标准错误响应格式
- 前端Error Boundary + Toast提示

### 3. 数据校验
- 后端：Jakarta Validation注解校验
- 前端：Element Plus表单验证
- 邮箱/手机号：可选填写，填写则验证格式

### 4. 接口设计
- RESTful API规范设计
- 统一响应格式：`{code, message, data}`
- 分页查询标准化

### 5. 生产级特性

| 特性 | 状态 | 说明 |
|------|------|------|
| ✅ 响应式布局 | 已实现 | 适配PC/平板/手机 |
| ✅ 数据持久化 | 已实现 | Docker Volume持久化 |
| ✅ 模块化架构 | 已实现 | 前后端分层清晰 |
| ✅ 国际化支持 | 已实现 | Element Plus中文 |
| ✅ 文件溯源 | 已实现 | MD5 + 存储路径追踪 |
| ✅ 权限控制 | 已实现 | RBAC角色权限模型 |
| ✅ 登录认证 | 已实现 | 登录/注册/个人中心 |

## 🐳 Docker 配置说明

### 端口映射
- 前端：3000 → 80
- 后端：8000 → 8080
- 数据库：3306 → 3306

### 数据持久化
- `pms-464-db-data`：MySQL数据持久化
- `pms-464-uploads`：上传文件持久化

### 健康检查
- MySQL：`mysqladmin ping` 检查
- Backend：`/actuator/health` 检查

## ❓ 常见问题

**Q: 首次启动很慢？**
A: 首次构建需要下载依赖，约3-5分钟。后续启动会使用缓存，速度更快。

**Q: 端口冲突？**
A: 检查3000、8000、3306端口是否被占用，可修改docker-compose.yml中的端口映射。

**Q: 中文乱码？**
A: 已配置utf8mb4字符集，如仍有问题请检查数据库容器是否正常初始化。

**Q: 如何查看日志？**
A: 执行 `docker compose logs -f backend` 查看后端日志。

**Q: 如何重置数据库？**
A: 执行 `docker compose down -v` 删除所有数据，再 `docker compose up --build` 重新初始化。

---

📝 **License**: MIT
