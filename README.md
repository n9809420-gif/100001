# 任务计划管理系统 - 后端服务

## 项目简介

这是一个基于 Spring Boot 的任务计划管理系统后端服务，提供用户认证、任务管理、每日任务和日历数据的 RESTful API。

## 技术栈

- **语言**: Java 17
- **框架**: Spring Boot 3.2.5
- **数据库**: SQLite
- **构建工具**: Maven

## 项目结构

```
backend/
├── src/main/java/com/example/taskmanager/
│   ├── controller/          # REST API 控制器
│   │   ├── UserController.java       # 用户认证相关接口
│   │   ├── TaskController.java       # 任务管理接口
│   │   └── DailyTaskController.java  # 每日任务接口
│   ├── service/             # 业务逻辑层
│   │   ├── UserService.java
│   │   ├── TaskService.java
│   │   └── DailyTaskService.java
│   ├── repository/          # 数据访问层
│   │   ├── UserRepository.java
│   │   ├── TaskRepository.java
│   │   └── DailyTaskRepository.java
│   ├── entity/              # 实体类
│   │   ├── User.java
│   │   ├── Task.java
│   │   └── DailyTask.java
│   ├── dto/                 # 数据传输对象
│   │   ├── LoginRequest.java
│   │   ├── RegisterRequest.java
│   │   └── ForgetPasswordRequest.java
│   └── TaskManagerApplication.java  # 启动类
├── src/main/resources/
│   └── application.yml      # 应用配置
├── example_db.sqlite        # SQLite 数据库文件
└── pom.xml                  # Maven 配置
```

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+

### 启动方式

1. **进入项目目录**
```bash
cd backend
```

2. **编译项目**
```bash
mvn clean compile
```

3. **运行项目**
```bash
mvn spring-boot:run
```

服务默认运行在 `http://localhost:8080`

### 打包部署

```bash
mvn clean package
java -jar target/task-manager-1.0.0.jar
```

## API 接口

### 用户认证

| 接口 | 方法 | 描述 |
|------|------|------|
| `/api/user/login` | POST | 用户登录 |
| `/api/user/register` | POST | 用户注册 |
| `/api/user/verify-security-questions` | POST | 验证安全问题 |
| `/api/user/reset-password` | POST | 重置密码 |

### 任务管理

| 接口 | 方法 | 描述 |
|------|------|------|
| `/api/task/all/{userId}` | GET | 获取用户所有任务 |
| `/api/task/create` | POST | 创建任务 |
| `/api/task/update/{id}` | PUT | 更新任务 |
| `/api/task/delete/{id}` | DELETE | 删除任务 |

### 每日任务

| 接口 | 方法 | 描述 |
|------|------|------|
| `/api/daily-task/{userId}` | GET | 获取用户每日任务 |
| `/api/daily-task/save` | POST | 保存每日任务 |
| `/api/daily-task/calendar/{userId}/{startDate}/{endDate}` | GET | 获取日历数据 |

## 数据库设计

### 用户表 (user)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | INTEGER | 主键 |
| username | VARCHAR | 用户名 |
| password | VARCHAR | 密码(加密) |
| securityQuestion1 | VARCHAR | 安全问题1 |
| securityAnswer1 | VARCHAR | 安全答案1 |
| securityQuestion2 | VARCHAR | 安全问题2 |
| securityAnswer2 | VARCHAR | 安全答案2 |
| createdAt | TIMESTAMP | 创建时间 |

### 任务表 (task)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | INTEGER | 主键 |
| userId | INTEGER | 用户ID |
| name | VARCHAR | 任务名称 |
| parentId | INTEGER | 父任务ID(一级任务为NULL) |
| deadline | DATE | 截止日期 |
| isImportant | BOOLEAN | 是否重要 |
| estimatedHours | DOUBLE | 预估时长 |
| createdAt | TIMESTAMP | 创建时间 |

### 每日任务表 (daily_task)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | INTEGER | 主键 |
| userId | INTEGER | 用户ID |
| taskId | INTEGER | 任务ID |
| date | DATE | 日期 |
| plannedHours | DOUBLE | 计划投入时长 |
| hoursSpent | DOUBLE | 实际投入时长 |

## 配置说明

`application.yml` 主要配置：

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:sqlite:example_db.sqlite
    driver-class-name: org.sqlite.JDBC
  jpa:
    database-platform: org.hibernate.community.dialect.SQLiteDialect
    hibernate:
      ddl-auto: update
```

## 许可证

MIT License