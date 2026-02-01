# 老年人慢性病监测预警系统

基于网格化管理的老年人慢性病监测和预警系统，用于监测老年人健康数据、评估风险、发送预警并提供干预服务。

## 项目概述

本系统是一个面向社区的老年人健康管理平台，通过网格化管理模式，实现对老年人慢性病的全方位监测和预警。系统包含四个端：家属端、随访人员端、医生端和系统管理端。

### 核心功能

- **健康数据管理**：血压、血糖、心率等生命体征数据采集和趋势分析
- **AI风险评估**：基于机器学习的健康风险评估和预警
- **网格化管理**：社区-网格-老年人的层级管理模式
- **预警处置**：多级风险预警和处置流程
- **随访管理**：定期随访任务分配和执行
- **在线问诊**：医生远程诊疗和医嘱管理

## 技术栈

### 前端
- Vue 3 + Vite
- Element Plus
- Pinia (状态管理)
- Vue Router
- ECharts (图表)
- Axios

### 后端
- Spring Boot 3.2
- Spring Security + JWT
- MyBatis Plus
- MySQL 8.0
- Redis

### AI 服务
- Python 3.10+
- FastAPI
- Scikit-learn
- Pandas / NumPy

## 项目结构

```
yjxt/
├── frontend/           # Vue3 前端项目
│   ├── src/
│   │   ├── views/     # 页面组件
│   │   │   ├── admin/      # 系统管理端
│   │   │   ├── doctor/     # 医生端
│   │   │   ├── family/     # 家属端
│   │   │   └── followup/   # 随访人员端
│   │   ├── components/     # 公共组件
│   │   ├── api/           # API 接口
│   │   ├── store/         # 状态管理
│   │   ├── router/        # 路由配置
│   │   └── layout/        # 布局组件
│   └── package.json
├── backend/            # Spring Boot 后端项目
│   ├── src/main/java/com/yjxt/
│   │   ├── controller/    # 控制器
│   │   ├── service/       # 业务逻辑
│   │   ├── mapper/        # 数据访问
│   │   ├── entity/        # 实体类
│   │   ├── dto/           # 数据传输对象
│   │   ├── config/        # 配置类
│   │   └── security/      # 安全相关
│   └── pom.xml
├── ai-service/         # Python AI 服务
│   ├── app/
│   │   ├── api/           # API 接口
│   │   ├── services/      # 业务逻辑
│   │   └── models/        # ML 模型
│   ├── main.py
│   └── requirements.txt
└── docs/               # 项目文档
    └── database/
        └── init.sql    # 数据库初始化脚本
```

## 快速开始

### 环境要求

- Node.js 18+
- JDK 17+
- MySQL 8.0+
- Python 3.10+
- Redis (可选)

### 数据库初始化

```bash
# 创建数据库并执行初始化脚本
mysql -u root -p < docs/database/init.sql
```

### 后端启动

```bash
cd backend

# 修改数据库配置 src/main/resources/application.yml

# 使用 Maven 启动
mvn spring-boot:run
```

后端服务运行在 http://localhost:8080

### 前端启动

```bash
cd frontend

# 安装依赖
npm install

# 开发模式启动
npm run dev
```

前端服务运行在 http://localhost:5173

### AI 服务启动

```bash
cd ai-service

# 创建虚拟环境
python -m venv venv
source venv/bin/activate  # Windows: venv\Scripts\activate

# 安装依赖
pip install -r requirements.txt

# 启动服务
python main.py
```

AI 服务运行在 http://localhost:8000

## 系统角色

| 角色 | 描述 | 主要功能 |
|------|------|----------|
| 家属 | 老年人的家属或监护人 | 健康数据填报、预警接收、随访记录查看 |
| 随访人员 | 社区网格员 | 随访任务执行、数据采集、预警处置 |
| 医生 | 社区医生 | 风险预警处理、在线问诊、医嘱管理 |
| 管理员 | 系统管理员 | 用户管理、网格配置、规则配置、数据统计 |

## 默认账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | 123456 | 管理员 |

## API 文档

后端启动后访问 Swagger 文档：http://localhost:8080/api/doc.html

## 数据库设计

系统包含 20 张数据表，其中 4 张树形结构表：

- 用户相关：sys_user, sys_role, sys_permission, sys_role_permission
- 网格管理：grid_community (树形), grid_worker
- 老年人相关：elderly_info, elderly_chronic_disease, family_binding
- 健康数据：health_record, medication_record, symptom_record
- 预警相关：alert_rule, alert_event, alert_handle
- 随访相关：followup_task, followup_record
- 基础数据：disease_type (树形), dict_data (树形), operation_log

## 页面规划

系统共计 50+ 页面：

- 家属端：12 页
- 随访人员端：14 页
- 医生端：12 页
- 系统管理端：14 页

## 开发规范

### 前端
- 组件命名：PascalCase
- 文件命名：kebab-case
- 使用 Composition API
- 使用 Element Plus 组件库

### 后端
- RESTful API 设计
- 统一响应格式
- JWT 认证
- 服务端分页

## License

MIT License
