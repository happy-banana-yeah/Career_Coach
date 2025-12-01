# Feature Specification: Career Coach 预约系统

**Feature Branch**: `001-booking-system`  
**Created**: 2025-12-01  
**Status**: Draft  
**Input**: User description: "Career Coach预约系统 - 实现用户预约、查询预约、取消预约和Cal.com Webhook集成"

## User Scenarios & Testing *(mandatory)*

### User Story 1 - 接收预约回调并保存记录 (Priority: P1)

用户通过Cal.com平台完成预约和支付后,系统需要接收Cal.com发送的Webhook通知,解析预约信息(包括用户信息、导师信息、预约时间段),并将预约记录保存到数据库中,状态标记为BOOKING_CREATED。

**Why this priority**: 这是系统的核心数据入口,没有这个功能就无法获取任何预约数据。所有其他功能(查询、取消)都依赖于这个功能先将数据保存到系统中。

**Independent Test**: 可以通过模拟Cal.com发送Webhook请求到系统接口,验证系统能正确解析并保存预约数据到数据库,查询数据库确认记录已创建且状态为BOOKING_CREATED。

**Acceptance Scenarios**:

1. **Given** Cal.com已配置Webhook指向我们的系统, **When** 用户在Cal.com完成预约并支付成功, **Then** 系统接收到BOOKING_CREATED事件,解析出用户ID、姓名、邮箱、导师姓名、导师邮箱、预约开始时间、结束时间,并保存到数据库,状态为BOOKING_CREATED
2. **Given** 系统已接收过某个预约的Webhook, **When** Cal.com因网络问题重复发送同一个预约的Webhook, **Then** 系统识别出重复事件(通过Cal.com的预约ID),不创建重复记录,返回成功响应
3. **Given** 系统运行正常, **When** 接收到格式错误或缺少必填字段的Webhook请求, **Then** 系统返回错误响应,记录错误日志,不保存数据

---

### User Story 2 - 查询我的预约列表 (Priority: P2)

用户需要能够查看自己的所有预约记录,包括预约状态(待开课、已取消、已结束、未出席)、导师姓名、预约时间段等信息,以便了解当前和历史预约情况。

**Why this priority**: 这是用户最常用的查询功能,必须能让用户随时了解自己的预约情况。虽然依赖P1功能提供数据,但作为独立的查询接口可以并行开发测试。

**Independent Test**: 可以先在数据库中手动插入测试预约数据,然后通过API接口传入userId查询,验证返回的预约列表正确包含该用户的所有预约记录,且数据完整准确。

**Acceptance Scenarios**:

1. **Given** 用户A有3条预约记录(1条BOOKING_CREATED,1条BOOKING_CANCELLED,1条MEETING_ENDED), **When** 用户A通过API查询自己的预约列表, **Then** 系统返回这3条记录,每条记录包含预约ID、状态、导师姓名、预约开始时间、结束时间
2. **Given** 用户B从未创建过预约, **When** 用户B查询预约列表, **Then** 系统返回空列表,不报错
3. **Given** 用户C有10条预约记录, **When** 查询时按预约时间倒序排列, **Then** 最新的预约排在最前面

---

### User Story 3 - 获取预约链接 (Priority: P3)

用户需要获取Cal.com的预约链接,以便跳转到Cal.com平台选择时间并完成预约支付。系统需要为用户生成包含用户身份信息的预约URL。

**Why this priority**: 这是预约流程的起点,但由于Cal.com提供标准预约链接,这个功能相对简单。可以在完成P1和P2后再实现,不影响演示核心功能。

**Independent Test**: 可以通过API传入userId,验证返回的URL格式正确,包含必要的参数(如用户ID、回调地址),且该URL可以在浏览器中正常打开Cal.com预约页面。

**Acceptance Scenarios**:

1. **Given** 用户已在系统中注册(有userId), **When** 用户请求获取预约链接, **Then** 系统返回Cal.com预约URL,URL中包含用户标识参数和系统回调地址
2. **Given** 用户未提供userId或userId无效, **When** 请求预约链接, **Then** 系统返回错误响应,提示用户ID无效

