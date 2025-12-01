# Quick Start Guide: Career Coach 预约系统

**Feature**: Career Coach 预约系统  
**Date**: 2025-12-01  
**Branch**: `001-booking-system`

## 概述

本指南提供快速启动Career Coach预约系统的步骤,包括环境准备、数据库初始化、服务启动和API测试。

---

## 前置条件

### 必需软件

| 软件 | 版本要求 | 用途 | 安装检查 |
|-----|---------|------|---------|
| Java JDK | 17+ | 运行Spring Boot应用 | `java -version` |
| MySQL | 8.0+ | 数据库存储 | `mysql --version` |
| Gradle | 7.6+ (或使用Wrapper) | 项目构建 | `./gradlew --version` |
| ngrok | 最新版 (可选) | 暴露本地Webhook端点 | `ngrok version` |
| curl/Postman | 最新版 | API测试工具 | `curl --version` |

### 可选软件

- **Docker & Docker Compose**: 快速启动MySQL容器(推荐)
- **Git**: 版本控制和分支管理

---

## 快速启动 (5分钟)

### Step 1: 克隆项目并切换分支

```bash
# 克隆项目
git clone <repository-url> career-coach
cd career-coach

# 切换到预约系统分支
git checkout 001-booking-system
```

### Step 2: 启动MySQL数据库

**选项A: 使用Docker Compose (推荐)**

```bash
# 创建docker-compose.yml (如果不存在)
cat > docker-compose.yml <<EOF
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
EOF

# 启动MySQL容器
docker-compose up -d

# 等待MySQL启动完成(约10秒)
sleep 10
```

**选项B: 使用本地MySQL**

```bash
# 登录MySQL
mysql -u root -p

# 创建数据库
CREATE DATABASE career_coach DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# 导入表结构
USE career_coach;
SOURCE src/main/resources/schema.sql;

# 退出MySQL
exit;
```

### Step 3: 配置数据库连接

编辑 `src/main/resources/application.yml`,确认数据库配置:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/career_coach?useSSL=false&serverTimezone=UTC
    username: root
    password: password  # 修改为你的MySQL密码
    driver-class-name: com.mysql.cj.jdbc.Driver
```

**使用环境变量(可选,更安全)**:

```bash
export DB_USERNAME=root
export DB_PASSWORD=your_password
```

然后修改application.yml:

```yaml
spring:
  datasource:
    username: ${DB_USERNAME:root}
    password: ${DB_PASSWORD:password}
```

### Step 4: 启动Spring Boot应用

```bash
# 使用Gradle Wrapper启动
./gradlew bootRun

# 或者先编译再运行
./gradlew build
java -jar build/libs/career-coach-1.0-SNAPSHOT.jar
```

**启动成功标志**:

```
Started CareerCoachApplication in 3.456 seconds
```

应用将在 `http://localhost:8080` 启动。

### Step 5: 验证API可用性

```bash
# 测试获取预约链接
curl -X POST http://localhost:8080/api/booking-url \
  -H "Content-Type: application/json" \
  -d '{"userId": "user_test_001"}'

# 预期响应
{
  "success": true,
  "message": "预约链接生成成功",
  "data": {
    "bookingUrl": "https://cal.com/career-coach/30min?metadata[userId]=user_test_001&webhookUrl=..."
  }
}
```

✅ **快速启动完成!** 现在你可以继续完整演示流程。

---

## 完整演示流程 (15分钟)

### 1. 配置Cal.com Webhook

#### 使用ngrok暴露本地端点

```bash
# 在新终端启动ngrok
ngrok http 8080

# 记录生成的公网URL,例如:
# Forwarding: https://abc123.ngrok.io -> http://localhost:8080
```

#### 在Cal.com配置Webhook

1. 登录Cal.com账户
2. 进入 **Settings** > **Developer** > **Webhooks**
3. 点击 **Add Webhook**
4. 配置参数:
   - **Subscriber URL**: `https://abc123.ngrok.io/api/webhook/cal`
   - **Event Triggers**: 勾选 `BOOKING_CREATED`, `BOOKING_CANCELLED`, `MEETING_ENDED`
5. 保存配置

### 2. 获取预约链接

```bash
curl -X POST http://localhost:8080/api/booking-url \
  -H "Content-Type: application/json" \
  -d '{"userId": "user_demo_001"}'
```

**响应示例**:

```json
{
  "success": true,
  "message": "预约链接生成成功",
  "data": {
    "bookingUrl": "https://cal.com/career-coach/30min?metadata[userId]=user_demo_001&webhookUrl=https%3A%2F%2Fabc123.ngrok.io%2Fapi%2Fwebhook%2Fcal"
  }
}
```

### 3. 模拟预约创建 (Cal.com Webhook)

**选项A: 在Cal.com完成真实预约**

1. 复制上一步返回的 `bookingUrl`
2. 在浏览器中打开链接
3. 选择时间并填写信息
4. 完成预约(可能需要支付,演示环境可跳过)
5. Cal.com自动发送Webhook到你的系统

**选项B: 手动发送模拟Webhook (测试环境)**

```bash
curl -X POST http://localhost:8080/api/webhook/cal \
  -H "Content-Type: application/json" \
  -d '{
    "triggerEvent": "BOOKING_CREATED",
    "createdAt": "2025-12-01T10:00:00.000Z",
    "payload": {
      "uid": "cal_demo_12345",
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
        "userId": "user_demo_001"
      }
    }
  }'
```

**预期响应**:

```json
{
  "success": true,
  "message": "预约创建成功",
  "data": null
}
```

