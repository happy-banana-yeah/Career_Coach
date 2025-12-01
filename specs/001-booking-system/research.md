# Research Document: Career Coach 预约系统

**Feature**: Career Coach 预约系统  
**Date**: 2025-12-01  
**Phase**: Phase 0 - Outline & Research

## Research Overview

本文档记录了实现Career Coach预约系统所需的技术研究和决策,主要关注Cal.com Webhook集成、Spring Boot + MyBatis配置、数据库设计和错误处理策略。

---

## 1. Cal.com Webhook 集成

### Decision: 使用Cal.com标准Webhook机制接收预约事件

**Rationale**:
- Cal.com提供标准化的Webhook事件通知机制,支持BOOKING_CREATED、BOOKING_CANCELLED、MEETING_ENDED等事件类型
- Webhook采用HTTP POST请求,发送JSON格式数据,包含预约详情和用户信息
- 支持重试机制,系统需实现幂等性防止重复处理
- 适合演示场景,可通过ngrok暴露本地端点或使用Cal.com测试工具模拟

**Cal.com Webhook 数据格式** (基于Cal.com官方文档):
```json
{
  "triggerEvent": "BOOKING_CREATED",
  "createdAt": "2025-12-01T10:00:00.000Z",
  "payload": {
    "uid": "cal_booking_unique_id_123",
    "title": "Career Coaching Session",
    "startTime": "2025-12-05T14:00:00.000Z",
    "endTime": "2025-12-05T15:00:00.000Z",
    "attendees": [
      {
        "name": "张三",
        "email": "zhangsan@example.com",
        "timeZone": "Asia/Shanghai"
      }
    ],
    "organizer": {
      "name": "导师李四",
      "email": "lisi@careercoach.com",
      "timeZone": "Asia/Shanghai"
    },
    "metadata": {
      "userId": "user_12345"  // 从预约链接传递的自定义参数
    }
  }
}
```

**事件类型映射到系统状态**:
- `BOOKING_CREATED` → `BookingStatus.BOOKING_CREATED`
- `BOOKING_CANCELLED` → `BookingStatus.BOOKING_CANCELLED`
- `MEETING_ENDED` → `BookingStatus.MEETING_ENDED`
- `BOOKING_NO_SHOW` → `BookingStatus.NO_SHOW`

**幂等性设计**:
- 使用`payload.uid`(Cal.com预约唯一ID)作为业务主键
- 在数据库中为`cal_booking_id`字段添加UNIQUE索引
- 插入前先检查是否存在相同`cal_booking_id`,存在则跳过插入,返回成功响应
- 状态更新时按时间戳顺序处理,防止旧事件覆盖新状态

**Alternatives Considered**:
- 使用Cal.com API轮询查询预约列表 → 拒绝:轮询效率低,实时性差,不符合Webhook推送模式
- 通过邮件解析预约信息 → 拒绝:解析复杂,不可靠,Cal.com已提供标准Webhook

---

## 2. Spring Boot 3.x + MyBatis 最佳实践

### Decision: 使用Spring Boot 3.x + MyBatis Spring Boot Starter,采用XML映射文件

**Rationale**:
- Spring Boot 3.x是当前长期支持版本,与Java 17+兼容
- MyBatis Spring Boot Starter提供自动配置,简化集成
- XML映射文件比注解更清晰,便于管理复杂SQL和参数化查询
- 符合宪章要求:不使用JPA/Hibernate,仅使用MyBatis

**依赖配置** (build.gradle):
```gradle
plugins {
    id 'java'
    id 'org.springframework.boot' version '3.2.0'
    id 'io.spring.dependency-management' version '1.1.4'
}

dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-web'
    implementation 'org.mybatis.spring.boot:mybatis-spring-boot-starter:3.0.3'
    runtimeOnly 'com.mysql:mysql-connector-j'
    testImplementation 'org.springframework.boot:spring-boot-starter-test'
}
```

**application.yml 配置**:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/career_coach?useSSL=false&serverTimezone=UTC
    username: ${DB_USERNAME:root}
    driver-class-name: com.mysql.cj.jdbc.Driver
    password: ${DB_PASSWORD:password}

