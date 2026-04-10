# SkyEducation Online Learning Platform

SkyEducation is a fully-featured online education platform built on a microservices architecture, offering comprehensive educational functionalities including course learning, exams and assessments, payment and redemption.

## Project Overview

SkyEducation Online Learning Platform is an enterprise-grade online education solution built on the Spring Cloud microservices architecture, integrating core modules such as course management, learning tracking, online payment, and message notifications.

## Technology Stack

- **Backend Framework**: Spring Boot 3.x + Spring Cloud  
- **Database**: MySQL + Redis  
- **Message Queue**: RabbitMQ  
- **Distributed Lock**: Redisson  
- **Scheduled Tasks**: XXL-Job  
- **Object Storage**: Alibaba Cloud OSS / Tencent Cloud COS  
- **Video On-Demand**: Tencent Cloud VOD  

## Module Description

| Module | Description |
|--------|-------------|
| tj-api | API common module, containing Feign clients, DTO definitions, cache interfaces, etc. |
| tj-auth | Authentication and authorization service, handling user login, role and permission management, JWT tokens |
| tj-common | Common module, providing utility classes, exception definitions, and auto-configuration |
| tj-course | Course service, managing course categories, directories, and questions |
| tj-data | Data center, for statistical analysis and dashboard data |
| tj-exam | Exam service, managing questions and their business associations |
| tj-gateway | Gateway service, handling request routing and permission validation |
| tj-learning | Learning service, managing course schedules, learning records, notes, Q&A, and points |
| tj-media | Media service, handling file uploads and video management |
| tj-message | Message service, supporting SMS, notifications, and in-platform messages |
| tj-pay | Payment service, supporting WeChat Pay, Alipay, and refund processing |
| tj-promotion | Promotion service, managing coupons and redemption codes |

## Core Features

### Course Module
- Course category management (three-level hierarchy)
- Course content editing (draft/published states)
- Course directory management (sections, subsections, exercises)
- Course listing/unlisting
- Video media management

### Learning Module
- My course schedule
- Learning progress tracking
- Interactive Q&A
- Learning notes
- Points leaderboard
- Check-in functionality

### Exam Module
- Question management
- Support for question types (single choice, multiple choice, true/false, short answer, etc.)
- Question difficulty settings
- Business association of questions

### Payment Module
- WeChat Pay
- Alipay
- Refund processing
- Payment order management

### Message Module
- SMS sending (Alibaba Cloud / Tencent Cloud / UC SMS)
- Notification templates
- In-platform messages
- Private messaging between users

## Quick Start

### Environment Requirements

- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- Redis 6.0+
- RabbitMQ 3.8+

### Build the Project

```bash
# Clone the project
git clone https://gitee.com/zhijun.zhang/tjxt.git

# Build
mvn clean package -DskipTests
```

### Start Services

Each service module starts independently. Dependencies:
1. tj-common (common module)
2. tj-api (API definitions)
3. Business services (tj-auth, tj-course, tj-learning, etc.)
4. tj-gateway (gateway)

```bash
# Start authentication service
cd tj-auth/tj-auth-service
java -jar tj-auth-service.jar

# Start course service
cd tj-course
java -jar tj-course.jar
```

## Configuration Guide

Configuration files are located in each module’s `src/main/resources/application.yml`.

Key configuration items:
- Database connection settings
- Redis connection settings
- RabbitMQ connection settings
- Cloud storage settings (Alibaba Cloud / Tencent Cloud)

## Contribution Guidelines

Pull requests are welcome. Please ensure your code complies with the project's coding standards.

## License

This project is intended solely for learning and communication purposes.