# 老年人慢性病监测预警系统

基于网格化管理的老年人慢性病监测和预警系统，用于监测老年人健康数据、评估风险、发送预警并提供干预服务。

## 项目概述

本系统是一个面向社区的老年人健康管理平台，通过网格化管理模式，实现对老年人慢性病的全方位监测和预警。系统包含四个端：**家属端、随访人员端、医生端和系统管理端**。

### 核心功能

- **健康数据管理**：血压、血糖、心率等生命体征数据采集和趋势分析
- **AI 风险评估**：基于机器学习的健康风险评估和预警
- **网格化管理**：社区-网格-老年人的层级管理模式
- **预警处置**：多级风险预警和处置流程
- **随访管理**：定期随访任务分配和执行
- **在线问诊**：医生远程诊疗和医嘱管理
- **语音识别**：基于 Vosk 的中文语音识别

## 技术栈

| 层级 | 技术 |
|------|------|
| **前端** | Vue 3 + Vite 5、Element Plus、Pinia、Vue Router、ECharts、Axios |
| **后端** | Spring Boot 3.2.3、Spring Security + JWT、MyBatis-Plus 3.5.5、MySQL 8.0、Redis |
| **AI 服务** | Python 3.10+、FastAPI、Scikit-learn、Pandas/NumPy、Vosk（语音识别） |

## 项目结构

```
warning-system/
├── frontend/               # Vue3 前端项目
│   ├── src/
│   │   ├── views/          # 页面组件（admin / doctor / family / followup）
│   │   ├── api/            # API 接口
│   │   ├── store/          # Pinia 状态管理
│   │   ├── router/         # 路由配置
│   │   ├── layout/         # 布局组件
│   │   └── utils/          # 工具函数
│   └── package.json
├── backend/                # Spring Boot 后端项目
│   ├── src/main/java/com/yjxt/
│   │   ├── controller/     # 控制器
│   │   ├── service/        # 业务逻辑层
│   │   ├── mapper/         # MyBatis-Plus 数据访问层
│   │   ├── entity/         # 实体类
│   │   ├── dto/            # 数据传输对象
│   │   ├── config/         # 配置类（Security、CORS、MyBatis 等）
│   │   ├── security/       # JWT 认证 & 鉴权
│   │   └── common/         # 通用类（Result、PageResult、BaseEntity）
│   ├── src/main/resources/
│   │   └── application.yml # 核心配置文件
│   └── pom.xml
├── ai-service/             # Python AI 服务
│   ├── app/
│   │   ├── api/            # FastAPI 路由
│   │   ├── services/       # 业务逻辑
│   │   ├── models/         # ML 模型定义
│   │   └── core/           # 配置管理
│   ├── models/             # 预训练模型文件（Vosk 等）
│   ├── main.py
│   └── requirements.txt
├── docs/
│   └── database/
│       └── init.sql        # 数据库初始化脚本
├── build.bat               # Windows 后端构建脚本（仅编译 backend）
├── start-all.bat           # Windows 一键启动脚本（推荐）
```

---

## 快速开始

### 环境要求

| 依赖 | 版本 | 说明 |
|------|------|------|
| **JDK** | 21+ | 后端编译运行必需（pom.xml 配置 `java.version=21`） |
| **Maven** | 3.8+ | 后端构建工具 |
| **MySQL** | 8.0+ | 主数据库 |
| **Node.js** | 18+ | 前端构建运行 |
| **Python** | 3.10+ | AI 服务 |
| **Redis** | 6.0+ | 缓存（可选，不启动不影响核心功能） |

---

### 第一步：数据库初始化

```bash
# 登录 MySQL
mysql -u root -p

# 执行初始化脚本（会自动创建 yjxt 数据库）
source docs/database/init.sql
```

> 脚本会自动执行 `CREATE DATABASE IF NOT EXISTS yjxt`，无需手动建库。

初始化完成后，需要确认 `backend/src/main/resources/application.yml` 中的数据库连接配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/yjxt?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai&useSSL=false
    username: root                 # ← 改为你的 MySQL 用户名
    password: change_me            # ← 改为你的 MySQL 密码，或通过环境变量 DB_PASSWORD 覆盖
