# Tasks: Career Coach 预约系统

**Feature Branch**: `001-booking-system`  
**输入**: 来自 `/specs/001-booking-system/` 的设计文档  
**必需文档**: plan.md, spec.md, data-model.md, contracts/booking-api.yaml, research.md, quickstart.md

## 任务格式说明

- **[P]**: 可并行执行(不同文件,无依赖关系)
- **[Story]**: 任务所属用户故事(如 US1, US2, US3, US4)
- 所有任务描述包含精确的文件路径

---

## Phase 1: 项目初始化(Setup)

**目的**: 创建项目基础结构和配置

- [X] T001 创建项目包结构(controller/service/mapper/model/dto)在 src/main/java/org/example/careercoach/
- [X] T002 配置 build.gradle 添加依赖:Spring Boot 3.x, MyBatis Spring Boot Starter, MySQL Connector
- [X] T003 [P] 创建 application.yml 配置文件在 src/main/resources/
- [X] T004 [P] 创建 schema.sql 数据库初始化脚本在 src/main/resources/
- [X] T005 [P] 创建 docker-compose.yml 用于本地MySQL环境
- [X] T006 [P] 配置 MyBatis mapper-locations 和 type-aliases 在 application.yml

---

## Phase 2: 基础设施(Foundational) - 必须先完成

**目的**: 核心基础组件,所有用户故事的前置依赖

**⚠️ 关键**: 此阶段必须完成后才能开始任何用户故事实现

- [X] T007 创建统一响应包装类 Result.java 在 src/main/java/org/example/careercoach/dto/
- [X] T008 [P] 创建预约状态枚举 BookingStatus.java 在 src/main/java/org/example/careercoach/model/
- [X] T009 [P] 创建预约实体类 Booking.java 在 src/main/java/org/example/careercoach/model/
- [X] T010 [P] 创建 BookingMapper 接口在 src/main/java/org/example/careercoach/mapper/
- [X] T011 创建 BookingMapper.xml MyBatis映射文件在 src/main/resources/mapper/
- [X] T012 [P] 创建全局异常处理器 GlobalExceptionHandler.java 在 src/main/java/org/example/careercoach/controller/
- [X] T013 [P] 创建 Spring Boot 主类 CareerCoachApplication.java 在 src/main/java/org/example/careercoach/
- [X] T014 验证数据库连接和 MyBatis 配置(启动应用确认无错误)

**检查点**: 基础设施就绪 - 用户故事实现现在可以并行开始

---

## Phase 3: User Story 1 - 接收预约回调并保存记录 (Priority: P1) 🎯 MVP

**目标**: 实现接收Cal.com Webhook回调,解析预约数据并保存到数据库,状态为BOOKING_CREATED

**独立测试**: 模拟Cal.com发送BOOKING_CREATED Webhook到 `/api/webhook/cal`,验证数据库中正确保存预约记录且状态为BOOKING_CREATED

### US1 实现任务

