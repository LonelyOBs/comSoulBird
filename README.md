# 灵雀性能压测助手

灵雀性能压测助手是一款轻量级、可扩展、集成度高的内部性能压测工具，基于Java 21和Spring Boot开发，支持JMeter集成、Prometheus监控对接、一键式环境部署和自动化报告生成。

## 功能特性

- 🚀 **并发调度引擎**：支持瞬时启动和渐进式启动两种负载模式
- 📊 **JMeter集成**：动态生成.jmx脚本，无需手动编写复杂脚本
- 📈 **性能监控**：集成Prometheus，实时采集CPU、内存、GC等指标
- 📋 **自动报告**：自动生成Markdown格式的详细性能测试报告
- 🐳 **一键部署**：基于Docker Compose，完整的压测生态一键启动
- 🎨 **Web界面**：直观易用的React前端界面

## 技术栈

### 后端
- Java 21
- Spring Boot 3.3.0
- Spring Data JPA
- MySQL 8.0
- JMeter Core API
- Prometheus Client

### 前端
- React 18
- TypeScript
- Vite
- Ant Design 5
- React Router 6

### 监控与部署
- Prometheus
- Grafana
- Docker
- Docker Compose

## 快速开始

### 前置要求

- Docker 20.10+
- Docker Compose 2.0+
- JMeter 5.6.3（需要下载并解压到项目根目录的jmeter文件夹）

### 1. 下载JMeter

```bash
# 下载JMeter
wget https://archive.apache.org/dist/jmeter/binaries/apache-jmeter-5.6.3.tgz
# 或从官网下载

# 解压
tar -xzf apache-jmeter-5.6.3.tgz
mv apache-jmeter-5.6.3 jmeter
```

### 2. 启动所有服务

```bash
docker-compose up -d
```

### 3. 访问应用

- 前端界面：http://localhost:3000
- 后端API：http://localhost:8080
- Mock服务：http://localhost:8081
- Prometheus：http://localhost:9090
- Grafana：http://localhost:3001（用户名/密码：admin/admin）

### 4. 停止服务

```bash
docker-compose down
```

## 项目结构

```
comSoulBird/
├── backend/                 # 后端服务
│   ├── src/
│   │   └── main/
│   │       ├── java/com/lingque/performance/
│   │       │   ├── controller/   # REST控制器
│   │       │   ├── service/      # 业务服务
│   │       │   ├── model/        # 实体模型
│   │       │   ├── repository/   # 数据访问
│   │       │   └── config/       # 配置类
│   │       └── resources/
│   └── pom.xml
├── mock-service/           # Mock被测服务
│   ├── src/
│   └── pom.xml
├── frontend/               # 前端应用
│   ├── src/
│   │   ├── pages/         # 页面组件
│   │   ├── services/      # API服务
│   │   └── main.tsx
│   └── package.json
├── monitoring/             # 监控配置
│   ├── prometheus.yml
│   └── grafana/
├── docker-compose.yml
└── README.md
```

## 核心模块说明

### 1. JmxScriptGenerator
动态生成JMeter测试脚本，支持配置HTTP请求、并发参数等。

### 2. JtlResultParser
解析JMeter生成的.jtl结果文件，计算TPS、响应时间分位数等关键指标。

### 3. PerformanceTestService
核心协调服务，负责启动压测、监控进度、生成报告。

### 4. ReportGenerator
生成结构化的Markdown格式测试报告。

### 5. PrometheusMetricsCollector
定时从Prometheus拉取监控指标，与压测数据关联分析。

## API文档

### 启动压测
```http
POST /api/tests
Content-Type: application/json

{
  "testName": "测试压测",
  "httpRequest": {
    "url": "http://localhost:8081/api/hello",
    "method": "GET",
    "headers": {},
    "connectTimeout": 5000,
    "responseTimeout": 10000
  },
  "concurrency": {
    "threadCount": 10,
    "rampUpSeconds": 5,
    "loopCount": 10,
    "instantStart": false
  }
}
```

### 查询压测状态
```http
GET /api/tests/{testUuid}/status
```

### 获取报告
```http
GET /api/tests/{testUuid}/report
```

### 获取历史报告列表
```http
GET /api/tests
```

## 开发指南

### 后端开发

```bash
cd backend
# 使用Maven构建
./mvnw clean package
# 运行（需要先启动MySQL）
./mvnw spring-boot:run
```

### 前端开发

```bash
cd frontend
# 安装依赖
npm install
# 开发模式
npm run dev
# 构建
npm run build
```

## 许可证

MIT License

## 联系方式

如有问题或建议，请提交Issue。
