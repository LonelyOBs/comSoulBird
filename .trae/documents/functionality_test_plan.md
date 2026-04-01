# 灵雀性能压测助手 - 功能测试计划

## 概述
使用公开的API接口（JSONPlaceholder）验证项目的各项功能是否正常工作。

## 测试目标
- 验证前端界面功能正常
- 验证压测配置功能正常
- 验证API调用功能正常
- 验证报告生成功能正常
- 发现并修复发现的问题

## 测试步骤

### 步骤1：检查服务状态
- 确认Mock服务运行在 http://localhost:8081
- 确认后端服务运行在 http://localhost:8082
- 确认前端服务运行在 http://localhost:3000
- 测试各服务健康检查端点

### 步骤2：使用JSONPlaceholder进行API测试
JSONPlaceholder提供公开的测试API，我们将使用：
- GET https://jsonplaceholder.typicode.com/todos/1
- GET https://jsonplaceholder.typicode.com/posts
- POST https://jsonplaceholder.typicode.com/posts

### 步骤3：前端功能验证
1. 访问前端界面 http://localhost:3000
2. 验证压测配置页面正常显示
3. 输入测试配置：
   - 测试名称：JSONPlaceholder测试
   - URL：https://jsonplaceholder.typicode.com/todos/1
   - Method：GET
   - 并发线程数：5
   - 循环次数：10
   - Ramp-up时间：2秒

### 步骤4：直接API调用测试（通过curl）
1. 测试创建压测任务API
2. 测试查询压测状态API
3. 测试获取历史报告API

### 步骤5：端到端测试
通过后端API执行一次完整的压测流程，验证：
- 压测任务创建成功
- 压测执行正常
- 结果解析正确
- 报告生成正常
- 数据库存储正常

## 需要验证的功能点

### 后端API功能
- [ ] POST /api/tests - 创建压测任务
- [ ] GET /api/tests/{testUuid}/status - 查询压测状态
- [ ] GET /api/tests/{testUuid}/report - 获取报告
- [ ] GET /api/tests - 获取历史报告列表

### 前端功能
- [ ] 压测配置页面正常显示
- [ ] 表单验证功能正常
- [ ] 压测启动功能正常
- [ ] 进度显示功能正常
- [ ] 历史报告列表正常
- [ ] 报告详情页面正常

### 核心业务功能
- [ ] JMeter脚本生成
- [ ] HTTP请求配置
- [ ] 并发参数配置
- [ ] 结果解析
- [ ] Markdown报告生成
- [ ] 数据持久化

## 测试数据

### 测试配置示例1 - GET请求
```json
{
  "testName": "JSONPlaceholder GET测试",
  "httpRequest": {
    "url": "https://jsonplaceholder.typicode.com/todos/1",
    "method": "GET",
    "headers": {},
    "connectTimeout": 5000,
    "responseTimeout": 10000
  },
  "concurrency": {
    "threadCount": 5,
    "rampUpSeconds": 2,
    "loopCount": 5,
    "instantStart": false
  }
}
```

### 测试配置示例2 - POST请求
```json
{
  "testName": "JSONPlaceholder POST测试",
  "httpRequest": {
    "url": "https://jsonplaceholder.typicode.com/posts",
    "method": "POST",
    "headers": {
      "Content-Type": "application/json"
    },
    "body": "{\"title\":\"foo\",\"body\":\"bar\",\"userId\":1}",
    "connectTimeout": 5000,
    "responseTimeout": 10000
  },
  "concurrency": {
    "threadCount": 3,
    "rampUpSeconds": 1,
    "loopCount": 3,
    "instantStart": false
  }
}
```

## 风险和应对措施

- **风险1：JMeter未正确配置** - 应对：检查jmeter文件夹是否在正确位置，验证权限
- **风险2：网络连接问题** - 应对：使用本地Mock服务作为备选测试目标
- **风险3：端口或防火墙限制** - 应对：确认所有服务正常运行，检查网络连接
- **风险4：功能缺陷** - 应对：及时修复发现的问题，重新测试

## 测试顺序
1. 服务健康检查
2. 直接API测试
3. 简单GET请求压测
4. 前端功能验证
5. 完整端到端测试
