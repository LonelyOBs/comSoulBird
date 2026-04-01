# 灵雀性能压测助手 - The Implementation Plan (Decomposed and Prioritized Task List)

## [ ] Task 1: 初始化后端项目结构
- **Priority**: P0
- **Depends On**: None
- **Description**: 
  - 创建Spring Boot 3.x项目，使用Java 21
  - 配置Maven依赖（Spring Web, Spring Data JPA, MySQL Driver, JMeter Core API等）
  - 配置application.yml，设置MySQL连接（密码：Abc2123qwe）
  - 创建基础的包结构（controller, service, model, repository, config, util）
- **Acceptance Criteria Addressed**: AC-9
- **Test Requirements**:
  - `programmatic` TR-1.1: Spring Boot项目能正常启动
  - `programmatic` TR-1.2: MySQL数据库连接配置正确
- **Notes**: 使用最新稳定版Spring Boot 3.x

## [ ] Task 2: 数据库设计与实体类创建
- **Priority**: P0
- **Depends On**: Task 1
- **Description**: 
  - 创建performance_report表的JPA实体类
  - 创建monitor_metrics表的JPA实体类
  - 创建对应的Repository接口
  - 配置数据库自动建表（ddl-auto: update）
- **Acceptance Criteria Addressed**: AC-9
- **Test Requirements**:
  - `programmatic` TR-2.1: 数据库表自动创建成功
  - `programmatic` TR-2.2: Repository接口基本CRUD操作正常
- **Notes**: 使用Spring Data JPA简化数据访问

## [ ] Task 3: 实现JMeter动态脚本生成模块
- **Priority**: P0
- **Depends On**: Task 1
- **Description**: 
  - 创建JmxScriptGenerator服务类
  - 实现根据接口配置（URL、Method、Header、Body）生成.jmx脚本
  - 实现并发配置（线程数、ramp-up时间、循环次数）的脚本化
  - 添加超时控制配置
- **Acceptance Criteria Addressed**: AC-3
- **Test Requirements**:
  - `programmatic` TR-3.1: 生成的.jmx脚本结构正确
  - `programmatic` TR-3.2: 脚本包含所有必要的配置项
- **Notes**: 使用JMeter Java API进行脚本生成

## [ ] Task 4: 实现JMeter执行引擎
- **Priority**: P0
- **Depends On**: Task 3
- **Description**: 
  - 创建JmeterExecutor服务类
  - 实现通过Java代码调用JMeter命令行执行脚本
  - 实现进度监听，实时捕获执行日志
  - 处理执行异常，确保优雅失败
- **Acceptance Criteria Addressed**: AC-3, AC-4
- **Test Requirements**:
  - `programmatic` TR-4.1: JMeter脚本能正常执行
  - `programmatic` TR-4.2: 执行进度能正确捕获
  - `programmatic` TR-4.3: 异常情况处理正确

## [ ] Task 5: 实现JTL结果解析模块
- **Priority**: P0
- **Depends On**: Task 4
- **Description**: 
  - 创建JtlResultParser服务类
  - 实现解析.jtl结果文件
  - 计算关键性能指标：总请求数、错误请求数、TPS、平均响应时间、响应时间分位数（90th、95th、99th）、错误率
  - 确保10万条记录解析时间<5秒
- **Acceptance Criteria Addressed**: AC-4
- **Test Requirements**:
  - `programmatic` TR-5.1: 所有性能指标计算正确
  - `programmatic` TR-5.2: 解析10万条记录时间<5秒
- **Notes**: 使用高效的文件读取和解析方式

## [ ] Task 6: 实现并发调度引擎
- **Priority**: P0
- **Depends On**: Task 1
- **Description**: 
  - 创建ConcurrencyScheduler服务类
  - 实现瞬时启动模式（使用CountDownLatch）
  - 实现渐进式启动模式（配置ramp-up时间）
  - 使用AtomicLong和ConcurrentHashMap确保线程安全
  - 添加超时控制
- **Acceptance Criteria Addressed**: AC-1, AC-2
- **Test Requirements**:
  - `programmatic` TR-6.1: 瞬时启动模式工作正常
  - `programmatic` TR-6.2: 渐进式启动模式工作正常
  - `programmatic` TR-6.3: 多线程环境下数据统计准确

## [ ] Task 7: 实现Prometheus监控对接模块
- **Priority**: P1
- **Depends On**: Task 1
- **Description**: 
  - 创建PrometheusMetricsCollector服务类
  - 实现通过HTTP API定时拉取Prometheus数据（每5秒）
  - 采集关键指标：CPU使用率、内存使用量、GC次数
  - 将监控数据与压测时间轴对齐
- **Acceptance Criteria Addressed**: AC-5
- **Test Requirements**:
  - `programmatic` TR-7.1: Prometheus数据能正常拉取
  - `programmatic` TR-7.2: 关键指标采集正确
  - `programmatic` TR-7.3: 数据时间轴对齐正确

## [ ] Task 8: 实现Markdown报告生成模块
- **Priority**: P1
- **Depends On**: Task 5, Task 7
- **Description**: 
  - 创建ReportGenerator服务类
  - 生成结构清晰的Markdown格式报告
  - 报告内容包括：基本信息、压测配置、性能指标汇总、响应时间分布、监控指标、瓶颈分析建议
- **Acceptance Criteria Addressed**: AC-6
- **Test Requirements**:
  - `human-judgement` TR-8.1: Markdown报告结构清晰、内容完整
  - `human-judgement` TR-8.2: 关键数据突出显示、易于阅读
