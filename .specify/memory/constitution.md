# Career Coach Constitution

<!--
Sync Impact Report:
- Version: 0.0.0 → 1.0.0 (Initial constitution creation)
- New sections added:
  * 简洁优先 (Simplicity First)
  * 演示驱动 (Demo-Driven)
  * 安全基线 (Security Baseline)
  * 数据完整性 (Data Integrity)
  * API优先 (API First)
  * 开发约束
  * 质量门槛
- Templates Status:
  ✅ plan-template.md - reviewed, aligned with constitution
  ✅ spec-template.md - reviewed, aligned with constitution
  ✅ tasks-template.md - reviewed, aligned with constitution
- Follow-up: None
-->

## 核心原则 (Core Principles)

### I. 简洁优先 (Simplicity First)

**最简实现,满足演示需求即可。** 本项目的最终交付目标是可运行的演示录屏,而非生产级系统。

- 必须避免过度设计:不引入不必要的抽象层、设计模式、框架
- 必须优先选择最直接的实现方式
- 必须聚焦核心功能:预约、查询、取消、Webhook接收
- 可以使用Mock数据简化非核心流程(如真实支付)
- 禁止引入微服务、消息队列、缓存等复杂架构,除非绝对必要

**理由**: 交付物是演示录屏,复杂设计会增加开发成本而不产生演示价值。

### II. 演示驱动 (Demo-Driven)

**所有功能必须可演示。** 开发优先级由演示场景决定,而非技术完备性。

- 必须优先实现用户可见的功能流程
- 必须确保每个API都可通过工具(Postman/curl)直接调用
- API无需鉴权机制(通过参数传递userId即可)
- 必须提供清晰的本地运行说明
- 必须可通过简单步骤启动服务并演示完整流程

**理由**: 演示录屏需要展示端到端的业务流程,技术细节对演示无价值。

### III. 安全基线 (Security Baseline)

**必须遵守SQL注入防护规则。** 尽管项目简化,安全底线不可突破。

- 必须使用MyBatis参数化查询(`#{param}`),禁止字符串拼接
- 必须对所有用户输入进行基本验证(非空、格式检查)
- 必须对动态排序字段使用白名单验证
- 数据库连接必须使用环境变量配置,不硬编码密码

**理由**: 即使是演示项目,SQL注入等安全漏洞也会造成严重问题,且修复成本低。

### IV. 数据完整性 (Data Integrity)

**预约状态流转必须严格。** 状态管理是业务核心,必须准确。

- 必须严格遵循状态定义:PENDING → BOOKING_CREATED → (BOOKING_CANCELLED | MEETING_ENDED | NO_SHOW)
- 必须通过数据库约束保证状态枚举值的合法性
- 必须记录关键状态变更的时间戳
- Webhook接收必须幂等处理(防止重复事件)

**理由**: 预约状态直接影响用户体验,状态混乱会导致演示失败。

### V. API优先 (API First)

**API设计必须符合需求规格。** 接口是前端集成的契约。

- 必须严格按照需求文档定义接口路径和参数
  - `POST /api/booking-url` - 获取预约链接
  - `GET /api/bookings?userId=xxx` - 查询我的预约
  - `POST /api/bookings/cancel` - 取消预约
  - `POST /api/webhook/cal` - 接收Cal.com回调
- 必须返回明确的成功/失败响应,包含错误信息
- 必须使用标准HTTP状态码(200成功,400客户端错误,500服务器错误)
- 响应格式必须统一(建议使用通用Result包装类)

**理由**: API是演示的核心界面,接口不一致会导致演示失败。

## 开发约束

### 技术栈锁定

- **语言**: Java 17+
- **框架**: Spring Boot 3.x (Spring Web, MyBatis)
- **数据库**: MySQL 8.0
- **构建工具**: Gradle
- **集成**: Cal.com Webhook

**不允许**:引入其他持久化框架(JPA/Hibernate)、其他数据库、其他构建工具

**理由**: 技术栈已在需求中明确,变更会增加不必要的复杂度。

### 代码组织

- 采用经典三层架构:Controller → Service → Mapper
- 包结构:
  ```
  org.example.careercoach
  ├── controller/  # REST接口层
  ├── service/     # 业务逻辑层
  ├── mapper/      # MyBatis数据访问层
  ├── model/       # 实体类和枚举
  └── dto/         # 数据传输对象
  ```
- 单模块项目,禁止拆分多模块

**理由**: 简单清晰的分层便于理解和演示,多模块会增加复杂度。

### 数据库规范

- 表名小写下划线分隔(如`booking_records`)
- 必须包含`created_at`和`updated_at`时间戳字段
- 主键必须使用自增ID
- 必须为外键字段添加索引(如`user_id`)
- 必须使用`VARCHAR(255)`存储邮箱和姓名

**理由**: 统一的命名和字段设计降低出错概率。

## 质量门槛

### 必须通过的检查

1. **启动检查**: 执行`./gradlew bootRun`后服务能正常启动
2. **数据库连接**: 能成功连接本地MySQL并创建表结构
3. **API可达性**: 所有4个API端点都能通过HTTP工具访问
4. **Webhook测试**: 能接收并解析Cal.com的模拟回调数据
5. **数据持久化**: 预约记录能正确保存到数据库并可查询

### 可选的检查

- 单元测试(不强制,除非有助于演示)
- 集成测试(不强制,除非有助于演示)
- 代码覆盖率(不强制)

**理由**: 演示不需要测试证明,功能可用即可。

### 文档要求

- 必须提供`README.md`:包含启动步骤、环境要求、API调用示例
- 必须提供数据库初始化脚本(`schema.sql`)
- 必须提供`application.yml`配置说明
- 可选:提供Postman collection方便测试

**理由**: 演示录屏需要清晰的操作步骤说明。

## 治理 (Governance)

### 开发流程

1. 按照需求文档开发核心功能
2. 优先完成数据库设计和Webhook接收
3. 再实现三个对外API
4. 本地验证完整流程
5. 录制演示视频

### 变更原则

- 本宪章定义的原则优先于个人偏好
- 简洁性原则优先于技术完美性
- 演示需求优先于扩展性需求
- 如需偏离原则,必须有明确理由并记录

### 复杂度控制

如果违反以下任一条,必须提供书面理由:

- 引入新的外部依赖
- 添加新的设计模式或抽象层
- 拆分多模块
- 引入异步处理或消息队列
- 添加缓存层

**理由**: 防止不必要的复杂化,确保项目聚焦演示目标。

---

**版本**: 1.0.0 | **批准日期**: 2025-12-01 | **最后修订**: 2025-12-01