---

### User Story 4 - 取消预约 (Priority: P4)

用户需要能够取消已确认的预约(状态为BOOKING_CREATED),系统需要提供取消预约的URL(指向Cal.com取消页面),并在用户确认取消后通过Webhook接收取消事件,更新预约状态为BOOKING_CANCELLED。

**Why this priority**: 取消功能是必要的业务流程,但使用频率较低。可以在核心功能完成后再实现。

**Independent Test**: 可以先创建一条状态为BOOKING_CREATED的测试预约,然后通过取消API获取取消链接,模拟Cal.com发送取消Webhook,验证数据库中预约状态更新为BOOKING_CANCELLED。

**Acceptance Scenarios**:

1. **Given** 用户有一条状态为BOOKING_CREATED的预约, **When** 用户请求取消该预约, **Then** 系统返回Cal.com的取消预约URL
2. **Given** 用户通过Cal.com完成取消操作, **When** Cal.com发送BOOKING_CANCELLED事件到系统Webhook, **Then** 系统更新该预约状态为BOOKING_CANCELLED
3. **Given** 预约状态已经是BOOKING_CANCELLED或MEETING_ENDED, **When** 用户尝试取消, **Then** 系统返回错误,提示预约不可取消

---

### Edge Cases

- 当Cal.com发送的Webhook数据缺少用户邮箱或姓名时,系统如何处理?(记录错误日志,返回400错误,不保存数据)
- 当用户ID在我们系统中不存在时,Webhook回调如何处理?(保存预约记录,但标记用户ID,后续可通过管理功能关联用户)
- 当同一个预约收到多个状态变更事件(如先BOOKING_CREATED后BOOKING_CANCELLED)时,如何保证状态正确流转?(按时间戳顺序处理,实现状态机验证)
- 当网络异常导致Webhook接收失败时,Cal.com会重试,如何避免重复处理?(通过Cal.com的预约唯一ID实现幂等性)
- 当预约时间已过,状态仍为BOOKING_CREATED,如何处理?(可选:实现定时任务更新为MEETING_ENDED或NO_SHOW)

## Requirements *(mandatory)*

### Functional Requirements

#### Webhook集成

- **FR-001**: 系统必须提供Webhook接口接收Cal.com的预约事件通知
- **FR-002**: 系统必须能够解析Cal.com Webhook中的预约信息,包括预约ID、用户姓名、用户邮箱、导师姓名、导师邮箱、预约开始时间、预约结束时间
- **FR-003**: 系统必须实现Webhook幂等性,防止重复处理同一预约事件(基于Cal.com的预约唯一ID)
- **FR-004**: 系统必须在接收到BOOKING_CREATED事件时创建预约记录,状态设置为BOOKING_CREATED
- **FR-005**: 系统必须在接收到BOOKING_CANCELLED事件时更新预约状态为BOOKING_CANCELLED
- **FR-006**: 系统必须在接收到MEETING_ENDED事件时更新预约状态为MEETING_ENDED
- **FR-007**: 系统必须在接收到格式错误或缺少必填字段的Webhook时返回HTTP 400错误并记录错误日志

#### 预约查询

- **FR-008**: 系统必须提供接口供用户查询自己的所有预约记录
- **FR-009**: 查询结果必须包含:预约ID、预约状态、导师姓名、预约开始时间、预约结束时间、创建时间
- **FR-010**: 查询结果必须按预约开始时间倒序排列(最新预约在前)
- **FR-011**: 当用户无预约记录时,必须返回空列表而非错误

#### 预约链接生成

- **FR-012**: 系统必须提供接口为用户生成Cal.com预约链接
- **FR-013**: 生成的预约链接必须包含用户标识信息,以便Cal.com在回调时能识别用户
- **FR-014**: 预约链接必须包含系统Webhook回调地址,确保Cal.com能将预约结果通知给系统

#### 取消预约

- **FR-015**: 系统必须提供接口为用户生成Cal.com取消预约链接
- **FR-016**: 系统必须验证预约状态,只有BOOKING_CREATED状态的预约才能取消
- **FR-017**: 系统必须在接收到取消事件Webhook后更新预约状态为BOOKING_CANCELLED

