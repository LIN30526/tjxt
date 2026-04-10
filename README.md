

# 天际教育在线学习平台

天际教育是一个功能完善的在线教育平台，基于微服务架构构建，提供完整的课程学习、考试测评、支付兑换等教育相关功能。

## 项目简介

天际教育在线学习平台是一个企业级的在线教育解决方案，采用Spring Cloud微服务架构，集成了课程管理、学习跟踪、在线支付、消息通知等核心功能模块。

## 技术栈

- **后端框架**: Spring Boot 3.x + Spring Cloud
- **数据库**: MySQL + Redis
- **消息队列**: RabbitMQ
- **分布式锁**: Redisson
- **定时任务**: XXL-Job
- **对象存储**: 阿里云OSS / 腾讯云COS
- **视频点播**: 腾讯云VOD

## 模块说明

| 模块 | 说明 |
|------|------|
| tj-api | API公共模块，包含Feign客户端、DTO定义、缓存接口等 |
| tj-auth | 认证授权服务，负责用户登录、角色权限管理、JWT令牌 |
| tj-common | 公共模块，工具类、异常定义、配置自动装配 |
| tj-course | 课程服务，课程分类、目录、题目管理 |
| tj-data | 数据中心，统计分析、看板数据 |
| tj-exam | 考试服务，题目管理、题目业务关联 |
| tj-gateway | 网关服务，请求路由、权限校验 |
| tj-learning | 学习服务、课表、学习记录、笔记、问答、积分 |
| tj-media | 媒资服务，文件上传、视频管理 |
| tj-message | 消息服务，短信、通知、站内信 |
| tj-pay | 支付服务，微信支付、支付宝支付、退款 |
| tj-promotion | 推广服务，优惠券、兑换码 |

## 核心功能

### 课程模块
- 课程分类管理（三级分类）
- 课程内容编辑（草稿/发布状态）
- 课程目录管理（章节/小节/练习）
- 课程上架/下架
- 视频媒资管理

### 学习模块
- 我的课表
- 学习记录追踪
- 互动问答
- 学习笔记
- 积分排行榜
- 签到功能

### 考试模块
- 题目管理
- 题目类型支持（单选/多选/判断/简答等）
- 题目难度设置
- 题目业务关联

### 支付模块
- 微信支付
- 支付宝支付
- 退款处理
- 支付订单管理

### 消息模块
- 短信发送（阿里云/腾讯云/UC短信）
- 通知模板
- 站内消息
- 用户私信

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- Redis 6.0+
- RabbitMQ 3.8+

### 构建项目

```bash
# 克隆项目
git clone https://gitee.com/zhijun.zhang/tjxt.git

# 构建
mvn clean package -DskipTests
```

### 服务启动

各服务模块独立启动，依赖项：
1. tj-common（公共模块）
2. tj-api（API定义）
3. 各业务服务（tj-auth/tj-course/tj-learning等）
4. tj-gateway（网关）

```bash
# 启动认证服务
cd tj-auth/tj-auth-service
java -jar tj-auth-service.jar

# 启动课程服务
cd tj-course
java -jar tj-course.jar
```

## 配置说明

配置文件位于各模块的 `src/main/resources/application.yml`

关键配置项：
- 数据库连接配置
- Redis连接配置  
- RabbitMQ连接配置
- 云存储配置（阿里云/腾讯云）

## 贡献指南

欢迎提交Pull Request，请确保代码符合项目规范。

## 许可证

本项目仅供学习交流使用。