```

---

### 第二步：启动项目

#### 方式一：使用根目录 `start-all.bat` 一键启动（推荐，Windows）

在项目根目录直接双击或执行：

```bat
start-all.bat
```

这是**日常开发的默认启动方式**，不需要先运行 `build.bat`。

脚本会自动完成以下工作：

- 检查 **Java 21**、`mvn`、`npm`、`python` 是否可用
- 自动创建项目根目录 `.venv`
- 自动安装 AI 服务依赖 `ai-service/requirements.txt`
- 当前端 `node_modules` 不存在时自动执行 `npm install`
- 分别启动：后端、前端、AI 服务

默认访问地址：

- 后端：`http://localhost:8081/api`
- 前端：默认 `http://localhost:5173`
- AI 文档：`http://localhost:8010/docs`

> 如果 5173 已被占用，Vite 会自动切换到 5174 或更高端口，请以前端终端实际输出为准。

#### 方式二：手动分别启动（备用）

后端是整个系统的核心，提供所有业务 API。

##### 1）启动 Java 后端

```bash
cd backend
mvn spring-boot:run -DskipTests
```

##### 2）启动前端

```bash
cd frontend
npm install
npm run dev
```

##### 3）启动 AI 服务（可选）

```bash
cd ai-service
python -m venv .venv
.venv\Scripts\activate
pip install -r requirements.txt
python main.py
```

#### 方式三：先打包再运行 JAR（推荐部署时使用）

```bash
cd backend

# 1. 清理并打包
mvn clean package -DskipTests

# 2. 运行 JAR
java -jar target/chronic-disease-monitor-1.0.0.jar
```

#### 方式四：使用项目自带的 bat 脚本（Windows）

```bat
:: 仅编译后端，不启动任何服务
build.bat
```

适用场景：你只想先检查后端能否通过编译，或在启动前单独做一次构建验证。

#### 方式五：IDEA / VS Code 直接运行

在 IDE 中找到主类 `com.yjxt.YjxtApplication`，右键 Run/Debug 即可。

#### 启动成功标志

看到以下输出说明后端启动成功：

```
========================================
  老年人慢性病监测预警系统启动成功！
  访问地址: http://localhost:8081/api
========================================
```

#### 后端关键配置说明

| 配置项 | 值 | 文件位置 |
|--------|-----|---------|
| 服务端口 | `8081` | `application.yml` → `server.port` |
| 上下文路径 | `/api` | `application.yml` → `server.servlet.context-path` |
| JWT 密钥 | 环境变量 `JWT_SECRET` / 默认占位值 | `application.yml` → `jwt.secret` |
| JWT 有效期 | 24 小时 | `application.yml` → `jwt.expiration` |
| AI 服务地址 | `http://localhost:8010` | `application.yml` → `ai-service.url` |
| 逻辑删除字段 | `deleted` (0/1) | `application.yml` → `mybatis-plus.global-config` |

#### 后端常见问题排查

| 问题 | 原因 | 解决方案 |
|------|------|----------|
| `Unable to rename .jar to .jar.original` | JAR 文件被占用（后端正在运行） | 先停止正在运行的 Java 进程，再重新打包 |
| `Communications link failure` | MySQL 未启动或连接信息错误 | 检查 MySQL 服务状态，确认 `application.yml` 中用户名密码 |
| `Field 'xxx' doesn't have a default value` | 实体某字段为 null 且数据库无默认值 | 检查 Controller/Service 是否正确设置了该字段 |
| `java.lang.UnsupportedClassVersionError` | JDK 版本不对 | 项目要求 JDK 21+，执行 `java -version` 确认 |
| Redis 连接失败 | Redis 未启动 | 启动 Redis 或在配置中禁用 Redis |

---

### 第三步：前端说明

前端由 `start-all.bat` 自动启动；如果你选择手动启动，请执行上面的前端命令。

启动成功后默认访问：**http://localhost:5173**

