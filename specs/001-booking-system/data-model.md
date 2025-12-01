# Data Model: Career Coach 预约系统

**Feature**: Career Coach 预约系统  
**Date**: 2025-12-01  
**Phase**: Phase 1 - Design & Contracts

## Overview

本文档定义了Career Coach预约系统的数据模型,包括核心实体、字段定义、关系映射、状态流转规则和验证约束。

---

## 1. Entity: Booking (预约记录)

### Description
代表用户与导师的一次预约记录,包含预约的完整信息(用户、导师、时间、状态)以及与Cal.com的关联标识。

### Fields

| Field Name | Type | Constraints | Description | Example |
|------------|------|-------------|-------------|---------|
| `id` | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 数据库自增主键 | 1001 |
| `calBookingId` | VARCHAR(255) | NOT NULL, UNIQUE | Cal.com预约唯一标识(uid) | `cal_abc123xyz` |
| `userId` | VARCHAR(100) | NOT NULL, INDEXED | 业务系统用户ID | `user_12345` |
| `userName` | VARCHAR(255) | NOT NULL | 用户姓名(从Cal.com获取) | `张三` |
| `userEmail` | VARCHAR(255) | NOT NULL | 用户邮箱 | `zhangsan@example.com` |
| `coachName` | VARCHAR(255) | NOT NULL | 导师姓名 | `李四` |
| `coachEmail` | VARCHAR(255) | NOT NULL | 导师邮箱 | `lisi@coach.com` |
| `startTime` | DATETIME | NOT NULL, INDEXED | 预约开始时间(UTC) | `2025-12-05 14:00:00` |
| `endTime` | DATETIME | NOT NULL | 预约结束时间(UTC) | `2025-12-05 15:00:00` |
| `status` | ENUM | NOT NULL, DEFAULT='PENDING' | 预约状态(见状态枚举) | `BOOKING_CREATED` |
| `createdAt` | TIMESTAMP | DEFAULT=CURRENT_TIMESTAMP | 记录创建时间 | `2025-12-01 10:00:00` |
| `updatedAt` | TIMESTAMP | DEFAULT=CURRENT_TIMESTAMP ON UPDATE | 记录更新时间 | `2025-12-01 10:30:00` |

### Indexes

| Index Name | Columns | Purpose |
|------------|---------|---------|
| `PRIMARY` | `id` | 主键索引,快速定位记录 |
| `UNIQUE idx_cal_booking_id` | `calBookingId` | 唯一索引,防止重复预约,实现幂等性 |
| `idx_user_id` | `userId` | 加速按用户查询预约列表 |
| `idx_start_time` | `startTime` | 加速按时间排序查询 |

### Database Schema (MySQL)

```sql
CREATE TABLE IF NOT EXISTS booking_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '自增主键',
    cal_booking_id VARCHAR(255) NOT NULL UNIQUE COMMENT 'Cal.com预约唯一ID(uid)',
    user_id VARCHAR(100) NOT NULL COMMENT '用户ID(业务系统提供)',
    user_name VARCHAR(255) NOT NULL COMMENT '用户姓名',
    user_email VARCHAR(255) NOT NULL COMMENT '用户邮箱',
    coach_name VARCHAR(255) NOT NULL COMMENT '导师姓名',
    coach_email VARCHAR(255) NOT NULL COMMENT '导师邮箱',
    start_time DATETIME NOT NULL COMMENT '预约开始时间(UTC)',
    end_time DATETIME NOT NULL COMMENT '预约结束时间(UTC)',
    status ENUM('PENDING', 'BOOKING_CREATED', 'BOOKING_CANCELLED', 'MEETING_ENDED', 'NO_SHOW') 
        NOT NULL DEFAULT 'PENDING' COMMENT '预约状态',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '记录创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '记录更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_start_time (start_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='预约记录表';
```

### Java Entity Class

```java
package org.example.careercoach.model;

import java.time.LocalDateTime;

public class Booking {
    private Long id;
    private String calBookingId;
    private String userId;
    private String userName;
    private String userEmail;
    private String coachName;
    private String coachEmail;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private BookingStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCalBookingId() { return calBookingId; }
    public void setCalBookingId(String calBookingId) { this.calBookingId = calBookingId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public String getCoachName() { return coachName; }
    public void setCoachName(String coachName) { this.coachName = coachName; }

    public String getCoachEmail() { return coachEmail; }
    public void setCoachEmail(String coachEmail) { this.coachEmail = coachEmail; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
```

