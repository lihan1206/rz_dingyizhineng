# 鼎医智能问数系统 (Dingyi Intelligent Data Query System)

## 🛠 技术栈
- **Frontend**: Vue 3 + Vite + Element Plus + Tailwind CSS
- **Backend**: Java Spring Boot 3 + Spring Data JPA + MySQL
- **Database**: MySQL 8.0
- **Orchestration**: Docker Compose

## 🚀 启动指南 (How to Run)

### 1. 环境准备
确保您的本地环境已安装：
- Docker
- Docker Compose

### 2. 一键启动
在项目根目录下运行以下命令：
```bash
docker compose up --build
```

### 3. 访问系统
启动完成后，您可以通过浏览器访问：
- **前端地址**: [http://localhost:3000](http://localhost:3000)
- **默认管理员账户**: `admin` / `Admin@123`

## 💡 功能亮点
- **智能问数**: 支持通过中文自然语言查询医院科室、医生、患者及手术数据。
- **全栈管理**: 包含科室、医生、患者、手术、挂号预约、用户权限等 8 大核心管理模块。
- **安全审计**: 内置 RBAC 权限控制、高强度密码校验及操作审计日志。
- **规范设计**: 所有删除操作均配有统一设计的二次确认 UI，确保数据安全。
- **全容器化部署**: 前端 (Nginx)、后端 (Spring Boot)、数据库 (MySQL) 一键编排启动。

## 📝 示例查询
您可以尝试在“智能问数”模块输入：
- "查询所有科室"
- "有哪些医生？"
- "查看最近的手术记录"
- "患者基本信息统计"
- "挂号预约情况"
