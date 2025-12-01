# Career Coach

一个连接求职者与职业导师的在线辅导平台后端服务。

## 项目简介

Career Coach 系统通过集成 Cal.com 和 Stripe,提供用户预约职业导师 1-on-1 视频辅导课程的功能。

## 技术栈

- **语言**: Java 17+
- **框架**: Spring Boot 3.x
- **数据库**: MySQL 8.0
- **持久化**: MyBatis
- **构建工具**: Gradle

## 核心功能

- 获取预约链接 (POST /api/booking-url)
- 查询我的预约 (GET /api/bookings)
- 取消预约 (POST /api/bookings/cancel)
- 接收Cal.com回调 (POST /api/webhook/cal)

## 快速开始

### 环境要求

- JDK 17+
- MySQL 8.0
- Gradle 7.x+

### 本地运行

1. 克隆项目
```bash
git clone https://github.com/happy-banana-yeah/Career_Coach.git
cd Career_Coach
```

2. 配置数据库
- 创建MySQL数据库
- 修改 `src/main/resources/application.yml` 中的数据库连接信息

3. 启动服务
```bash
./gradlew bootRun
```

4. 服务将在 `http://localhost:8080` 启动

## API文档

详见 `req.md` 文件中的接口说明。

## 项目架构

```
src/main/java/org/example/careercoach/
├── controller/  # REST接口层
├── service/     # 业务逻辑层
├── mapper/      # MyBatis数据访问层
├── model/       # 实体类和枚举
└── dto/         # 数据传输对象
```

## 开发原则

本项目遵循简洁优先原则,详见 `.specify/memory/constitution.md` 项目宪章。

## License

MIT
