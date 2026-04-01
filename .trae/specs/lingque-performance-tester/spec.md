# 灵雀性能压测助手 - Product Requirement Document

## Overview
- **Summary**: 灵雀性能压测助手是一款轻量级、可扩展、集成度高的内部性能压测工具，基于Java 21和Spring Boot开发，支持JMeter集成、Prometheus监控对接、一键式环境部署和自动化报告生成。
- **Purpose**: 解决现有开源压测工具（如JMeter）在二次开发、自动化集成、精细化并发控制以及与监控系统深度整合方面的不足，提升性能测试的效率、准确性和分析深度。
- **Target Users**: 测试工程师、开发工程师、运维工程师

## Goals
- 提升测试效率：通过一键式环境部署和自动化报告生成，将单次压测的准备和分析时间缩短50%以上
- 增强并发控制：实现对瞬时高并发和复杂负载模式（如渐进式并发）的精细化管理，模拟更真实的用户访问场景
- 深度定位瓶颈：将业务压测指标（TPS、响应时间）与系统资源指标（CPU、内存、GC）进行时间序列上的关联分析，直观定位性能瓶颈
- 支持持续集成：提供命令行与API接口，方便集成到CI/CD流水线中，实现版本的自动化性能回归测试

## Non-Goals (Out of Scope)
- 不支持除HTTP/HTTPS以外的协议（Dubbo、gRPC等）- 第一阶段仅支持HTTP
- 不提供复杂的图形化压测流程设计器
- 不支持分布式压测（多节点协作）
- 不实现自定义的监控数据采集Agent

## Background & Context
- 公司业务已采用微服务化架构，核心接口性能直接关系到用户体验和系统稳定性
- 现有开源压测工具（JMeter）虽功能强大，但在二次开发、自动化集成、精细化并发控制以及与监控系统深度整合方面存在不足
- 需要研发一款内部压测工具，满足业务发展对性能测试的更高要求

## Functional Requirements
- **FR-1**: 并发调度引擎 - 提供灵活的并发控制器，支持瞬时启动和渐进式启动两种负载模式
- **FR-2**: JMeter集成与动态脚本生成 - 根据用户配置动态生成.jmx脚本并执行，无需手动编写复杂脚本
- **FR-3**: 性能监控对接 - 在压测期间同步采集被测服务的性能指标（CPU、内存、GC等）
- **FR-4**: 压测报告生成 - 自动生成详细直观的Markdown格式测试报告，支持历史对比
- **FR-5**: 环境编排与部署 - 提供docker-compose.yml实现一键启动完整压测生态
- **FR-6**: Web前端界面 - 提供可视化操作界面，方便配置压测参数、查看实时进度和报告

## Non-Functional Requirements
- **NFR-1**: 压测引擎自身开销不超过被测服务资源消耗的10%
- **NFR-2**: 单节点压测工具至少支持500并发线程的稳定运行
- **NFR-3**: 解析10万条记录的.jtl文件时间控制在5秒以内
- **NFR-4**: 当被测服务不可用或超时时，压测引擎应能优雅记录错误，不导致主进程崩溃
- **NFR-5**: 确保多线程环境下数据统计的准确性

## Constraints
- **Technical**: Java 21, Spring Boot 3.x, MySQL 8.x, JMeter Core API, Docker, Docker Compose
- **Business**: MySQL密码为Abc2123qwe，需集成Prometheus和Grafana监控
- **Dependencies**: JMeter Core API, Apache Commons, Prometheus Java Client, MySQL Connector/J

## Assumptions
- 用户已安装Docker和Docker Compose环境
- 被测服务已暴露Prometheus指标端点
- MySQL数据库服务可用或通过Docker容器启动
- JDK 21已正确配置

## Acceptance Criteria

### AC-1: 并发调度引擎支持两种负载模式
- **Given**: 用户已配置压测参数
- **When**: 用户选择瞬时启动模式
- **Then**: 所有线程在同一时刻启动，模拟突发流量场景
- **Verification**: `programmatic`

### AC-2: 并发调度引擎支持渐进式启动
- **Given**: 用户已配置压测参数和ramp-up时间
- **When**: 用户选择渐进式启动模式
- **Then**: 线程在配置的ramp-up时间内均匀启动
- **Verification**: `programmatic`

### AC-3: JMeter动态脚本生成
- **Given**: 用户提供接口信息（URL、Method、Header、Body）和并发配置
- **When**: 系统生成.jmx脚本
- **Then**: 脚本包含正确的线程组、HTTP取样器配置
- **Verification**: `programmatic`

### AC-4: 压测结果解析与指标计算
- **Given**: 压测已完成并生成.jtl结果文件
- **When**: 系统解析结果文件
- **Then**: 正确计算总请求数、错误请求数、TPS、平均响应时间、响应时间分位数、错误率
- **Verification**: `programmatic`

### AC-5: Prometheus监控指标采集
- **Given**: 压测正在进行，被测服务暴露Prometheus端点
- **When**: 系统定时拉取监控数据
- **Then**: 成功采集CPU使用率、内存使用量、GC次数等指标
- **Verification**: `programmatic`

### AC-6: Markdown报告生成
- **Given**: 压测已完成，所有数据已收集
- **When**: 系统生成报告
- **Then**: 生成结构清晰的Markdown格式报告，包含基本信息、配置、指标汇总、监控数据、瓶颈分析建议
- **Verification**: `human-judgment`

### AC-7: Docker Compose一键部署
- **Given**: 用户已安装Docker和Docker Compose
- **When**: 用户执行docker-compose up
- **Then**: 成功启动压测工具、Mock服务、Prometheus和Grafana四个容器
- **Verification**: `programmatic`

### AC-8: Web前端界面功能完整
- **Given**: 后端服务已启动
- **When**: 用户访问Web界面
- **Then**: 可以配置压测参数、启动压测、查看实时进度和历史报告
- **Verification**: `human-judgment`

### AC-9: 数据持久化功能正常
- **Given**: MySQL数据库已连接
- **When**: 压测完成
- **Then**: 压测结果、配置参数等信息成功保存到数据库
- **Verification**: `programmatic`

## Open Questions
- [ ] 是否需要支持自定义的HTTP认证方式（如OAuth2、JWT）？
- [ ] 历史报告对比功能是否需要在Web界面中实现？
- [ ] 是否需要支持压测计划的保存和复用？