**验证数据库**:

```bash
# 连接MySQL
mysql -u root -p career_coach

# 查询预约记录
SELECT * FROM booking_records WHERE user_id = 'user_demo_001';
```

### 4. 查询预约列表

```bash
curl -X GET "http://localhost:8080/api/bookings?userId=user_demo_001"
```

**响应示例**:

```json
{
  "success": true,
  "message": "查询成功",
  "data": [
    {
      "id": 1,
      "calBookingId": "cal_demo_12345",
      "userId": "user_demo_001",
      "userName": "张三",
      "userEmail": "zhangsan@example.com",
      "coachName": "李四",
      "coachEmail": "lisi@coach.com",
      "startTime": "2025-12-10T14:00:00",
      "endTime": "2025-12-10T15:00:00",
      "status": "BOOKING_CREATED",
      "createdAt": "2025-12-01T10:05:00",
      "updatedAt": "2025-12-01T10:05:00"
    }
  ]
}
```

### 5. 取消预约

```bash
curl -X POST http://localhost:8080/api/bookings/cancel \
  -H "Content-Type: application/json" \
  -d '{"bookingId": 1}'
```

**响应示例**:

```json
{
  "success": true,
  "message": "取消链接生成成功",
  "data": {
    "cancelUrl": "https://cal.com/booking/cal_demo_12345/cancel"
  }
}
```

用户点击 `cancelUrl` 在Cal.com确认取消后,系统会接收到 `BOOKING_CANCELLED` Webhook并更新状态。

### 6. 模拟取消Webhook

```bash
curl -X POST http://localhost:8080/api/webhook/cal \
  -H "Content-Type: application/json" \
  -d '{
    "triggerEvent": "BOOKING_CANCELLED",
    "createdAt": "2025-12-01T11:00:00.000Z",
    "payload": {
      "uid": "cal_demo_12345"
    }
  }'
```

**验证状态更新**:

```bash
curl -X GET "http://localhost:8080/api/bookings?userId=user_demo_001"
```

预约状态应变为 `BOOKING_CANCELLED`。

---

## API端点总览

| 方法 | 路径 | 功能 | 示例 |
|-----|------|------|------|
| POST | `/api/booking-url` | 获取预约链接 | `{"userId": "user_001"}` |
| GET | `/api/bookings` | 查询预约列表 | `?userId=user_001` |
| POST | `/api/bookings/cancel` | 取消预约 | `{"bookingId": 1}` |
| POST | `/api/webhook/cal` | 接收Cal.com回调 | (Cal.com自动发送) |

详细API文档见: [OpenAPI规范](./contracts/booking-api.yaml)

---

## 常见问题

### Q1: MySQL连接失败 "Access denied for user 'root'"

**解决方案**:
```bash
# 重置MySQL密码
mysql -u root -p
ALTER USER 'root'@'localhost' IDENTIFIED BY 'new_password';
FLUSH PRIVILEGES;

# 或使用环境变量
export DB_PASSWORD=your_password
./gradlew bootRun
```

### Q2: 启动时报错 "Table 'booking_records' doesn't exist"

**解决方案**:
```bash
# 手动导入表结构
mysql -u root -p career_coach < src/main/resources/schema.sql

# 或使用Docker Compose重新初始化
docker-compose down -v
docker-compose up -d
```

### Q3: Webhook接收不到Cal.com回调

**排查步骤**:
1. 检查ngrok是否正常运行: `curl https://abc123.ngrok.io/api/webhook/cal`
2. 检查Cal.com Webhook配置中的URL是否正确
3. 查看应用日志是否有错误信息
4. 使用curl手动发送测试Webhook验证接口可用性

### Q4: 预约状态无法更新

**解决方案**:
```bash
# 检查数据库状态字段约束
mysql -u root -p career_coach
DESCRIBE booking_records;

# 确认status字段为ENUM类型,包含所需状态值
# 查看错误日志
tail -f logs/spring-boot-logger.log
```

### Q5: 幂等性测试失败(重复插入)

**验证方案**:
```bash
# 发送相同uid的Webhook两次
curl -X POST http://localhost:8080/api/webhook/cal -H "Content-Type: application/json" -d '...'
curl -X POST http://localhost:8080/api/webhook/cal -H "Content-Type: application/json" -d '...'

# 查询数据库,应只有一条记录
mysql -u root -p career_coach -e "SELECT COUNT(*) FROM booking_records WHERE cal_booking_id='cal_demo_12345';"
```

---

## 测试数据清理

```bash
# 清空预约记录表
mysql -u root -p career_coach -e "TRUNCATE TABLE booking_records;"

# 或删除特定用户的预约
mysql -u root -p career_coach -e "DELETE FROM booking_records WHERE user_id='user_demo_001';"
```

---

## 下一步

✅ **系统已启动**: 现在可以开始实现代码

**推荐开发顺序** (参考 `tasks.md`):
1. DTO和实体类定义
2. Mapper接口和XML映射
3. Service层业务逻辑
4. Controller层API实现
5. 全局异常处理
6. 集成测试

**演示录屏准备**:
1. 准备Postman Collection或curl脚本
2. 启动ngrok暴露Webhook端点
3. 演示完整流程:获取链接 → 预约 → 查询 → 取消
4. 录制屏幕(推荐QuickTime/OBS)

---

**相关文档**:
- [数据模型设计](./data-model.md)
- [API契约](./contracts/booking-api.yaml)
- [技术研究](./research.md)
- [实现计划](./plan.md)