#### 数据验证与错误处理

- **FR-018**: 系统必须验证所有API请求中的userId非空
- **FR-019**: 系统必须对所有数据库操作失败返回明确的错误信息
- **FR-020**: 系统必须记录所有Webhook接收和处理的日志,包括成功和失败情况

#### 状态管理

- **FR-021**: 系统必须严格遵循预约状态流转规则:PENDING → BOOKING_CREATED → (BOOKING_CANCELLED | MEETING_ENDED | NO_SHOW)
- **FR-022**: 系统必须为每条预约记录时间戳字段(创建时间、更新时间)
- **FR-023**: 系统必须确保预约状态只能按允许的方向流转,不允许非法状态变更(如从MEETING_ENDED变回BOOKING_CREATED)

### Key Entities

- **用户(User)**: 代表使用平台的求职者,关键属性包括用户ID(全局唯一)、姓名、邮箱。用户ID由业务系统提供,姓名和邮箱从Cal.com Webhook中获取
  
- **导师(Coach)**: 代表提供辅导服务的职业导师,在Cal.com平台管理。关键属性包括导师姓名、导师邮箱。导师信息从Cal.com Webhook中获取,不在本系统单独维护

- **预约记录(Booking)**: 代表一次用户与导师的预约,关键属性包括:
  - 预约ID(来自Cal.com,全局唯一)
  - 用户ID(关联到用户)
  - 用户姓名
  - 用户邮箱
  - 导师姓名
  - 导师邮箱
  - 预约开始时间
  - 预约结束时间
  - 预约状态(枚举:PENDING, BOOKING_CREATED, BOOKING_CANCELLED, MEETING_ENDED, NO_SHOW)
  - 创建时间
  - 更新时间
  - 与用户的关系:一个用户可以有多条预约记录

- **预约状态(BookingStatus)**: 枚举类型,定义预约的生命周期状态:
  - PENDING: 初始状态(预约创建但未确认)
  - BOOKING_CREATED: 预约已确认,等待开课(支付成功)
  - BOOKING_CANCELLED: 预约已取消
  - MEETING_ENDED: 课程正常结束
  - NO_SHOW: 用户或导师未出席

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: 系统能够在1秒内成功接收并处理Cal.com发送的Webhook请求,成功率达到99.9%
- **SC-002**: 用户能够在2秒内查询到自己的所有预约记录,即使有100条预约数据
- **SC-003**: 用户能够在1秒内获取预约链接,链接格式正确且可直接跳转到Cal.com
- **SC-004**: 系统能够正确处理重复的Webhook请求,不会创建重复的预约记录
- **SC-005**: 预约状态流转准确率达到100%,不允许出现非法状态变更
- **SC-006**: 演示录屏能够完整展示"获取预约链接 → 模拟预约成功 → 接收Webhook → 查询预约 → 取消预约"的完整流程,耗时不超过5分钟
- **SC-007**: 所有API接口都能通过Postman或curl工具直接调用,无需额外配置认证信息

## Assumptions

1. **Cal.com集成假设**: Cal.com的Webhook格式遵循标准JSON格式,包含预约ID、用户信息、导师信息、时间信息等必要字段
2. **用户标识假设**: 用户ID在业务系统中已存在,系统仅通过userId关联用户,不负责用户注册和管理
3. **导师管理假设**: 导师完全在Cal.com平台管理,本系统不维护导师列表,仅存储预约中的导师信息快照
4. **支付假设**: 支付流程由Cal.com和Stripe处理,本系统仅接收支付成功后的预约确认事件
5. **演示环境假设**: 本地开发环境可通过ngrok等工具暴露Webhook接口供Cal.com回调,或使用Cal.com提供的测试工具模拟Webhook
6. **数据保留假设**: 预约记录永久保存,不实现自动删除或归档功能
7. **时区假设**: 所有时间统一使用UTC时区存储,前端展示时转换为本地时区
8. **并发假设**: 演示环境为单用户场景,不需要考虑高并发优化