- **Notes**: 报告应便于在Wiki或Git仓库中归档

## [ ] Task 9: 实现后端REST API
- **Priority**: P1
- **Depends On**: Task 2, Task 4, Task 5, Task 7, Task 8
- **Description**: 
  - 创建PerformanceTestController控制器
  - 实现创建压测任务API
  - 实现启动压测API
  - 实现查询压测进度API
  - 实现获取压测报告API
  - 实现历史报告列表API
- **Acceptance Criteria Addressed**: AC-8, AC-9
- **Test Requirements**:
  - `programmatic` TR-9.1: 所有API端点正常工作
  - `programmatic` TR-9.2: API返回数据格式正确

## [ ] Task 10: 创建Mock被测服务
- **Priority**: P1
- **Depends On**: Task 1
- **Description**: 
  - 创建独立的Spring Boot Mock服务模块
  - 实现简单的REST API接口
  - 集成Spring Boot Actuator暴露Prometheus指标
  - 添加可控的延迟和错误模拟功能
- **Acceptance Criteria Addressed**: AC-7
- **Test Requirements**:
  - `programmatic` TR-10.1: Mock服务能正常启动
  - `programmatic` TR-10.2: Prometheus指标正常暴露

## [ ] Task 11: 初始化前端项目
- **Priority**: P1
- **Depends On**: None
- **Description**: 
  - 使用Vite + React + TypeScript创建前端项目
  - 配置项目结构（components, pages, services, utils等）
  - 配置路由（React Router）
  - 配置UI组件库（如Ant Design或Material-UI）
  - 配置API请求客户端（Axios）
- **Acceptance Criteria Addressed**: AC-8
- **Test Requirements**:
  - `programmatic` TR-11.1: 前端项目能正常启动
  - `human-judgement` TR-11.2: 项目结构合理

## [ ] Task 12: 实现前端压测配置页面
- **Priority**: P1
- **Depends On**: Task 11
- **Description**: 
  - 创建压测配置表单组件
  - 支持配置接口信息（URL、Method、Header、Body）
  - 支持配置并发参数（线程数、ramp-up时间、循环次数）
  - 支持选择负载模式（瞬时/渐进式）
  - 实现表单验证
- **Acceptance Criteria Addressed**: AC-8
- **Test Requirements**:
  - `human-judgement` TR-12.1: 配置界面直观易用
  - `programmatic` TR-12.2: 表单验证功能正常

## [ ] Task 13: 实现前端压测进度与报告页面
- **Priority**: P1
- **Depends On**: Task 11, Task 12
- **Description**: 
  - 创建实时进度展示组件
  - 创建报告展示组件（Markdown渲染）
  - 创建历史报告列表组件
  - 实现报告查看功能
- **Acceptance Criteria Addressed**: AC-8
- **Test Requirements**:
  - `human-judgement` TR-13.1: 进度展示清晰直观
  - `human-judgement` TR-13.2: 报告展示美观易读

## [ ] Task 14: 创建Docker Compose配置
- **Priority**: P2
- **Depends On**: Task 1, Task 10
- **Description**: 
  - 创建docker-compose.yml文件
  - 配置压测工具服务
  - 配置Mock服务
  - 配置Prometheus服务
  - 配置Grafana服务
  - 配置网络和数据卷
- **Acceptance Criteria Addressed**: AC-7
- **Test Requirements**:
  - `programmatic` TR-14.1: docker-compose up能成功启动所有服务
  - `programmatic` TR-14.2: 服务之间网络连通正常

## [ ] Task 15: 创建Docker镜像构建文件
- **Priority**: P2
- **Depends On**: Task 1, Task 10, Task 11
- **Description**: 
  - 为后端服务创建Dockerfile
  - 为Mock服务创建Dockerfile
  - 为前端服务创建Dockerfile（或集成到后端）
  - 创建.dockerignore文件
- **Acceptance Criteria Addressed**: AC-7
- **Test Requirements**:
  - `programmatic` TR-15.1: Docker镜像构建成功
  - `programmatic` TR-15.2: 镜像体积合理

## [ ] Task 16: 配置Prometheus和Grafana
- **Priority**: P2
- **Depends On**: Task 14
- **Description**: 
  - 创建Prometheus配置文件（prometheus.yml）
  - 配置抓取目标（压测工具、Mock服务）
  - 创建Grafana数据源配置
  - 创建Grafana仪表盘JSON配置
- **Acceptance Criteria Addressed**: AC-7
- **Test Requirements**:
  - `programmatic` TR-16.1: Prometheus能正常抓取数据
  - `programmatic` TR-16.2: Grafana仪表盘展示正常

## [ ] Task 17: 集成测试与端到端测试
- **Priority**: P2
- **Depends On**: Task 9, Task 13
- **Description**: 
  - 编写后端集成测试
  - 编写前端组件测试
  - 编写端到端测试（完整压测流程）
  - 确保所有测试通过
- **Acceptance Criteria Addressed**: All ACs
- **Test Requirements**:
  - `programmatic` TR-17.1: 所有单元测试通过
  - `programmatic` TR-17.2: 集成测试通过
  - `programmatic` TR-17.3: 端到端测试通过

## [ ] Task 18: 文档编写与项目收尾
- **Priority**: P2
- **Depends On**: Task 17
- **Description**: 
  - 编写README.md
  - 编写快速开始指南
  - 编写API文档
  - 创建启动脚本
- **Acceptance Criteria Addressed**: AC-7
- **Test Requirements**:
  - `human-judgement` TR-18.1: 文档清晰完整
  - `programmatic` TR-18.2: 启动脚本工作正常