> 若 5173 被占用，Vite 会自动切换到下一个可用端口，例如 `http://localhost:5174`。

前端请求代理配置（`vite.config.js`，已内置无需修改）：

| 请求路径 | 转发目标 | 说明 |
|----------|----------|------|
| `/api/ai/speech/*` | `http://localhost:8010` | 语音识别直连 AI 服务 |
| `/api/*` | `http://localhost:8081` | 其余所有 API → Java 后端 |

#### 生产构建

```bash
npm run build    # 输出到 dist/ 目录
npm run preview  # 预览生产构建
```

---

### 第四步：AI 服务说明（可选）

AI 服务提供风险评估、趋势分析、健康报告和语音识别功能。**不启动不影响系统基础功能**。

如果使用 `start-all.bat`，会自动检查并启动 AI 服务；如果手动启动，请执行上面的 AI 服务命令。

AI 服务运行在：**http://localhost:8010**

> **注意**：AI 服务也需要连接 MySQL 数据库，默认配置在 `ai-service/app/core/config.py` 中，
> 建议通过项目根目录下 `ai-service/.env` 文件覆盖配置：
> ```env
> DB_USER=root
> DB_PASSWORD=你的密码
> DB_HOST=localhost
> DB_PORT=3306
> DB_NAME=yjxt
> ```

---

## 各服务端口总览

| 服务 | 端口 | 地址 | 必需 |
|------|------|------|------|
| **Java 后端** | 8081 | http://localhost:8081/api | ✅ 是 |
| **Vue 前端** | 5173 | http://localhost:5173 | ✅ 是 |
| **AI 服务** | 8010 | http://localhost:8010 | ❌ 可选 |
| **MySQL** | 3306 | localhost:3306 | ✅ 是 |
| **Redis** | 6379 | localhost:6379 | ❌ 可选 |

**推荐启动顺序**：MySQL → Java 后端 → 前端 → AI 服务

---

## 系统角色与默认账号

| 用户名 | 密码 | 角色 | 说明 |
|--------|------|------|------|
| admin | 123456 | 管理员 | 用户管理、网格配置、规则配置、数据统计 |

> 其他角色的账号可通过管理员端创建。

| 角色 | 路由前缀 | 描述 |
|------|----------|------|
| 家属 (family) | `/family/*` | 健康数据填报、预警接收、随访记录查看 |
| 随访人员 (followup) | `/followup/*` | 随访任务执行、数据采集、AI 风险评估 |
| 医生 (doctor) | `/doctor/*` | 风险预警处理、在线问诊、医嘱管理 |
| 管理员 (admin) | `/admin/*` | 用户管理、网格配置、规则配置、数据统计 |

---

## 数据库设计

系统包含 20+ 张数据表：

| 模块 | 表名 | 说明 |
|------|------|------|
| 用户 | `sys_user`, `sys_role`, `sys_permission`, `sys_role_permission` | 用户权限体系 |
| 网格 | `grid_community`（树形）, `grid_worker` | 社区网格管理 |
| 老年人 | `elderly_info`, `elderly_chronic_disease`, `family_binding` | 老年人档案 |
| 健康 | `health_record`, `medication_record`, `symptom_record` | 健康数据采集 |
| 预警 | `alert_rule`, `alert_event`, `alert_handle` | 预警规则与处置 |
| 随访 | `followup_task`, `followup_record` | 随访任务管理 |
| 基础 | `disease_type`（树形）, `dict_data`（树形）, `operation_log` | 基础字典数据 |

---

## 开发规范

### 前端
- 组件命名：PascalCase
- 文件命名：kebab-case
- 使用 Composition API + `<script setup>`
- 使用 Element Plus 组件库
- 使用 Pinia 状态管理 + 持久化插件

### 后端
- RESTful API 设计
- 统一响应格式 `Result<T>` + `PageResult<T>`
- JWT 认证 + Spring Security 鉴权
- MyBatis-Plus 数据访问 + 逻辑删除
- 自动填充 `createTime`、`updateTime`、`createBy`、`updateBy`

---

## License

MIT License
