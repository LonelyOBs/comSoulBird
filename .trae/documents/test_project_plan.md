# 灵雀性能压测助手 - 项目测试计划

## 概述
测试灵雀性能压测助手项目能否正常运行，包括后端、前端、Mock服务的构建和启动。

## 测试目标
- 验证Java环境和Maven工具可用
- 验证后端服务能正常构建和启动
- 验证Mock服务能正常构建和启动
- 验证前端项目依赖安装和构建
- 验证基本功能正常工作

## 测试步骤

### 步骤1：检查开发环境
- 检查Java版本（要求JDK 21）
- 检查Maven版本
- 检查Node.js和npm版本
- 记录环境信息

### 步骤2：构建后端服务
- 进入backend目录
- 运行Maven构建命令
- 验证构建成功
- 检查生成的jar包

### 步骤3：构建Mock服务
- 进入mock-service目录
- 运行Maven构建命令
- 验证构建成功
- 检查生成的jar包

### 步骤4：前端项目准备
- 进入frontend目录
- 安装npm依赖
- 验证依赖安装成功

### 步骤5：传统方式启动（备选方案）
- 启动MySQL数据库（可选，使用Docker）
- 启动Mock服务
- 启动后端服务
- 验证服务健康检查端点

### 步骤6：Docker方式启动（首选方案）
- 检查Docker是否运行
- 尝试docker-compose build
- 尝试docker-compose up -d
- 检查各服务容器状态
- 验证各服务可访问

## 潜在风险和应对措施
- **风险1：Java版本不匹配** - 应对：使用系统安装的Java 21或指定正确的JAVA_HOME
- **风险2：Maven依赖下载失败** - 应对：检查网络连接，配置Maven镜像源
- **风险3：Docker不可用** - 应对：采用传统方式分别启动各服务
- **风险4：端口冲突** - 应对：检查端口占用，修改配置或关闭占用程序
- **风险5：前端npm安装失败** - 应对：使用淘宝镜像或检查网络连接

## 文件和模块检查
- backend/pom.xml - 检查依赖配置
- backend/src/main/resources/application.yml - 检查配置
- mock-service/pom.xml - 检查Mock服务配置
- frontend/package.json - 检查前端依赖
- docker-compose.yml - 检查Docker编排配置
