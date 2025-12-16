# GitBook Derby 文档管理系统

## 项目简介

GitBook Derby 是一个基于 Spring Boot 和 Derby 数据库的文档管理系统，用于管理和展示 GitBook 格式的文档。

## 技术栈

- **后端框架**：Spring Boot 2.7.x
- **持久层**：MyBatis Plus
- **数据库**：Derby 嵌入式数据库
- **API设计**：RESTful API

## 功能特性

- 文章分类管理
- 文章内容管理
- 文档版本控制
- 支持Markdown格式
- 响应式设计

## 项目结构

```
gitbook-derby/
├── backend/                 # 后端应用
│   ├── src/main/java/       # Java 源代码
│   ├── src/main/resources/  # 配置文件
│   └── pom.xml              # Maven 配置
├── .gitignore               # Git 忽略文件
└── README.md                # 项目说明文档
```

## 快速开始

### 环境要求

- JDK 1.8+或JDK 11+
- Maven 3.6+

### 运行项目

1. 克隆项目到本地
2. 进入backend目录
3. 执行以下命令：

```bash
mvn spring-boot:run
```

4. 访问 http://localhost:8085

## 数据库配置

项目使用 Derby 嵌入式数据库，默认配置为：

- 数据库路径：`gitbook-derby.db`
- 自动创建：`true`

可以通过修改 `application.yml` 文件中的数据库配置来更改。

## API 接口

### 文章分类
- GET /api/categories - 获取所有分类
- POST /api/categories - 创建分类
- PUT /api/categories/{id} - 更新分类
- DELETE /api/categories/{id} - 删除分类

### 文章内容
- GET /api/articles - 获取所有文章
- GET /api/articles/{id} - 获取文章详情
- POST /api/articles - 创建文章
- PUT /api/articles/{id} - 更新文章
- DELETE /api/articles/{id} - 删除文章

## 开发指南

### 目录结构

```
backend/src/main/java/com/example/gitbook/
├── controller/    # 控制器层
├── entity/        # 实体类
├── mapper/        # Mapper 接口
├── service/       # 服务层
└── GitBookApplication.java  # 启动类
```

### 构建项目

```bash
mvn clean package
```

## 注意事项

- 确保 `application.yml` 文件中的数据库路径配置正确
- 项目默认使用8085端口

## 许可证

[MIT License]