---

## 2. Enum: BookingStatus (预约状态)

### Description
定义预约在其生命周期中的所有可能状态,严格控制状态流转规则。

### Values

| Status | Description | Can Transition To | Notes |
|--------|-------------|-------------------|-------|
| `PENDING` | 预约初始状态(可选使用) | `BOOKING_CREATED` | 演示环境可跳过,直接从BOOKING_CREATED开始 |
| `BOOKING_CREATED` | 预约已确认,等待开课 | `BOOKING_CANCELLED`, `MEETING_ENDED`, `NO_SHOW` | 支付成功后的状态 |
| `BOOKING_CANCELLED` | 预约已取消 | 无(终态) | 用户或导师取消预约 |
| `MEETING_ENDED` | 课程正常结束 | 无(终态) | 双方正常完成课程 |
| `NO_SHOW` | 未出席 | 无(终态) | 用户或导师未出席 |

### State Transition Diagram

```
    [PENDING]
       ↓
 [BOOKING_CREATED] ←── (接收BOOKING_CREATED事件)
       ↓
       ├──→ [BOOKING_CANCELLED] (接收BOOKING_CANCELLED事件)
       ├──→ [MEETING_ENDED]     (接收MEETING_ENDED事件)
       └──→ [NO_SHOW]           (接收BOOKING_NO_SHOW事件)
```

### Java Enum Class

```java
package org.example.careercoach.model;

public enum BookingStatus {
    PENDING("待确认"),
    BOOKING_CREATED("已确认"),
    BOOKING_CANCELLED("已取消"),
    MEETING_ENDED("已结束"),
    NO_SHOW("未出席");

    private final String description;

    BookingStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 检查是否可以取消预约
     */
    public boolean canCancel() {
        return this == BOOKING_CREATED;
    }

    /**
     * 检查是否为终态
     */
    public boolean isTerminal() {
        return this == BOOKING_CANCELLED || this == MEETING_ENDED || this == NO_SHOW;
    }
}
```

---

## 3. Validation Rules

### Field Validation

| Field | Rule | Error Message |
|-------|------|--------------|
| `userId` | 非空,长度1-100 | "用户ID不能为空" |
| `calBookingId` | 非空,长度1-255 | "Cal.com预约ID不能为空" |
| `userEmail` | 非空,符合邮箱格式 | "用户邮箱格式错误" |
| `coachEmail` | 非空,符合邮箱格式 | "导师邮箱格式错误" |
| `startTime` | 非空,不能早于当前时间 | "预约开始时间无效" |
| `endTime` | 非空,必须晚于startTime | "预约结束时间必须晚于开始时间" |
| `status` | 必须为枚举值之一 | "预约状态无效" |

### Business Validation

| Rule | Description | Enforcement |
|------|-------------|-------------|
| 幂等性 | 同一个`calBookingId`只能插入一次 | 数据库UNIQUE约束 + Service层检查 |
| 状态流转 | 状态只能按允许的方向变更 | Service层验证状态转换合法性 |
| 取消限制 | 只有`BOOKING_CREATED`状态可以取消 | Service层调用`status.canCancel()` |
| 时间合法性 | `endTime`必须晚于`startTime` | 数据库CHECK约束(可选) + Service层验证 |

---

## 4. Entity Relationships

### Current Scope (演示环境)
- **无外键关系**: 当前设计为单表模式,不维护用户表或导师表
- **用户关联**: 通过`userId`字段关联到业务系统的用户(外部系统)
- **导师信息**: 导师数据快照存储在预约记录中,不单独维护导师实体

### Future Extensions (生产环境可选)
```
User (用户表)
  ├── id: 用户ID (PK)
  ├── name: 姓名
  └── email: 邮箱
     ↓ 1:N
Booking (预约表)
  ├── userId: 用户ID (FK → User.id)
  └── ...

Coach (导师表)
  ├── id: 导师ID (PK)
  ├── name: 姓名
  └── email: 邮箱
     ↓ 1:N
Booking (预约表)
  ├── coachId: 导师ID (FK → Coach.id)
  └── ...
```

**演示环境不实现上述关系**: 遵循宪章"简洁优先"原则,单表设计足够满足演示需求。