- [X] T015 [P] [US1] 创建 WebhookPayload.java DTO在 src/main/java/org/example/careercoach/dto/
- [X] T016 [P] [US1] 创建 WebhookService.java 在 src/main/java/org/example/careercoach/service/
- [X] T017 [US1] 在 BookingMapper.xml 实现 insertBooking SQL(使用参数化查询 #{param})
- [X] T018 [US1] 在 BookingMapper.xml 实现 findByCalBookingId SQL(幂等性检查)
- [X] T019 [US1] 在 WebhookService 实现 handleBookingCreated 方法(解析Webhook,检查重复,保存记录)
- [X] T020 [US1] 在 WebhookService 实现字段验证逻辑(uid/email/startTime/endTime 非空验证)
- [X] T021 [P] [US1] 创建 WebhookController.java 在 src/main/java/org/example/careercoach/controller/
- [X] T022 [US1] 在 WebhookController 实现 POST /api/webhook/cal 接口
- [X] T023 [US1] 添加 Webhook 处理日志(接收、成功、重复、错误四种情况)
- [X] T024 [US1] 测试幂等性:发送相同uid的Webhook两次,验证只创建一条记录

**检查点**: User Story 1 完成 - Cal.com Webhook集成功能可独立运行和测试

---

## Phase 4: User Story 2 - 查询我的预约列表 (Priority: P2)

**目标**: 用户可以根据userId查询自己的所有预约记录,按时间倒序排列

**独立测试**: 在数据库手动插入测试预约数据,通过API传入userId查询,验证返回正确的预约列表

### US2 实现任务

- [X] T025 [P] [US2] 创建 BookingResponse.java DTO在 src/main/java/org/example/careercoach/dto/
- [X] T026 [P] [US2] 在 BookingMapper.xml 实现 findByUserId SQL(参数化查询,ORDER BY start_time DESC)
- [X] T027 [P] [US2] 创建 BookingService.java 在 src/main/java/org/example/careercoach/service/
- [X] T028 [US2] 在 BookingService 实现 getBookingsByUserId 方法(调用Mapper,转换为DTO)
- [X] T029 [US2] 在 BookingService 添加 userId 非空验证
- [X] T030 [P] [US2] 创建 BookingController.java 在 src/main/java/org/example/careercoach/controller/
- [X] T031 [US2] 在 BookingController 实现 GET /api/bookings 接口(接收userId查询参数)
- [X] T032 [US2] 测试空列表场景:查询不存在的userId,验证返回空数组而非错误
- [X] T033 [US2] 测试多条记录排序:插入3条预约,验证按startTime倒序返回

**检查点**: User Story 2 完成 - 预约查询功能可独立运行和测试,与US1解耦

---

## Phase 5: User Story 3 - 获取预约链接 (Priority: P3)

**目标**: 为用户生成包含userId和webhookUrl的Cal.com预约链接

**独立测试**: 传入userId调用API,验证返回的URL格式正确,包含必要参数,可在浏览器打开Cal.com页面

### US3 实现任务

- [X] T034 [P] [US3] 创建 BookingUrlRequest.java DTO在 src/main/java/org/example/careercoach/dto/
- [X] T035 [P] [US3] 创建 BookingUrlResponse.java DTO在 src/main/java/org/example/careercoach/dto/
- [X] T036 [P] [US3] 在 application.yml 添加 calcom.base-url 和 calcom.webhook-url 配置
- [X] T037 [US3] 在 BookingService 实现 generateBookingUrl 方法(拼接URL,URLEncoder编码参数)
- [X] T038 [US3] 在 BookingService 添加 userId 验证(非空,长度1-100)
- [X] T039 [US3] 在 BookingController 实现 POST /api/booking-url 接口
- [X] T040 [US3] 测试URL格式:验证生成的URL包含 metadata[userId] 和 webhookUrl 参数
- [X] T041 [US3] 测试无效userId:传入空字符串,验证返回400错误

**检查点**: User Story 3 完成 - 预约链接生成功能可独立运行和测试

---

## Phase 6: User Story 4 - 取消预约 (Priority: P4)

**目标**: 为BOOKING_CREATED状态的预约生成取消链接,并处理Cal.com发送的取消Webhook更新状态

**独立测试**: 创建BOOKING_CREATED状态的测试预约,调用取消API获取链接,模拟Cal.com发送BOOKING_CANCELLED Webhook,验证状态更新

### US4 实现任务

- [X] T042 [P] [US4] 创建 CancelBookingRequest.java DTO在 src/main/java/org/example/careercoach/dto/
- [X] T043 [P] [US4] 创建 CancelBookingResponse.java DTO在 src/main/java/org/example/careercoach/dto/
- [X] T044 [P] [US4] 在 BookingMapper.xml 实现 findById SQL(参数化查询)
- [X] T045 [P] [US4] 在 BookingMapper.xml 实现 updateStatus SQL(参数化查询,更新status和updated_at)
- [X] T046 [US4] 在 BookingService 实现 generateCancelUrl 方法(根据calBookingId拼接取消URL)
- [X] T047 [US4] 在 BookingService 实现状态验证逻辑(只有BOOKING_CREATED可取消)
- [X] T048 [US4] 在 BookingController 实现 POST /api/bookings/cancel 接口
- [X] T049 [US4] 在 WebhookService 实现 handleBookingCancelled 方法(更新状态为BOOKING_CANCELLED)
- [X] T050 [US4] 在 WebhookService 实现 handleMeetingEnded 方法(更新状态为MEETING_ENDED)
- [X] T051 [US4] 在 WebhookService 实现 handleNoShow 方法(更新状态为NO_SHOW)
- [X] T052 [US4] 在 WebhookController 添加事件类型路由(根据triggerEvent调用不同处理方法)
- [X] T053 [US4] 测试状态流转:BOOKING_CREATED → BOOKING_CANCELLED
- [X] T054 [US4] 测试非法取消:尝试取消BOOKING_CANCELLED状态的预约,验证返回错误
- [X] T055 [US4] 测试不存在的预约:传入不存在的bookingId,验证返回"预约不存在"错误

**检查点**: User Story 4 完成 - 取消预约功能完整,所有预约状态流转正确

---

## Phase 7: 完善与跨功能优化(Polish & Cross-Cutting)

**目的**: 影响多个用户故事的改进和完善

- [X] T056 [P] 创建 README.md 包含快速启动步骤和API使用示例
- [X] T057 [P] 在 GlobalExceptionHandler 添加 IllegalArgumentException 处理(返回400)
- [X] T058 [P] 在 GlobalExceptionHandler 添加通用 Exception 处理(返回500,记录错误日志)
- [X] T059 添加日志配置在 application.yml(开发环境打印SQL,ERROR级别记录异常)
- [X] T060 [P] 验证所有 MyBatis SQL 使用参数化查询(#{param}),禁止字符串拼接
- [X] T061 [P] 代码格式化和注释完善(所有public方法添加JavaDoc)
- [X] T062 执行 quickstart.md 中的完整演示流程,验证所有功能端到端可用
- [X] T063 [P] 清理测试数据和临时文件

---

## 依赖关系与执行顺序

### 阶段依赖

- **项目初始化(Phase 1)**: 无依赖 - 可立即开始
- **基础设施(Phase 2)**: 依赖Phase 1完成 - **阻塞所有用户故事**
- **用户故事(Phase 3-6)**: 全部依赖Phase 2完成
  - 用户故事之间可并行开发(如果有多个开发者)
  - 或按优先级顺序开发(P1 → P2 → P3 → P4)
- **完善优化(Phase 7)**: 依赖所有期望的用户故事完成

### 用户故事依赖

- **User Story 1 (P1)**: Phase 2完成后即可开始 - 无其他用户故事依赖
- **User Story 2 (P2)**: Phase 2完成后即可开始 - 无其他用户故事依赖(可手动插入测试数据)
- **User Story 3 (P3)**: Phase 2完成后即可开始 - 无其他用户故事依赖
- **User Story 4 (P4)**: Phase 2完成后即可开始 - 但建议US1完成后再开始(需要Webhook基础)

### 单个用户故事内部依赖

- DTO和实体类可并行创建
- Mapper XML SQL实现在Service之前
- Service实现在Controller之前
- 核心功能实现在测试验证之前

### 并行执行机会

- Phase 1: 所有标记[P]的任务可并行
- Phase 2: T008, T009, T010, T012, T013 可并行创建
- Phase 3-6: 如果团队有多个开发者,4个用户故事可完全并行开发
- Phase 7: 所有标记[P]的任务可并行

---

## 并行执行示例

### Phase 2 基础设施并行

```bash
# 同时创建基础组件:
Task T008: 创建 BookingStatus.java
Task T009: 创建 Booking.java
Task T010: 创建 BookingMapper 接口
Task T012: 创建 GlobalExceptionHandler.java
Task T013: 创建 CareerCoachApplication.java
```

### User Story 1 内部并行

```bash
# 同时创建DTO和Service:
Task T015: 创建 WebhookPayload.java
Task T016: 创建 WebhookService.java
Task T021: 创建 WebhookController.java
```

### 多用户故事并行(团队协作)

```bash
# 开发者A: User Story 1 (Webhook接收)
# 开发者B: User Story 2 (预约查询)
# 开发者C: User Story 3 (预约链接)
# 同时进行,互不阻塞
```

---

## 实施策略

### MVP优先(仅User Story 1)

1. 完成 Phase 1: 项目初始化
2. 完成 Phase 2: 基础设施(关键 - 阻塞所有故事)
3. 完成 Phase 3: User Story 1
4. **停止并验证**: 独立测试US1,模拟Webhook回调
5. 如果就绪可演示/部署

### 增量交付

1. 完成 Setup + Foundational → 基础就绪
2. 添加 User Story 1 → 独立测试 → 演示/部署(MVP!)
3. 添加 User Story 2 → 独立测试 → 演示/部署
4. 添加 User Story 3 → 独立测试 → 演示/部署
5. 添加 User Story 4 → 独立测试 → 演示/部署
6. 每个故事都增加价值,不破坏已有功能

### 团队并行策略

多开发者场景:

1. 团队一起完成 Setup + Foundational
2. Foundational完成后:
   - 开发者A: User Story 1 (Webhook核心)
   - 开发者B: User Story 2 (查询接口)
   - 开发者C: User Story 3 + 4 (预约管理)
3. 各故事独立完成并集成

---

## 建议的MVP范围

**最小可演示产品(MVP)** = Phase 1 + Phase 2 + Phase 3 (User Story 1)

**为什么**:
- User Story 1 是数据入口,Webhook集成是核心价值
- 可演示Cal.com集成的完整流程
- 其他功能(查询、链接生成、取消)可后续迭代

**扩展建议**:
- MVP + US2 = 可查询预约(完整闭环)
- MVP + US2 + US3 = 完整预约流程(获取链接→预约→查询)
- 完整版本 = 所有4个用户故事

---

## 注意事项

- 标记[P]的任务 = 不同文件,无依赖,可并行
- [Story]标签将任务映射到特定用户故事,方便追踪
- 每个用户故事应独立完成和测试
- 实现前确保测试失败(如有编写测试)
- 每个任务或逻辑组完成后提交代码
- 在任何检查点停止以独立验证故事功能
- 避免:模糊任务、同文件冲突、破坏独立性的跨故事依赖
- **安全基线**: 所有SQL必须使用参数化查询#{param},严禁字符串拼接
- **数据完整性**: 严格遵循状态流转规则,添加验证逻辑

---

## 总任务数: 63

- Phase 1(Setup): 6个任务
- Phase 2(Foundational): 8个任务
- Phase 3(US1): 10个任务
- Phase 4(US2): 9个任务
- Phase 5(US3): 8个任务
- Phase 6(US4): 14个任务
- Phase 7(Polish): 8个任务

**按用户故事统计**:
- User Story 1: 10个任务
- User Story 2: 9个任务
- User Story 3: 8个任务
- User Story 4: 14个任务
- 基础设施: 14个任务(Setup + Foundational)
- 完善优化: 8个任务

**并行机会**: 约30%的任务标记为可并行执行

**预估MVP时间**(Phase 1 + 2 + 3): ~24个任务,建议1-2天完成
