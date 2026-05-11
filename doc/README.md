# Water 模板系统

基于 RuoYi 框架的企业级开发模板，采用 Spring Boot + MyBatis Plus + Vue.js 技术栈。

![Java](https://img.shields.io/badge/Java-8+-brightgreen)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.x-brightgreen)
![MyBatis Plus](https://img.shields.io/badge/MyBatis%20Plus-3.4.x-brightgreen)
![Vue](https://img.shields.io/badge/Vue-2.x-brightgreen)
![License](https://img.shields.io/badge/license-MIT-blue.svg)

## 目录

- [项目简介](#项目简介)
- [技术栈](#技术栈)
- [项目结构](#项目结构)
- [快速开始](#快速开始)
- [配置说明](#配置说明)
- [开发指南](#开发指南)
- [部署](#部署)
- [常见问题](#常见问题)
- [贡献](#贡献)
- [许可证](#许可证)

## 项目简介

Water 模板系统是一个基于 RuoYi 框架的企业级快速开发平台，提供了完整的权限管理、代码生成、系统监控等功能。该项目已将所有包名从 `com.youlu` 更新为 `com.water`。

### 核心功能

- ✅ **用户权限管理** - 基于 RBAC 的权限控制
- ✅ **代码生成器** - 自动生成前后端代码
- ✅ **系统监控** - 实时监控服务器状态
- ✅ **定时任务** - 基于 Quartz 的任务调度
- ✅ **文件上传** - 支持本地和 MinIO 存储
- ✅ **多数据源** - 支持动态多数据源切换
- ✅ **API 文档** - 集成 Swagger 3.0

## 技术栈

### 后端
- **框架**: Spring Boot 2.7.x
- **ORM**: MyBatis Plus 3.4.x
- **数据库连接池**: Druid 1.2.23
- **安全框架**: Spring Security 5.7.x
- **JWT 令牌**: 0.9.1
- **JSON 处理**: FastJSON 2.0.43
- **文档生成**: Swagger 3.0 (Knife4j)
- **模板引擎**: Velocity 2.3
- **工具类**: Hutool, Apache Commons

### 前端
- **框架**: Vue 2.x
- **UI 组件**: Element UI
- **状态管理**: Vuex
- **路由**: Vue Router
- **HTTP 客户端**: Axios

### 数据库
- **主数据库**: MySQL 5.7+ / 8.0+
- **缓存**: Redis (可选)

## 项目结构

```
water/
├── water-admin/          # 后台服务入口模块
├── water-common/         # 通用工具模块
├── water-framework/      # 框架核心模块
├── water-system/         # 系统业务模块
├── water-quartz/         # 定时任务模块
├── water-generator/      # 代码生成模块
├── youlu-ui/            # 前端 Vue 项目
├── doc/                 # 文档目录
├── sql/                 # 数据库脚本
└── bin/                 # 启动脚本
```

### 模块说明

| 模块 | 说明 |
|------|------|
| water-admin | Spring Boot 应用启动入口，包含 Web 配置 |
| water-common | 通用工具类、常量、枚举、基础实体 |
| water-framework | 核心框架配置（安全、日志、切面等） |
| water-system | 系统管理业务（用户、角色、权限等） |
| water-quartz | 定时任务管理 |
| water-generator | 代码生成器 |

## 快速开始

### 环境要求

- JDK 1.8+
- Maven 3.6+
- MySQL 5.7+
- Node.js 14+ (前端)

### 1. 克隆项目

```bash
git clone <your-repo-url>
cd water/youlutemplate
```

### 2. 数据库配置

1. 创建数据库 `water`
2. 导入 `sql/` 目录下的 SQL 脚本
3. 修改 `water-admin/src/main/resources/application-druid.yml` 中的数据库连接配置

```yaml
spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/water?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8
    username: root
    password: your_password
```

### 3. 后端编译与运行

```bash
# 编译项目
mvn clean install -DskipTests

# 运行后端服务
cd water-admin
mvn spring-boot:run

# 或者直接运行主类
# com.water.RuoYiApplication
```

服务启动后访问：http://localhost:8080

### 4. 前端运行

```bash
cd youlu-ui

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端访问：http://localhost:80

### 5. 使用启动脚本（Windows）

```bash
# 启动后端
bin\run.bat

# 或使用 PowerShell
.\ry.bat
```

## 配置说明

### 核心配置文件

| 文件 | 说明 |
|------|------|
| application.yml | 主配置文件 |
| application-druid.yml | 数据库配置 |
| application-dev.yml | 开发环境配置 |
| logback.xml | 日志配置 |

### 主要配置项

```yaml
# 服务端口
server:
  port: 8080
  context-path: /

# 文件上传路径
ruoyi:
  profile: D:/ruoyi/uploadPath

# MinIO 配置
minio:
  url: http://localhost:9000
  accessKey: your_access_key
  secretKey: your_secret_key
  bucketName: your_bucket

# 日志级别
logging:
  level:
    com.water: debug
```

## 开发指南

### 1. 添加新模块

1. 在 `water-system` 模块中创建业务逻辑
2. 在 `water-admin` 中添加 Controller
3. 使用代码生成器快速生成基础代码

### 2. 使用代码生成器

1. 访问系统监控 -> 代码生成
2. 导入数据库表
3. 配置生成信息
4. 下载生成的代码

### 3. API 文档

启动项目后访问：http://localhost:8080/swagger-ui/

### 4. 权限配置

在 Controller 中使用注解：

```java
@RequiresPermissions("system:user:list")
@GetMapping("/list")
public TableDataInfo list(SysUser user) {
    // ...
}
```

## 部署

### 生产环境打包

```bash
# 后端打包
mvn clean package -DskipTests

# 前端打包
cd youlu-ui
npm run build:prod
```

### Docker 部署

```dockerfile
FROM openjdk:8-jre-alpine
COPY water-admin/target/water-admin.jar /app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

### Nginx 配置示例

```nginx
server {
    listen 80;
    server_name your-domain.com;

    location / {
        root /usr/share/nginx/html;
        index index.html;
        try_files $uri $uri/ /index.html;
    }

    location /prod-api/ {
        proxy_pass http://localhost:8080/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

## 常见问题

### 1. 项目启动失败

- 检查数据库连接配置
- 确认端口未被占用
- 查看日志文件定位错误

### 2. 前端跨域问题

开发环境已在 `vue.config.js` 中配置代理，生产环境使用 Nginx 反向代理。

### 3. 文件上传失败

- 检查 `ruoyi.profile` 配置的路径是否存在
- 确保有写入权限

### 4. Lombok 编译错误

确保 IDE 已安装 Lombok 插件并启用注解处理器。

## 贡献

欢迎提交 Issue 和 Pull Request！

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feat/AmazingFeature`)
3. 提交更改 (`git commit -m 'feat: add AmazingFeature'`)
4. 推送到分支 (`git push origin feat/AmazingFeature`)
5. 开启 Pull Request

## 许可证

MIT License

## 联系方式

- 项目主页：http://www.ruoyi.vip
- 框架文档：http://doc.ruoyi.vip

---

**注意**: 本项目基于 RuoYi 框架开发，感谢原项目作者的贡献。