mybatis:
  mapper-locations: classpath:mapper/*.xml
  type-aliases-package: org.example.careercoach.model
  configuration:
    map-underscore-to-camel-case: true  # 自动映射下划线字段到驼峰命名
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl  # 开发环境打印SQL

server:
  port: 8080
```

**参数化查询示例** (BookingMapper.xml):
```xml
<!-- 正确:使用#{param}参数化查询 -->
<select id="findByUserId" resultType="Booking">
    SELECT * FROM booking_records
    WHERE user_id = #{userId}
    ORDER BY start_time DESC
</select>

<!-- 禁止:字符串拼接会导致SQL注入 -->
<!-- 
<select id="findByUserId" resultType="Booking">
    SELECT * FROM booking_records WHERE user_id = '${userId}'
</select>
-->
```

**Alternatives Considered**:
- 使用JPA/Hibernate → 拒绝:宪章明确禁止,MyBatis更轻量且SQL可控
- 使用Spring JDBC Template → 拒绝:需要手动映射结果集,MyBatis自动映射更便捷
- 使用MyBatis注解 → 部分拒绝:简单查询可用注解,复杂SQL仍使用XML维护

---

## 3. MySQL 数据库设计

### Decision: 单表设计,使用ENUM类型约束状态,添加时间戳和唯一索引

**Rationale**:
- 演示环境数据量小(<100条),单表足够,无需分表或读写分离
- MySQL ENUM类型可强制约束状态值,防止非法状态插入
- UNIQUE索引确保Cal.com预约ID唯一性,实现幂等性
- 时间戳字段(created_at/updated_at)由数据库自动维护,保证数据一致性

**数据库表结构** (schema.sql):
```sql
CREATE DATABASE IF NOT EXISTS career_coach DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE career_coach;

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
    INDEX idx_user_id (user_id) COMMENT '用户ID索引,优化查询性能',
    INDEX idx_start_time (start_time) COMMENT '预约时间索引,优化排序查询'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约记录表';
```

**状态流转规则**:
```
PENDING (初始状态,可选)
  ↓
BOOKING_CREATED (预约确认)
  ↓
  ├─→ BOOKING_CANCELLED (用户取消)
  ├─→ MEETING_ENDED (正常结束)
  └─→ NO_SHOW (未出席)
```

**数据完整性约束**:
- `cal_booking_id` UNIQUE → 防止重复预约
- `status` ENUM → 防止非法状态值
- `start_time` NOT NULL → 预约时间必填
- `user_id` INDEX → 加速用户查询

**Alternatives Considered**:
- 分离用户表和预约表 → 拒绝:演示环境无需规范化设计,单表更简单
- 使用PostgreSQL → 拒绝:宪章要求MySQL 8.0
- 使用VARCHAR存储状态 → 拒绝:ENUM类型约束更严格,防止拼写错误

---

## 4. Webhook 错误处理和重试策略

### Decision: 服务端验证+幂等性处理+日志记录,不实现自定义重试

**Rationale**:
- Cal.com已实现Webhook重试机制,服务端只需确保幂等性即可
- 请求验证失败(格式错误、缺少字段)返回HTTP 400,Cal.com不会重试
- 数据库异常或服务器错误返回HTTP 500,Cal.com会自动重试
- 幂等性设计(通过cal_booking_id去重)确保重试不会创建重复数据

**错误处理策略**:

| 错误场景 | HTTP状态码 | 处理逻辑 | Cal.com行为 |
|---------|-----------|---------|------------|
| JSON格式错误 | 400 Bad Request | 记录错误日志,返回错误信息 | 不重试,标记失败 |
| 缺少必填字段(uid/email) | 400 Bad Request | 返回字段校验失败信息 | 不重试 |
| 重复预约(相同cal_booking_id) | 200 OK | 跳过插入,返回成功 | 认为成功,停止重试 |
| 数据库连接失败 | 500 Internal Server Error | 记录错误,抛出异常 | 自动重试(最多3次) |
| 未知事件类型 | 200 OK | 记录警告日志,忽略 | 认为成功 |

**Controller层异常处理**:
```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Result<Void>> handleIllegalArgument(IllegalArgumentException e) {
        return ResponseEntity.badRequest()
            .body(Result.error(e.getMessage()));
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleGenericException(Exception e) {
        log.error("Webhook processing failed", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(Result.error("Internal server error"));
    }
}
```

**日志记录**:
- 接收到Webhook → INFO级别,记录事件类型和预约ID
- 处理成功 → INFO级别,记录保存结果
- 重复事件 → WARN级别,记录跳过信息
- 验证失败 → ERROR级别,记录详细错误信息
- 数据库异常 → ERROR级别,记录堆栈信息

**Alternatives Considered**:
- 自己实现重试队列 → 拒绝:过度设计,Cal.com已提供重试机制
- 使用消息队列异步处理 → 拒绝:演示环境无需复杂架构,同步处理即可
- 忽略重复事件返回400 → 拒绝:应返回200让Cal.com停止重试

---

## 5. 预约链接生成策略

### Decision: 拼接Cal.com预约URL,通过查询参数传递用户ID和回调地址

**Rationale**:
- Cal.com支持通过URL参数自定义预约流程(如预填用户信息)
- 将用户ID作为metadata参数传递,Webhook回调时可识别用户
- 将系统Webhook地址作为参数,确保Cal.com知道回调目标

**URL生成逻辑**:
```java
public String generateBookingUrl(String userId) {
    String calComBaseUrl = "https://cal.com/your-coach-username/30min";
    String webhookUrl = "https://your-domain.com/api/webhook/cal";
    
    return String.format("%s?metadata[userId]=%s&webhookUrl=%s",
        calComBaseUrl, userId, URLEncoder.encode(webhookUrl, StandardCharsets.UTF_8));
}
```

**生成的URL示例**:
```
https://cal.com/career-coach/30min?metadata[userId]=user_12345&webhookUrl=https%3A%2F%2Fyour-domain.com%2Fapi%2Fwebhook%2Fcal
```

**配置化设计**:
```yaml
calcom:
  base-url: https://cal.com/career-coach/30min
  webhook-url: ${WEBHOOK_URL:http://localhost:8080/api/webhook/cal}
```

**Alternatives Considered**:
- 使用Cal.com API创建预约 → 拒绝:演示环境直接返回链接即可,无需API调用
- 在后端维护预约草稿 → 拒绝:过度设计,Cal.com已管理预约状态

---

## 6. 取消预约流程

### Decision: 返回Cal.com取消链接,由Cal.com处理取消并通过Webhook通知系统

**Rationale**:
- Cal.com提供标准取消预约页面,用户可在该页面确认取消
- 系统不直接修改预约状态,而是等待Cal.com发送BOOKING_CANCELLED事件
- 取消链接格式:`https://cal.com/booking/{uid}/cancel`
- 确保取消流程与Cal.com同步,避免状态不一致

**取消URL生成**:
```java
public String generateCancelUrl(String calBookingId) {
    return String.format("https://cal.com/booking/%s/cancel", calBookingId);
}
```

**取消流程**:
1. 用户调用`POST /api/bookings/cancel`,传入bookingId
2. 系统查询数据库,验证预约存在且状态为BOOKING_CREATED
3. 返回取消URL:`https://cal.com/booking/{uid}/cancel`
4. 用户点击链接,在Cal.com确认取消
5. Cal.com发送BOOKING_CANCELLED Webhook
6. 系统接收Webhook,更新预约状态为BOOKING_CANCELLED

**状态验证**:
- 只有`BOOKING_CREATED`状态的预约可以取消
- 已取消(BOOKING_CANCELLED)或已结束(MEETING_ENDED)的预约返回错误

**Alternatives Considered**:
- 系统直接修改状态为CANCELLED → 拒绝:与Cal.com状态不同步,可能导致数据不一致
- 调用Cal.com API取消预约 → 可选:但演示环境返回链接更简单

---

## 7. 技术风险评估

| 风险项 | 影响 | 缓解措施 |
|-------|------|---------|
| Cal.com Webhook格式变更 | 高 | 添加字段校验,未知字段忽略,版本化处理 |
| 网络延迟导致Webhook超时 | 中 | Cal.com自动重试,系统幂等性设计 |
| 数据库连接池耗尽 | 低 | 演示环境单用户,使用默认连接池配置即可 |
| 时区转换错误 | 中 | 统一使用UTC存储,查询时转换为本地时区 |
| ngrok隧道断开 | 高 | 本地开发使用ngrok,生产环境使用真实域名 |

---

## 8. 开发环境配置

### Decision: 使用Docker Compose管理MySQL,ngrok暴露Webhook端点

**MySQL Docker配置** (docker-compose.yml):
```yaml
version: '3.8'
services:
  mysql:
    image: mysql:8.0
    container_name: career_coach_mysql
    environment:
      MYSQL_ROOT_PASSWORD: password
      MYSQL_DATABASE: career_coach
    ports:
      - "3306:3306"
    volumes:
      - ./src/main/resources/schema.sql:/docker-entrypoint-initdb.d/schema.sql
      - mysql_data:/var/lib/mysql

volumes:
  mysql_data:
```

**ngrok使用**:
```bash
# 启动Spring Boot应用
./gradlew bootRun

# 在另一个终端启动ngrok
ngrok http 8080

# 将生成的https URL配置到Cal.com Webhook设置
# 例如: https://abc123.ngrok.io/api/webhook/cal
```

**Alternatives Considered**:
- 本地安装MySQL → 可选:Docker更便于环境隔离和清理
- 使用公网服务器 → 拒绝:演示环境本地开发即可

---

## Research Summary

所有技术未知项已解决,主要决策包括:

1. ✅ **Cal.com Webhook集成**: 使用标准JSON格式,通过`uid`实现幂等性
2. ✅ **Spring Boot + MyBatis**: 使用3.x版本 + XML映射文件,参数化查询防止SQL注入
3. ✅ **数据库设计**: 单表设计,ENUM约束状态,UNIQUE索引防重复
4. ✅ **错误处理**: 区分400/500状态码,依赖Cal.com重试机制
5. ✅ **预约链接**: 拼接URL传递userId参数
6. ✅ **取消流程**: 返回Cal.com取消链接,通过Webhook同步状态
7. ✅ **开发环境**: Docker Compose + ngrok

**下一步**: 进入Phase 1,生成数据模型(data-model.md)、API契约(contracts/)和快速开始指南(quickstart.md)。
