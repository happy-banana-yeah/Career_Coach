# Implementation Plan: Career Coach 预约系统

**Branch**: `001-booking-system` | **Date**: 2025-12-01 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `/specs/001-booking-system/spec.md`

**Note**: This template is filled in by the `/speckit.plan` command. See `.specify/templates/commands/plan.md` for the execution workflow.

## Summary

实现一个Career Coach预约系统,核心功能包括:接收Cal.com的Webhook回调并保存预约记录、提供用户查询自己的预约列表、生成Cal.com预约链接、处理预约取消流程。系统采用Spring Boot + MyBatis + MySQL的经典三层架构,优先满足演示需求,避免过度设计。

## Technical Context

**Language/Version**: Java 17+  
**Primary Dependencies**: Spring Boot 3.x (Spring Web, Spring Boot Starter), MyBatis Spring Boot Starter, MySQL Connector  
**Storage**: MySQL 8.0  
**Testing**: JUnit 5 (可选,演示环境不强制要求)  
**Target Platform**: 本地开发环境 (macOS/Linux/Windows), 通过ngrok暴露Webhook端点供Cal.com回调  
**Project Type**: Web (单体后端服务,无独立前端)  
**Performance Goals**: Webhook接收处理<1秒,查询接口响应<2秒,演示环境单用户场景  
**Constraints**: 
- API无需鉴权机制(通过参数传递userId)
- 不使用JPA/Hibernate,仅使用MyBatis
- 避免引入缓存、消息队列等复杂组件
- 优先满足演示需求,不追求生产级性能优化  
**Scale/Scope**: 演示环境,预估<100条预约记录,单导师,不考虑高并发

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

### 简洁优先 (Simplicity First)
- ✅ **通过**: 采用单体Spring Boot应用,经典三层架构(Controller-Service-Mapper)
- ✅ **通过**: 不引入微服务、消息队列、缓存等复杂架构
- ✅ **通过**: API设计直接,通过参数传递userId,无需OAuth/JWT等认证机制
- ✅ **通过**: 聚焦核心功能:Webhook接收、预约查询、预约链接生成、取消预约

### 演示驱动 (Demo-Driven)
- ✅ **通过**: 所有4个API端点均可通过Postman/curl直接调用
- ✅ **通过**: 无需前端,通过HTTP工具演示完整业务流程
- ✅ **通过**: 使用ngrok暴露本地Webhook端点,可接收Cal.com真实回调
- ✅ **通过**: 提供清晰的README,包含启动步骤和API调用示例

### 安全基线 (Security Baseline)
- ✅ **通过**: MyBatis全部使用参数化查询(`#{param}`),禁止字符串拼接
- ✅ **通过**: 对userId、bookingId等输入进行非空验证
- ✅ **通过**: 如有动态排序需求,使用白名单验证(当前需求按时间倒序,无动态排序参数)
- ✅ **通过**: 数据库配置使用application.yml,敏感信息通过环境变量注入

### 数据完整性 (Data Integrity)
- ✅ **通过**: 严格遵循状态流转:PENDING → BOOKING_CREATED → (BOOKING_CANCELLED | MEETING_ENDED | NO_SHOW)
- ✅ **通过**: 使用MySQL枚举类型约束预约状态
- ✅ **通过**: 记录created_at和updated_at时间戳
- ✅ **通过**: Webhook接收基于Cal.com预约ID实现幂等性(插入前检查是否存在)

### API优先 (API First)
- ✅ **通过**: 严格按照需求定义4个API端点:
  - `POST /api/booking-url` - 获取预约链接
  - `GET /api/bookings?userId=xxx` - 查询我的预约
  - `POST /api/bookings/cancel` - 取消预约(返回取消URL)
  - `POST /api/webhook/cal` - 接收Cal.com回调
- ✅ **通过**: 使用统一Result响应包装类,包含成功/失败标识和错误信息
- ✅ **通过**: 使用标准HTTP状态码(200/400/500)

### 技术栈锁定
- ✅ **通过**: Java 17+
- ✅ **通过**: Spring Boot 3.x + MyBatis
- ✅ **通过**: MySQL 8.0
- ✅ **通过**: Gradle构建工具

### 代码组织
- ✅ **通过**: 单模块项目,采用经典三层架构
- ✅ **通过**: 包结构遵循约定:controller/service/mapper/model/dto

### 质量门槛
- ✅ **通过**: 必须通过启动检查、数据库连接、API可达性、Webhook测试、数据持久化
- ✅ **通过**: 提供README.md、schema.sql、application.yml配置说明

**GATE RESULT**: ✅ **PASS** - 所有宪章原则均满足,无违反项,可进入Phase 0研究阶段