---

## 5. Data Integrity Constraints

### Database Level

| Constraint Type | Implementation | Purpose |
|----------------|----------------|---------|
| Primary Key | `id BIGINT AUTO_INCREMENT PRIMARY KEY` | 唯一标识每条记录 |
| Unique Constraint | `UNIQUE(cal_booking_id)` | 防止重复预约(幂等性) |
| Not Null | 所有核心字段(除id外) | 确保数据完整性 |
| Enum Constraint | `status ENUM(...)` | 防止非法状态值 |
| Index | `idx_user_id`, `idx_start_time` | 优化查询性能 |
| Default Value | `status DEFAULT 'PENDING'` | 新记录默认状态 |
| Auto Timestamp | `created_at`, `updated_at` | 自动记录时间 |

### Application Level (Service Layer)

```java
public void validateBooking(Booking booking) {
    if (booking.getUserId() == null || booking.getUserId().isBlank()) {
        throw new IllegalArgumentException("用户ID不能为空");
    }
    if (booking.getStartTime().isAfter(booking.getEndTime())) {
        throw new IllegalArgumentException("预约结束时间必须晚于开始时间");
    }
    if (booking.getEndTime().isBefore(LocalDateTime.now())) {
        throw new IllegalArgumentException("预约时间不能早于当前时间");
    }
}

public void validateStatusTransition(BookingStatus from, BookingStatus to) {
    if (from == BookingStatus.BOOKING_CREATED) {
        if (to != BookingStatus.BOOKING_CANCELLED 
            && to != BookingStatus.MEETING_ENDED 
            && to != BookingStatus.NO_SHOW) {
            throw new IllegalStateException(
                String.format("无效的状态转换: %s → %s", from, to)
            );
        }
    }
}
```

---

## 6. Sample Data

### Example Booking Record

```json
{
  "id": 1001,
  "calBookingId": "cal_abc123xyz",
  "userId": "user_12345",
  "userName": "张三",
  "userEmail": "zhangsan@example.com",
  "coachName": "李四",
  "coachEmail": "lisi@coach.com",
  "startTime": "2025-12-05T14:00:00",
  "endTime": "2025-12-05T15:00:00",
  "status": "BOOKING_CREATED",
  "createdAt": "2025-12-01T10:00:00",
  "updatedAt": "2025-12-01T10:00:00"
}
```

### SQL Insert Example

```sql
INSERT INTO booking_records (
    cal_booking_id, user_id, user_name, user_email,
    coach_name, coach_email, start_time, end_time, status
) VALUES (
    'cal_abc123xyz', 'user_12345', '张三', 'zhangsan@example.com',
    '李四', 'lisi@coach.com', 
    '2025-12-05 14:00:00', '2025-12-05 15:00:00',
    'BOOKING_CREATED'
);
```

---

## 7. MyBatis Mapping Configuration

### Type Alias Configuration (application.yml)

```yaml
mybatis:
  type-aliases-package: org.example.careercoach.model
  configuration:
    map-underscore-to-camel-case: true
```

### Field Mapping (自动映射)

| Database Column | Java Field | MyBatis Auto-Mapping |
|----------------|------------|---------------------|
| `cal_booking_id` | `calBookingId` | ✅ (下划线转驼峰) |
| `user_id` | `userId` | ✅ |
| `user_name` | `userName` | ✅ |
| `start_time` | `startTime` | ✅ |
| `created_at` | `createdAt` | ✅ |

### Enum Mapping

MyBatis自动将数据库ENUM映射到Java Enum:
- Database: `'BOOKING_CREATED'` → Java: `BookingStatus.BOOKING_CREATED`
- 使用`org.apache.ibatis.type.EnumTypeHandler`(默认行为)

---

## Data Model Summary

**核心设计原则**:
1. ✅ 单表设计,满足演示需求,避免过度规范化
2. ✅ 使用MySQL ENUM约束状态,防止非法值
3. ✅ UNIQUE索引实现幂等性,防止重复预约
4. ✅ 时间戳字段自动维护,保证数据一致性
5. ✅ 索引优化查询性能(按用户ID、按时间排序)
6. ✅ 符合宪章"简洁优先"和"数据完整性"原则

**下一步**: 生成API契约(OpenAPI规范)和快速开始指南。
