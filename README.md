# Career Coach 预约系统

## 概述

Career Coach 预约系统是一个基于 Spring Boot 的预约管理系统,集成 Cal.com 实现在线预约功能。

## 技术栈

- **Java**: 17+
- **Spring Boot**: 3.2.0
- **MyBatis**: 3.0.3
- **MySQL**: 8.0
- **Gradle**: 7.6+

## 快速启动

### 前置要求

- **JDK 17**: 项目配置使用 `/Users/yyh/Downloads/jdk-17.0.17.jdk`
- **MySQL 8.0**: 通过 Docker Compose 或本地安装
- **Gradle**: 使用项目自带的 Gradle Wrapper

### 1. 启动 MySQL 数据库

使用 Docker Compose:

```bash
docker-compose up -d
```

或手动创建数据库:

```bash
mysql -u root -p < src/main/resources/schema.sql
```

### 2. 配置环境变量(可选)

```bash
export DB_USERNAME=root
export DB_PASSWORD=your_password
export WEBHOOK_URL=http://localhost:8080/api/webhook/cal
```

### 3. 启动应用

**方式一：使用启动脚本（推荐）**

```bash
./run.sh
```

**方式二：手动设置 JAVA_HOME**

```bash
export JAVA_HOME=/Users/yyh/Downloads/jdk-17.0.17.jdk/Contents/Home
./gradlew bootRun
```

**方式三：直接运行 JAR**

```bash
export JAVA_HOME=/Users/yyh/Downloads/jdk-17.0.17.jdk/Contents/Home
java -jar build/libs/Career-Coach-1.0-SNAPSHOT.jar
```

应用将在 `http://localhost:8080` 启动。

## API 使用示例

### 1. 获取预约链接

```bash
curl -X POST http://localhost:8080/api/booking-url \
  -H "Content-Type: application/json" \
  -d '{"userId": "user_001"}'
```

### 2. 查询预约列表

```bash
curl -X GET "http://localhost:8080/api/bookings?userId=user_001"
```

### 3. 取消预约

```bash
curl -X POST http://localhost:8080/api/bookings/cancel \
  -H "Content-Type: application/json" \
  -d '{"bookingId": 1}'
```

### 4. 模拟 Webhook 回调

```bash
curl -X POST http://localhost:8080/api/webhook/cal \
  -H "Content-Type: application/json" \
  -d '{
    "triggerEvent": "BOOKING_CREATED",
    "createdAt": "2025-12-01T10:00:00.000Z",
    "payload": {
      "uid": "cal_demo_123",
      "title": "Career Coaching Session",
      "startTime": "2025-12-10T14:00:00.000Z",
      "endTime": "2025-12-10T15:00:00.000Z",
      "attendees": [
        {
          "name": "张三",
          "email": "zhangsan@example.com",
          "timeZone": "Asia/Shanghai"
        }
      ],
      "organizer": {
        "name": "李四",
        "email": "lisi@coach.com",
        "timeZone": "Asia/Shanghai"
      },
      "metadata": {
        "userId": "user_001"
      }
    }
  }'
```

## 项目结构

```
src/main/java/org/example/careercoach/
├── CareerCoachApplication.java     # 主应用类
├── controller/                     # 控制器层
│   ├── BookingController.java      # 预约管理接口
│   ├── WebhookController.java      # Webhook 回调接口
│   └── GlobalExceptionHandler.java # 全局异常处理
├── service/                        # 服务层
│   ├── BookingService.java         # 预约业务逻辑
│   └── WebhookService.java         # Webhook 处理逻辑
├── mapper/                         # 数据访问层
│   └── BookingMapper.java          # MyBatis 接口
├── model/                          # 实体类
│   ├── Booking.java                # 预约实体
│   └── BookingStatus.java          # 预约状态枚举
└── dto/                            # 数据传输对象
    ├── Result.java                 # 统一响应包装
    ├── BookingResponse.java        # 预约响应
    ├── WebhookPayload.java         # Webhook 数据
    └── ...
```

## 数据库设计

### booking_records 表

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| cal_booking_id | VARCHAR(255) | Cal.com 预约 ID (唯一) |
| user_id | VARCHAR(100) | 用户 ID |
| user_name | VARCHAR(255) | 用户姓名 |
| user_email | VARCHAR(255) | 用户邮箱 |
| coach_name | VARCHAR(255) | 导师姓名 |
| coach_email | VARCHAR(255) | 导师邮箱 |
| start_time | DATETIME | 预约开始时间 |
| end_time | DATETIME | 预约结束时间 |
| status | ENUM | 预约状态 |
| created_at | TIMESTAMP | 创建时间 |
| updated_at | TIMESTAMP | 更新时间 |

### 预约状态流转

```
PENDING → BOOKING_CREATED → BOOKING_CANCELLED/MEETING_ENDED/NO_SHOW
```

## Cal.com 集成

### 配置 Webhook

1. 在 Cal.com 设置中添加 Webhook
2. 设置 Subscriber URL: `http://your-domain/api/webhook/cal`
3. 选择事件: BOOKING_CREATED, BOOKING_CANCELLED, MEETING_ENDED

### 使用 ngrok 暴露本地端点

```bash
ngrok http 8080
# 将生成的 URL 配置到 Cal.com
```

## 开发指南

### 代码规范

- 所有 SQL 查询必须使用参数化查询 `#{param}`
- 禁止字符串拼接构建 SQL
- 所有 public 方法添加 JavaDoc 注释
- 遵循 RESTful API 设计规范

### 安全规范

- userId 验证:非空,长度 1-100
- 使用 MyBatis 参数化查询防止 SQL 注入
- 敏感配置通过环境变量注入
- 状态流转验证

## 测试

### 启动测试

```bash
./gradlew test
```

### 手动测试

参考 `specs/001-booking-system/quickstart.md` 中的完整演示流程。

## 相关文档

- [需求规范](specs/001-booking-system/spec.md)
- [实施计划](specs/001-booking-system/plan.md)
- [数据模型](specs/001-booking-system/data-model.md)
- [API 契约](specs/001-booking-system/contracts/booking-api.yaml)
- [快速开始](specs/001-booking-system/quickstart.md)

## License

MIT