---

### Re-check After Phase 1 Design

**日期**: 2025-12-01  
**检查点**: Phase 1 设计完成后

经过数据模型设计、API契约定义和快速开始指南编写,重新评估宪章合规性:

#### 简洁优先 (Simplicity First)
- ✅ **通过**: 数据模型采用单表设计,无外键关系,满足演示需求
- ✅ **通过**: API设计直接,无需复杂的认证授权流程
- ✅ **通过**: 未引入额外的抽象层或设计模式(如Repository模式)

#### 演示驱动 (Demo-Driven)
- ✅ **通过**: OpenAPI规范完整,所有端点均可通过工具调用
- ✅ **通过**: quickstart.md提供5分钟快速启动和15分钟完整演示流程
- ✅ **通过**: 包含模拟Webhook测试方案,无需真实Cal.com账户即可演示

#### 安全基线 (Security Baseline)
- ✅ **通过**: 数据模型中所有查询均设计为参数化查询(#{param})
- ✅ **通过**: API契约中明确字段验证规则(非空、格式检查)
- ✅ **通过**: 无动态排序需求,避免SQL注入风险

#### 数据完整性 (Data Integrity)
- ✅ **通过**: 数据库schema使用ENUM约束状态,UNIQUE约束防重复
- ✅ **通过**: 数据模型文档明确状态流转规则和验证逻辑
- ✅ **通过**: 幂等性设计清晰,通过cal_booking_id实现

#### API优先 (API First)
- ✅ **通过**: OpenAPI 3.0规范完整,包含所有请求/响应示例
- ✅ **通过**: 统一Result包装类设计,错误处理清晰
- ✅ **通过**: HTTP状态码使用规范(200/400/500)

**Phase 1 GATE RESULT**: ✅ **PASS** - 设计符合所有宪章原则,可进入实现阶段(Phase 2)

## Project Structure

### Documentation (this feature)

```text
specs/001-booking-system/
├── spec.md              # Feature specification (already exists)
├── plan.md              # This file (/speckit.plan command output)
├── research.md          # Phase 0 output (/speckit.plan command)
├── data-model.md        # Phase 1 output (/speckit.plan command)
├── quickstart.md        # Phase 1 output (/speckit.plan command)
├── contracts/           # Phase 1 output (/speckit.plan command)
│   └── booking-api.yaml # OpenAPI 3.0 specification
└── tasks.md             # Phase 2 output (/speckit.tasks command - NOT created by /speckit.plan)
```

### Source Code (repository root)

```text
src/
├── main/
│   ├── java/
│   │   └── org/
│   │       └── example/
│   │           └── careercoach/
│   │               ├── CareerCoachApplication.java  # Spring Boot main class
│   │               ├── controller/
│   │               │   ├── BookingController.java   # 预约相关API
│   │               │   └── WebhookController.java   # Cal.com webhook接收
│   │               ├── service/
│   │               │   ├── BookingService.java      # 预约业务逻辑
│   │               │   └── WebhookService.java      # Webhook处理逻辑
│   │               ├── mapper/
│   │               │   └── BookingMapper.java       # MyBatis数据访问接口
│   │               ├── model/
│   │               │   ├── Booking.java             # 预约实体类
│   │               │   └── BookingStatus.java       # 预约状态枚举
│   │               └── dto/
│   │                   ├── BookingUrlRequest.java   # 获取预约链接请求
│   │                   ├── BookingUrlResponse.java  # 预约链接响应
│   │                   ├── CancelBookingRequest.java # 取消预约请求
│   │                   ├── WebhookPayload.java      # Cal.com webhook数据
│   │                   └── Result.java              # 统一响应包装类
│   └── resources/
│       ├── application.yml                          # Spring Boot配置
│       ├── mapper/
│       │   └── BookingMapper.xml                    # MyBatis SQL映射
│       └── schema.sql                               # 数据库初始化脚本
│
└── test/
    └── java/
        └── org/
            └── example/
                └── careercoach/
                    ├── controller/
                    │   └── BookingControllerTest.java # API集成测试(可选)
                    └── service/
                        └── BookingServiceTest.java    # 业务逻辑单元测试(可选)
```

**Structure Decision**: 
采用单体Web应用架构,因为:
1. 需求明确为后端服务,无需独立前端项目
2. 演示环境无需移动端或多端支持
3. 功能模块简单(预约管理),不需要拆分微服务
4. 经典三层架构足够清晰,便于演示和理解

## Complexity Tracking

**无违反项** - 当前设计完全符合宪章所有原则,无需复杂性豁免。
